package com.muru.purchaseorderintegration.dataunits.netvisordata;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class PurchaseOrder implements NetvisorDataUnit {

    private String orderType;       // T = normal, D = display
    private String customerPONo;    // Netvisor: OrderNumber
    private String company;    // Netvisor: VendorName
    private String referenceValue;  // Netvisor: OrderNumber
    private List<POProduct> products;

    public PurchaseOrder(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

            Element root = doc.getDocumentElement();
            Node poNode = root.getElementsByTagName("PurchaseOrder").item(0);
            if (poNode == null)
                throw new RuntimeException("No <PurchaseOrder> node found");
            Element poElem = (Element) poNode;

            String deliveryTerm = getTagValue(poElem, "DeliveryTerm");
            this.orderType = mapOrderType(deliveryTerm);

            this.customerPONo = getTagValue(poElem, "OrderNumber");
            this.company = getTagValue(poElem, "VendorName");
            this.referenceValue = getTagValue(poElem, "OrderNumber");

            // Products
            this.products = new ArrayList<>();
            NodeList productLines = poElem.getElementsByTagName("PurchaseOrderProductLine");
            for (int i = 0; i < productLines.getLength(); i++) {
                Element prodElem = (Element) productLines.item(i);
                POProduct product = new POProduct(
                        String.valueOf((i + 1) * 10),
                        getTagValue(prodElem, "OrderedAmount"),
                        getTagValue(prodElem, "ProductCode"),
                        getTagValue(prodElem, "ProductName")
                );
                this.products.add(product);
            }

        } catch (IOException | ParserConfigurationException | SAXException e) {
            throw new RuntimeException("Failed to parse PurchaseOrder XML", e);
        }
    }

    @Override
    public String toPostiXml() {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sb.append("<Order xmlns=\"http://www.posti.com/wms/postiwmsxml/InPurchaseOrder/2016/1\" ")
          .append("ReceivingNode=\"83\" ")
          .append("OrderType=\"").append(orderType != null ? orderType : "").append("\" ")
          .append("CustomerPONo=\"").append(customerPONo != null ? customerPONo : "").append("\">");

        sb.append("<MetaData SourceOrganizationId=\"491\" DocumentType=\"InPurchaseOrder\"/>");

        sb.append("<OrderLines>");
        for (POProduct product : products) {
            sb.append("<OrderLine CustomerLinePONo=\"")
              .append(product.getCustomerLinePONo() != null ? product.getCustomerLinePONo() : "")
              .append("\" OrderedQty=\"")
              .append(product.getOrderedQty() != null ? product.getOrderedQty() : "")
              .append("\">");
            sb.append("<Item ItemID=\"")
              .append(product.getItemId() != null ? product.getItemId() : "")
              .append("\" ItemDesc=\"")
              .append(product.getItemDesc() != null ? product.getItemDesc() : "")
              .append("\"/>");
            sb.append("</OrderLine>");
        }
        sb.append("</OrderLines>");

        if (company != null && !company.isEmpty()) {
            sb.append("<AdditionalAddresses>");
            sb.append("<AdditionalAddress AddressType=\"Supplier\">");
            sb.append("<PersonInfo Company=\"").append(company).append("\"/>");
            sb.append("</AdditionalAddress>");
            sb.append("</AdditionalAddresses>");
        }

        // Reference value (arrival number)
        if (referenceValue != null && !referenceValue.isEmpty()) {
            sb.append("<References>");
            sb.append("<Reference Name=\"clientsReference2\" Value=\"")
              .append(referenceValue)
              .append("\"/>");
            sb.append("</References>");
        }

        sb.append("</Order>");
        return sb.toString();
    }

    private String getTagValue(Element elem, String tag) {
        NodeList nl = elem.getElementsByTagName(tag);
        if (nl.getLength() > 0 && nl.item(0).getFirstChild() != null) {
            return nl.item(0).getFirstChild().getNodeValue();
        }
        return null;
    }

    private String mapOrderType(String deliveryTerm) {
        if (deliveryTerm == null) return "T";
        if (deliveryTerm.contains("asiakkaalla"))
            return "D";
        return "T";
    }

    // Test print
    public void printData() {
        System.out.println("Order Type: " + orderType);
        System.out.println("Customer PO No: " + customerPONo);
        System.out.println("Company: " + company);
        System.out.println("Reference Value (arrival number): " + referenceValue);
        System.out.println("Products:");
        for (POProduct product : products) {
            product.printData();
        }
    }
}

// Helper class for PurchaseOrder products
class POProduct {
    
    private String customerLinePONo;
    private String orderedQty; // Netvisor: OrderedAmount
    private String itemId; // Netvisor: ProductCode
    private String itemDesc; // Netvisor: ProductName

    public POProduct(String customerLinePONo, String orderedQty, String itemId, String itemDesc) {
        this.customerLinePONo = customerLinePONo;
        this.orderedQty = orderedQty;
        this.itemId = itemId;
        this.itemDesc = itemDesc;
    }

    public String getCustomerLinePONo() { return customerLinePONo; }
    public String getOrderedQty() { return orderedQty; }
    public String getItemId() { return itemId; }
    public String getItemDesc() { return itemDesc; }

    public void setCustomerLinePONo(String customerLinePONo) { this.customerLinePONo = customerLinePONo; }
    public void setOrderedQty(String orderedQty) { this.orderedQty = orderedQty; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public void setItemDesc(String itemDesc) { this.itemDesc = itemDesc; }

    // Test print
    public void printData() {
        System.out.println("  Line PO No: " + customerLinePONo);
        System.out.println("  Ordered Qty: " + orderedQty);
        System.out.println("  Item ID: " + itemId);
        System.out.println("  Item Desc: " + itemDesc);
    }
}