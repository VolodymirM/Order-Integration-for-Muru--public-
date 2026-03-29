package com.muru.purchaseorderintegration.dataunits.postidata;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.muru.purchaseorderintegration.requests.netvisor.productrequests.ExtendedProductList;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.GetPurchaseOrder;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.GetVendorList;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.PurchaseOrderChange;

public class PurchaseOrderConfirm {

    private GetPurchaseOrder getPurchaseOrder;
    private PurchaseOrderChange purchaseOrderChange;
    private GetVendorList getVendorList;
    private ExtendedProductList extendedProductList;

    private String vendorListXml;
    private String extendedProductListXml;
    private LinkedList<Receipt> receipts;

    public PurchaseOrderConfirm(String confirmationXML, GetPurchaseOrder getPurchaseOrder, PurchaseOrderChange purchaseOrderChange, GetVendorList getVendorList, ExtendedProductList extendedProductList) {
        this.getPurchaseOrder = getPurchaseOrder;
        this.purchaseOrderChange = purchaseOrderChange;
        this.getVendorList = getVendorList;
        this.extendedProductList = extendedProductList;

        receipts = new LinkedList<>();
        
        try {
            this.vendorListXml = getVendorList.get();
            this.extendedProductListXml = extendedProductList.get();

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(confirmationXML.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            NodeList receiptNodes = doc.getElementsByTagNameNS("*", "Receipt");
            for (int i = 0; i < receiptNodes.getLength(); i++) {
                Element receiptElem = (Element) receiptNodes.item(i);

                // Get Receipt attributes
                NodeList shipmentNodes = receiptElem.getElementsByTagNameNS("*", "Shipment");
                Integer bolNo = null;
                String orderNo = null, lotNumber = null;
                if (shipmentNodes.getLength() > 0) {
                    Element shipmentElem = (Element) shipmentNodes.item(0);
                    String bolNoStr = shipmentElem.getAttribute("BolNo");
                    bolNo = bolNoStr.isEmpty() ? null : Integer.valueOf(bolNoStr);
                }

                // Get Products' info
                NodeList receiptLinesNodes = receiptElem.getElementsByTagNameNS("*", "ReceiptLine");
                LinkedList<ProductInfo> products = new LinkedList<>();
                for (int j = 0; j < receiptLinesNodes.getLength(); j++) {
                    Element lineElem = (Element) receiptLinesNodes.item(j);
                    Integer productCode; 
                    Double receivedQuantity = null;
                    LocalDate extnBestBeforeDate = null;

                    String itemIdStr = lineElem.getAttribute("ItemID");
                    productCode = itemIdStr.isEmpty() ? null : Integer.valueOf(itemIdStr);

                    NodeList shipmentLineNodes = lineElem.getElementsByTagNameNS("*", "ShipmentLine");
                    if (shipmentLineNodes.getLength() > 0) {
                        Element shipmentLineElem = (Element) shipmentLineNodes.item(0);
                        String receivedQtyStr = shipmentLineElem.getAttribute("ReceivedQuantity");
                        receivedQuantity = receivedQtyStr.isEmpty() ? null : Double.valueOf(receivedQtyStr);
                    }

                    NodeList extnNodes = lineElem.getElementsByTagNameNS("*", "Extn");
                    if (extnNodes.getLength() > 0) {
                        Element extnElem = (Element) extnNodes.item(0);
                        String bestBeforeStr = extnElem.getAttribute("ExtnBestBeforeDate");
                        if (!bestBeforeStr.isEmpty()) {
                            extnBestBeforeDate = LocalDate.parse(bestBeforeStr);
                        }
                    }

                    lotNumber = lineElem.getAttribute("LotNumber");

                    String orderNoStr = lineElem.getAttribute("OrderNo");
                    if (orderNoStr != null && !orderNoStr.isEmpty())
                        orderNo = orderNoStr;

                    products.add(new ProductInfo(productCode, receivedQuantity, extnBestBeforeDate, extendedProductListXml));
                }

                Receipt receipt = new Receipt(bolNo, orderNo, lotNumber);
                receipt.setProducts(products);
                receipts.add(receipt);

                detectDeliveryType(receipt);
            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            throw new RuntimeException("Failed to parse confirmation XML", e);
        }
    }

    private void detectDeliveryType(Receipt receipt) {
        PurchaseOrder purchaseOrder = new PurchaseOrder(getPurchaseOrder.getById(receipt.getOrderNetvisorNumber()));
        receipt.setNetvisorKey(purchaseOrder.getNetvisorKey());

        String vendorInfo = this.vendorListXml;
        if (vendorInfo != null && !vendorInfo.isEmpty()) {
            try {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setNamespaceAware(true);
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document vendorDoc = builder.parse(new java.io.ByteArrayInputStream(vendorInfo.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

                NodeList vendorNodes = vendorDoc.getElementsByTagName("Vendor");
                for (int i = 0; i < vendorNodes.getLength(); i++) {
                    Element vendorElem = (Element) vendorNodes.item(i);
                    Element baseInfoElem = (Element) vendorElem.getElementsByTagName("VendorBaseInformation").item(0);
                    String codeStr = baseInfoElem.getElementsByTagName("Code").item(0).getTextContent();
                    String nameStr = baseInfoElem.getElementsByTagName("Name").item(0).getTextContent();

                    if (nameStr != null && nameStr.equals(purchaseOrder.getVendorName())) {
                        if (codeStr != null && !codeStr.isEmpty()) {
                            receipt.setVendorCode(Integer.valueOf(codeStr));
                        }
                        break;
                    }
                }
            } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
                throw new RuntimeException("Failed to parse vendor list XML", e);
            }
        }

        LinkedList<POProduct> poProducts = purchaseOrder.getProducts().stream()
            .filter(poProduct -> poProduct.getOrderedAmount() != null && poProduct.getOrderedAmount() != 0)
            .sorted((a, b) -> {
            int cmp = Double.compare(b.getOrderedAmount(), a.getOrderedAmount());
            if (cmp == 0) {
                cmp = Double.compare(a.getDeliveredAmount(), b.getDeliveredAmount());
            }
            return cmp;
            })
            .collect(java.util.stream.Collectors.toCollection(LinkedList::new));

        for (ProductInfo product : receipt.getProducts()) {
            boolean found = false;
            LinkedList<POProduct> poProductsById = poProducts.stream()
                .filter(poProduct -> poProduct.getProductCode() != null && poProduct.getProductCode().equals(product.getProductCode()))
                .collect(java.util.stream.Collectors.toCollection(LinkedList::new));
            for (POProduct poProduct : poProductsById) {
                if (poProduct.getDeliveredAmount() < poProduct.getOrderedAmount()) {
                    if (poProduct.getOrderedAmount() != null && poProduct.getDeliveredAmount() != null) {
                        found = true;

                        product.setLineNetvisorKey(poProduct.getLineNetvisorKey());
                        product.setOriginalOrderedAmount(poProduct.getOrderedAmount());
                        product.setDeliveredQuantity(poProduct.getDeliveredAmount());

                        System.out.println("ProductCode: " + product.getProductCode() + ", Ordered: " + poProduct.getOrderedAmount() + ", Previously Delivered: " + poProduct.getDeliveredAmount() + ", Now Received: " + product.getReceivedQuantity());
                        System.out.println("Product info: lineNetvisorKey=" + product.getLineNetvisorKey()
                            + ", productCode=" + product.getProductCode()
                            + ", originalOrderedAmount=" + product.getOriginalOrderedAmount()
                            + ", deliveredQuantity=" + product.getDeliveredQuantity()
                            + ", receivedQuantity=" + product.getReceivedQuantity()
                            + ", extnBestBeforeDate=" + product.getExtnBestBeforeDate());

                        System.out.println("poProductData: productCode=" + poProduct.getProductCode()
                            + ", orderedAmount=" + poProduct.getOrderedAmount()
                            + ", deliveredAmount=" + poProduct.getDeliveredAmount());
                        if (product.getReceivedQuantity() < product.getOriginalOrderedAmount()) {
                            System.out.println("Partial delivery for ProductCode: " + product.getProductCode());
                            purchaseOrderChange.changeProductsOrderedAmount(receipt.getOrderNetvisorNumber(), product.getLineNetvisorKey(), product.getReceivedQuantity());
                            String response = purchaseOrderChange.addExistingProductLine(receipt.getOrderNetvisorNumber(), product.getLineNetvisorKey(), (poProduct.getOrderedAmount() - product.getReceivedQuantity()));
                            System.out.println("Change Ordered Amount Response: " + response);
                        }

                        poProducts.remove(poProduct);
                        break;
                    }
                }
            }

            if (!found && product.getNetvisorKey() != null && product.getReceivedQuantity() != null) {
                Integer lineNetvisorKey = purchaseOrderChange.insertNewProductLine(receipt.getOrderNetvisorNumber(), product.getProductCode(), product.getNetvisorKey(), extendedProductListXml);
                product.setLineNetvisorKey(lineNetvisorKey);
            }
        }
    }

    // Testing method
    public void printData() { // remove
        System.out.println("PurchaseOrderConfirm:");
        for (Receipt receipt : receipts) {
            receipt.printData();
        }
    }

    public String[] toNetvisorXml() {
        String[] xmlArray = new String[receipts.size()];
        for (int i = 0; i < receipts.size(); i++)
            xmlArray[i] = receipts.get(i).toNetvisorXml();
        return xmlArray;
    }

    public GetVendorList getGetVendorList() { return getVendorList; }
    public void setGetVendorList(GetVendorList getVendorList) { this.getVendorList = getVendorList; }
    public ExtendedProductList getExtendedProductList() { return extendedProductList; }
    public void setExtendedProductList(ExtendedProductList extendedProductList) { this.extendedProductList = extendedProductList; }

}

// Helper classes for PurchaseOrderConfirm
class Receipt {

    private Integer netvisorKey; // Gotten from GetPurchaseOrder.getById().
    private Integer orderNetvisorNumber; // XML: BolNo
    private String orderPostiNumber; // XML: OrderNo
    private String lotNumber;
    private Integer vendorCode;
    private LinkedList<ProductInfo> products = new LinkedList<>();

    public Receipt(Integer orderNetvisorNumber, String orderPostiNumber, String lotNumber) {
        this.orderNetvisorNumber = orderNetvisorNumber;
        this.orderPostiNumber = orderPostiNumber;
        
        if (orderPostiNumber != null && orderPostiNumber.contains("/"))
            this.orderPostiNumber = this.orderPostiNumber.substring(0, orderPostiNumber.indexOf("/"));

        this.lotNumber = lotNumber != null ? lotNumber.replaceAll("[\\u009B]", "") : null;
    }

    public void addProduct(ProductInfo product) {
        products.add(product);
    }

    public String toNetvisorXml() {
        StringBuilder xml = new StringBuilder();
        xml.append("<root>");
        xml.append("<purchaseorder>");
        xml.append("<ordernumber>")
        .append(orderNetvisorNumber != null ? orderNetvisorNumber : "")
        .append("</ordernumber>");

        // order must be in 'senttovendor' or 'archived' when delivering
        xml.append("<orderstatus>senttovendor</orderstatus>");

        xml.append("<vendoridentifier type=\"code\">")
        .append(vendorCode != null ? vendorCode : "")
        .append("</vendoridentifier>");

        xml.append("<comment>")
        .append("LotNumber: ").append(lotNumber != null ? lotNumber : "")
        .append(", OrderNo: ").append(orderPostiNumber != null ? orderPostiNumber : "")
        .append("</comment>");

        xml.append("<purchaseorderlines>");

        for (ProductInfo product : products) {

            xml.append("<purchaseorderproductline method=\"edit\" netvisorkey=\"")
            .append(product.getLineNetvisorKey() != null ? product.getLineNetvisorKey() : "")
            .append("\">");

            xml.append("<purchaseorderproductlinedeliverydetails>");
            xml.append("<deliveredamount>")
            .append(product.getReceivedQuantity())
            .append("</deliveredamount>");
            xml.append("<deliveryreceiveddate format=\"ansi\">")
            .append(LocalDate.now())
            .append("</deliveryreceiveddate>");
            if (product.getExtnBestBeforeDate() != null) {
                xml.append("<inventorybestbeforedate format=\"ansi\">")
                .append(product.getExtnBestBeforeDate())
                .append("</inventorybestbeforedate>");
            }
            xml.append("</purchaseorderproductlinedeliverydetails>");

            xml.append("</purchaseorderproductline>");
        }

        xml.append("</purchaseorderlines>");
        xml.append("</purchaseorder>");
        xml.append("</root>");
        return xml.toString();
    }

    public Integer getNetvisorKey() { return netvisorKey; }
    public void setNetvisorKey(Integer netvisorKey) { this.netvisorKey = netvisorKey; }
    public Integer getOrderNetvisorNumber() { return orderNetvisorNumber; }
    public void setOrderNetvisorNumber(Integer orderNetvisorNumber) { this.orderNetvisorNumber = orderNetvisorNumber; }
    public String getOrderPostiNumber() { return orderPostiNumber; }
    public void setOrderPostiNumber(String orderPostiNumber) { this.orderPostiNumber = orderPostiNumber; }
    public String getLotNumber() { return lotNumber; }
    public void setLotNumber(String lotNumber) { this.lotNumber = lotNumber; }
    public Integer getVendorCode() { return vendorCode; }
    public void setVendorCode(Integer vendorCode) { this.vendorCode = vendorCode; }
    public LinkedList<ProductInfo> getProducts() { return products; }
    public void setProducts(LinkedList<ProductInfo> products) { this.products = products; }

    // Testing method
    public void printData() {
        System.out.println("Receipt:");
        System.out.println("  orderNetvisorNumber: " + orderNetvisorNumber);
        System.out.println("  orderPostiNumber: " + orderPostiNumber);
        System.out.println("  lotNumber: " + lotNumber);
        System.out.println("  vendorCode: " + vendorCode);
        System.out.println("  Products:");
        for (ProductInfo product : products) {
            System.out.println("    Product:");
            System.out.println("      lineNetvisorKey: " + product.getLineNetvisorKey());
            System.out.println("      productCode: " + product.getProductCode());
            System.out.println("      quantity: " + product.getOriginalOrderedAmount());
            System.out.println("      receivedQuantity: " + product.getReceivedQuantity());
            System.out.println("      extnBestBeforeDate: " + product.getExtnBestBeforeDate());
        }
    }
}

class ProductInfo {

    private Integer netvisorKey; // Gotten from GetPurchaseOrder.getById().
    private Integer lineNetvisorKey; // Not used
    private Integer productCode; // XML: itemId
    private Double originalOrderedAmount; // Gotten from GetPurchaseOrder.getById() (OrderedAmount).
    private Double deliveredQuantity; // Gotten from GetPurchaseOrder.getById() (DeliveredAmount).
    private Double receivedQuantity;
    private LocalDate extnBestBeforeDate;

    public ProductInfo(Integer productCode, Double receivedQuantity, LocalDate extnBestBeforeDate, String extendedProductListXml) {
        this.productCode = productCode;
        this.receivedQuantity = receivedQuantity;
        this.extnBestBeforeDate = extnBestBeforeDate;

        initNetvisorKey(extendedProductListXml);
    }

    private void initNetvisorKey(String xml) {
        if (xml == null || productCode == null) return;
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            NodeList productNodes = doc.getElementsByTagName("Product");
            for (int i = 0; i < productNodes.getLength(); i++) {
                Element productElem = (Element) productNodes.item(i);
                NodeList productCodeNodes = productElem.getElementsByTagName("ProductCode");
                if (productCodeNodes.getLength() > 0) {
                    String codeStr = productCodeNodes.item(0).getTextContent();
                    if (codeStr != null && !codeStr.isEmpty()) {
                        try {
                            if (codeStr.equals(String.valueOf(productCode))) {
                                NodeList netvisorKeyNodes = productElem.getElementsByTagName("NetvisorKey");
                                if (netvisorKeyNodes.getLength() > 0) {
                                    String netvisorKeyStr = netvisorKeyNodes.item(0).getTextContent();
                                    if (netvisorKeyStr != null && !netvisorKeyStr.isEmpty()) {
                                        netvisorKey = Integer.valueOf(netvisorKeyStr);
                                        return;
                                    }
                                }
                            }
                        } catch (NumberFormatException e) {
                            if (codeStr.equals(String.valueOf(productCode))) {
                                NodeList netvisorKeyNodes = productElem.getElementsByTagName("NetvisorKey");
                                if (netvisorKeyNodes.getLength() > 0) {
                                    String netvisorKeyStr = netvisorKeyNodes.item(0).getTextContent();
                                    if (netvisorKeyStr != null && !netvisorKeyStr.isEmpty()) {
                                        netvisorKey = Integer.valueOf(netvisorKeyStr);
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            this.netvisorKey = -1;
        }
    }

    public Integer getNetvisorKey() { return netvisorKey; }
    public void setNetvisorKey(Integer netvisorKey) { this.netvisorKey = netvisorKey; }
    public Integer getLineNetvisorKey() { return lineNetvisorKey; }
    public void setLineNetvisorKey(Integer lineNetvisorKey) { this.lineNetvisorKey = lineNetvisorKey; }
    public Integer getProductCode() { return productCode; }
    public void setProductCode(Integer productCode) { this.productCode = productCode; }
    public Double getDeliveredQuantity() { return deliveredQuantity; }
    public void setDeliveredQuantity(Double deliveredQuantity) { this.deliveredQuantity = deliveredQuantity; }
    public Double getOriginalOrderedAmount() { return originalOrderedAmount; }
    public void setOriginalOrderedAmount(Double originalOrderedAmount) { this.originalOrderedAmount = originalOrderedAmount; }
    public Double getReceivedQuantity() { return receivedQuantity; }
    public void setReceivedQuantity(Double receivedQuantity) { this.receivedQuantity = receivedQuantity; }
    public LocalDate getExtnBestBeforeDate() { return extnBestBeforeDate; }
    public void setExtnBestBeforeDate(LocalDate extnBestBeforeDate) { this.extnBestBeforeDate = extnBestBeforeDate; }

}

// Helper classes for GetPurchaseOrder
class PurchaseOrder {

    private Integer netvisorKey;
    private String vendorName;
    private LinkedList<POProduct> products;

    public PurchaseOrder(String xml) {
        products = new LinkedList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            // Extract NetvisorKey from <PurchaseOrder>/<NetvisorKey>
            NodeList netvisorKeyNodes = doc.getElementsByTagName("NetvisorKey");
            if (netvisorKeyNodes.getLength() > 0) {
                String netvisorKeyStr = netvisorKeyNodes.item(0).getTextContent();
                netvisorKey = netvisorKeyStr.isEmpty() ? null : Integer.valueOf(netvisorKeyStr);
            }

            // Extract VendorName from <PurchaseOrder>/<VendorName>
            NodeList vendorNameNodes = doc.getElementsByTagName("VendorName");
            if (vendorNameNodes.getLength() > 0) {
                String vendorNameStr = vendorNameNodes.item(0).getTextContent();
                vendorName = vendorNameStr != null ? vendorNameStr : null;
            }

            NodeList productLines = doc.getElementsByTagName("PurchaseOrderProductLine");
            for (int i = 0; i < productLines.getLength(); i++) {
                Element productLine = (Element) productLines.item(i);

                String lineNetvisorKeyStr = productLine.getElementsByTagName("NetvisorKey").item(0).getTextContent();
                Integer lineNetvisorKey = lineNetvisorKeyStr.isEmpty() ? null : Integer.valueOf(lineNetvisorKeyStr);

                String productCodeStr = productLine.getElementsByTagName("ProductCode").item(0).getTextContent();
                String orderedAmountStr = productLine.getElementsByTagName("OrderedAmount").item(0).getTextContent();
                String deliveredAmountStr = productLine.getElementsByTagName("DeliveredAmount").item(0).getTextContent();

                Integer productCode = productCodeStr.isEmpty() ? null : Integer.valueOf(productCodeStr);
                Integer orderedAmount = orderedAmountStr.isEmpty() ? 0 : Integer.valueOf(orderedAmountStr);
                Integer deliveredAmount = deliveredAmountStr.isEmpty() ? 0 : Integer.valueOf(deliveredAmountStr);

                if (productCode != null) {
                    products.add(new POProduct(lineNetvisorKey, productCode, (double) orderedAmount, (double) deliveredAmount));
                }
            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            throw new RuntimeException("Failed to parse purchase order XML", e);
        }
    }

    public Integer getNetvisorKey() { return netvisorKey; }
    public String getVendorName() { return vendorName; }
    public LinkedList<POProduct> getProducts() { return products; }

}

class POProduct {

    private Integer lineNetvisorKey;
    private Integer productCode;
    private Double orderedAmount;
    private Double deliveredAmount;

    public POProduct(Integer lineNetvisorKey, Integer productCode, Double orderedAmount, Double deliveredAmount) {
        this.lineNetvisorKey = lineNetvisorKey;
        this.productCode = productCode;
        this.orderedAmount = orderedAmount;
        this.deliveredAmount = deliveredAmount;
    }

        public Integer getLineNetvisorKey() { return lineNetvisorKey; }
        public void setLineNetvisorKey(Integer lineNetvisorKey) { this.lineNetvisorKey = lineNetvisorKey; }
        public Integer getProductCode() { return productCode; }
        public void setProductCode(Integer productCode) { this.productCode = productCode; }
        public Double getOrderedAmount() { return orderedAmount; }
        public void setOrderedAmount(Double orderedAmount) { this.orderedAmount = orderedAmount; }
        public Double getDeliveredAmount() { return deliveredAmount; }
        public void setDeliveredAmount(Double deliveredAmount) { this.deliveredAmount = deliveredAmount; }

}