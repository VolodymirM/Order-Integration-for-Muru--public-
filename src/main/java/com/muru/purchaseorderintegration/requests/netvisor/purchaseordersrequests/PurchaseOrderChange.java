package com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests;

import java.util.LinkedList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

@Component
public class PurchaseOrderChange {
    
    @Autowired
    private NetvisorRequest netvisorRequest;

    @Autowired
    private GetPurchaseOrder getPurchaseOrder;

    private final String RESOURCE = "purchaseorder.nv";

    public String changeProductsOrderedAmount(Integer orderId, Integer productLineNetvisorKey, Double newAmount) {
        String purchaseOrderXml = getPurchaseOrder.getById(orderId);
        if (purchaseOrderXml == null || purchaseOrderXml.isEmpty())
            return "Error: Could not retrieve purchase order with ID " + orderId;
        
        Integer orderNetvisorKey = null;

        int keyStart = purchaseOrderXml.indexOf("<NetvisorKey>");
        int keyEnd = purchaseOrderXml.indexOf("</NetvisorKey>");
        if (keyStart != -1 && keyEnd != -1 && keyEnd > keyStart)
            orderNetvisorKey = Integer.valueOf(purchaseOrderXml.substring(keyStart + "<NetvisorKey>".length(), keyEnd).trim());

        StringBuilder xml = new StringBuilder();
        xml.append("<root>");
        xml.append("<purchaseorder>");
        xml.append("<ordernumber>").append(orderId).append("</ordernumber>");
        xml.append("<purchaseorderlines>");
        xml.append("<purchaseorderproductline method=\"edit\" netvisorkey=\"").append(productLineNetvisorKey).append("\">");
        xml.append("<orderedamount>").append(newAmount).append("</orderedamount>");
        xml.append("</purchaseorderproductline>");
        xml.append("</purchaseorderlines>");
        xml.append("</purchaseorder>");
        xml.append("</root>");

        netvisorRequest.setResource(RESOURCE + "?method=edit&id=" + (orderNetvisorKey != null ? orderNetvisorKey : ""));
        return netvisorRequest.makePostRequest(xml.toString());
    }

    public Integer insertNewProductLine(Integer orderId, Integer productCode, Integer productNetvisorKey, String extendedProductListXml) {
        String purchaseOrderXml = getPurchaseOrder.getById(orderId);
        if (purchaseOrderXml == null || purchaseOrderXml.isEmpty())
            return -1;
        
        if ((productNetvisorKey == null || productNetvisorKey < 0) || (extendedProductListXml == null || extendedProductListXml.isEmpty()))
            return -1;
        else {
            Integer orderNetvisorKey = null;
            int keyStart = purchaseOrderXml.indexOf("<NetvisorKey>");
            int keyEnd = purchaseOrderXml.indexOf("</NetvisorKey>");
            if (keyStart != -1 && keyEnd != -1 && keyEnd > keyStart)
                orderNetvisorKey = Integer.valueOf(purchaseOrderXml.substring(keyStart + "<NetvisorKey>".length(), keyEnd).trim());

            String productNetvisorKeyStr = productNetvisorKey.toString();

            String vendorProductCode = "";
            String vendorProductName = "";
            String unitPrice = "0";
            String vatPercent = "0";
            String deliveryDate = java.time.LocalDate.now().toString();
            String productCodeType = "netvisor";

            String productTag = "<Product>";
            String netvisorKeyTag = "<NetvisorKey>" + productNetvisorKeyStr + "</NetvisorKey>";
            int prodStart = extendedProductListXml.indexOf(productTag);
            while (prodStart != -1) {
                int prodEnd = extendedProductListXml.indexOf("</Product>", prodStart);
                if (prodEnd == -1) break;
                int keyPos = extendedProductListXml.indexOf(netvisorKeyTag, prodStart);
                if (keyPos != -1 && keyPos < prodEnd) {
                    // Product found, extract fields
                    // ProductCode
                    int codeStart = extendedProductListXml.indexOf("<ProductCode>", prodStart);
                    int codeEnd = extendedProductListXml.indexOf("</ProductCode>", codeStart);
                    if (codeStart != -1 && codeEnd != -1 && codeEnd < prodEnd)
                        vendorProductCode = extendedProductListXml.substring(codeStart + "<ProductCode>".length(), codeEnd).trim();

                    // ProductNameTranslations FI
                    int nameTransStart = extendedProductListXml.indexOf("<ProductNameTranslations>", prodStart);
                    int nameTransEnd = extendedProductListXml.indexOf("</ProductNameTranslations>", nameTransStart);
                    if (nameTransStart != -1 && nameTransEnd != -1 && nameTransEnd < prodEnd) {
                        int fiTransStart = extendedProductListXml.indexOf("<Translation Language=\"FI\">", nameTransStart);
                        int fiTransEnd = extendedProductListXml.indexOf("</Translation>", fiTransStart);
                        if (fiTransStart != -1 && fiTransEnd != -1 && fiTransEnd < nameTransEnd)
                            vendorProductName = extendedProductListXml.substring(fiTransStart + "<Translation Language=\"FI\">".length(), fiTransEnd).trim();
                    }

                    // UnitPrice
                    int priceStart = extendedProductListXml.indexOf("<DefaultNetPrice", prodStart);
                    int priceTagEnd = extendedProductListXml.indexOf(">", priceStart);
                    int priceEnd = extendedProductListXml.indexOf("</DefaultNetPrice>", priceTagEnd);
                    if (priceStart != -1 && priceTagEnd != -1 && priceEnd != -1 && priceEnd < prodEnd)
                        unitPrice = extendedProductListXml.substring(priceTagEnd + 1, priceEnd).trim();

                    // VatPercent
                    int vatStart = extendedProductListXml.indexOf("<Percentage>", prodStart);
                    int vatEnd = extendedProductListXml.indexOf("</Percentage>", vatStart);
                    if (vatStart != -1 && vatEnd != -1 && vatEnd < prodEnd)
                        vatPercent = extendedProductListXml.substring(vatStart + "<Percentage>".length(), vatEnd).trim();

                    // Replace comma with dot in unitPrice for XML compliance
                    String unitPriceXml = unitPrice.replace(',', '.');

                    // Build XML
                    StringBuilder xml = new StringBuilder();
                    xml.append("<root>");
                    xml.append("<purchaseorder>");
                    xml.append("<ordernumber>").append(orderId).append("</ordernumber>");
                    xml.append("<purchaseorderlines>");
                    xml.append("<purchaseorderproductline method=\"add\">");
                    xml.append("<productcode type=\"").append(productCodeType).append("\">").append(productNetvisorKeyStr).append("</productcode>");
                    xml.append("<vendorproductcode>").append(vendorProductCode).append("</vendorproductcode>");
                    xml.append("<vendorproductname>").append(vendorProductName).append("</vendorproductname>");
                    xml.append("<orderedamount>0.0</orderedamount>");
                    xml.append("<unitprice>").append(unitPriceXml).append("</unitprice>");
                    xml.append("<vatpercent>").append(vatPercent).append("</vatpercent>");
                    xml.append("<deliverydate format=\"ansi\">").append(deliveryDate).append("</deliverydate>");
                    xml.append("</purchaseorderproductline>");
                    xml.append("</purchaseorderlines>");
                    xml.append("</purchaseorder>");
                    xml.append("</root>");

                    netvisorRequest.setResource(RESOURCE + "?method=edit&id=" + (orderNetvisorKey != null ? orderNetvisorKey : ""));
                    netvisorRequest.makePostRequest(xml.toString());

                    purchaseOrderXml = getPurchaseOrder.getById(orderId);

                    String productLineTag = "<PurchaseOrderProductLine>";
                    int lineStart = purchaseOrderXml.indexOf(productLineTag);
                    while (lineStart != -1) {
                        int lineEnd = purchaseOrderXml.indexOf("</PurchaseOrderProductLine>", lineStart);
                        if (lineEnd == -1) break;
                        // Find ProductCode value
                        int prodCodeStart = purchaseOrderXml.indexOf("<ProductCode", lineStart);
                        int prodCodeTagEnd = purchaseOrderXml.indexOf(">", prodCodeStart);
                        int prodCodeEnd = purchaseOrderXml.indexOf("</ProductCode>", prodCodeTagEnd);
                        if (prodCodeStart != -1 && prodCodeTagEnd != -1 && prodCodeEnd != -1 && prodCodeEnd < lineEnd) {
                            String codeValue = purchaseOrderXml.substring(prodCodeTagEnd + 1, prodCodeEnd).trim();
                            if (codeValue.equals(productCode.toString())) {
                                // Extract NetvisorKey for this line
                                int lineKeyStart = purchaseOrderXml.indexOf("<NetvisorKey>", lineStart);
                                int lineKeyEnd = purchaseOrderXml.indexOf("</NetvisorKey>", lineKeyStart);
                                if (lineKeyStart != -1 && lineKeyEnd != -1 && lineKeyEnd < lineEnd) {
                                    return Integer.valueOf(purchaseOrderXml.substring(lineKeyStart + "<NetvisorKey>".length(), lineKeyEnd).trim());
                                }
                            }
                        }
                        lineStart = purchaseOrderXml.indexOf(productLineTag, lineEnd);
                    }
                    return -1;

                }
                prodStart = extendedProductListXml.indexOf(productTag, prodEnd);
            }
            return -1;
        }
    }

    public String addExistingProductLine(Integer orderId, Integer productLineNetvisorKey, Double amount) {
        String purchaseOrderXml = getPurchaseOrder.getById(orderId);
        if (purchaseOrderXml == null || purchaseOrderXml.isEmpty())
            return "Error: Could not retrieve purchase order with ID " + orderId;

        // Extract order NetvisorKey
        Integer orderNetvisorKey = null;
        int keyStart = purchaseOrderXml.indexOf("<NetvisorKey>");
        int keyEnd = purchaseOrderXml.indexOf("</NetvisorKey>");
        if (keyStart != -1 && keyEnd != -1 && keyEnd > keyStart)
            orderNetvisorKey = Integer.valueOf(purchaseOrderXml.substring(keyStart + "<NetvisorKey>".length(), keyEnd).trim());

        // Extract productNetvisorKey from ProductCode NetvisorKey attribute
        String productCodeType = "netvisor";
        String vendorProductCode = "";
        String vendorProductName = "";
        String deliveryDate = "";
        String unitPrice = "0";
        String vatPercent = "0";
        String productNetvisorKey = "";

        // Find the PurchaseOrderProductLine with matching NetvisorKey
        String productLineTag = "<PurchaseOrderProductLine>";
        String netvisorKeyTag = "<NetvisorKey>" + productLineNetvisorKey + "</NetvisorKey>";
        int lineStart = purchaseOrderXml.indexOf(productLineTag);
        while (lineStart != -1) {
            int lineEnd = purchaseOrderXml.indexOf("</PurchaseOrderProductLine>", lineStart);
            if (lineEnd == -1) break;
            int keyPos = purchaseOrderXml.indexOf(netvisorKeyTag, lineStart);
            if (keyPos != -1 && keyPos < lineEnd) {
                // Extract ProductCode NetvisorKey
                int prodCodeStart = purchaseOrderXml.indexOf("<ProductCode NetvisorKey=\"", lineStart);
                if (prodCodeStart != -1 && prodCodeStart < lineEnd) {
                    int keyAttrStart = prodCodeStart + "<ProductCode NetvisorKey=\"".length();
                    int keyAttrEnd = purchaseOrderXml.indexOf("\"", keyAttrStart);
                    productNetvisorKey = purchaseOrderXml.substring(keyAttrStart, keyAttrEnd);
                    int prodEnd = purchaseOrderXml.indexOf("</ProductCode>", prodCodeStart);
                    if (prodEnd != -1 && prodEnd < lineEnd) {
                        vendorProductCode = purchaseOrderXml.substring(keyAttrEnd + 2, prodEnd).trim();
                    }
                }
                // Extract VendorProductName
                int nameStart = purchaseOrderXml.indexOf("<VendorProductName>", lineStart);
                int nameEnd = purchaseOrderXml.indexOf("</VendorProductName>", nameStart);
                if (nameStart != -1 && nameEnd != -1 && nameEnd < lineEnd) {
                    vendorProductName = purchaseOrderXml.substring(nameStart + "<VendorProductName>".length(), nameEnd).trim();
                }
                // Extract DeliveryDate
                int dateStart = purchaseOrderXml.indexOf("<DeliveryDate", lineStart);
                int dateTagEnd = purchaseOrderXml.indexOf(">", dateStart);
                int dateEnd = purchaseOrderXml.indexOf("</DeliveryDate>", dateTagEnd);
                if (dateStart != -1 && dateTagEnd != -1 && dateEnd != -1 && dateEnd < lineEnd) {
                    deliveryDate = purchaseOrderXml.substring(dateTagEnd + 1, dateEnd).trim();
                }
                // Extract UnitPrice
                int priceStart = purchaseOrderXml.indexOf("<UnitPrice>", lineStart);
                int priceEnd = purchaseOrderXml.indexOf("</UnitPrice>", priceStart);
                if (priceStart != -1 && priceEnd != -1 && priceEnd < lineEnd) {
                    unitPrice = purchaseOrderXml.substring(priceStart + "<UnitPrice>".length(), priceEnd).trim();
                }
                // Extract VatPercent
                int vatStart = purchaseOrderXml.indexOf("<VatPercent>", lineStart);
                int vatEnd = purchaseOrderXml.indexOf("</VatPercent>", vatStart);
                if (vatStart != -1 && vatEnd != -1 && vatEnd < lineEnd) {
                    vatPercent = purchaseOrderXml.substring(vatStart + "<VatPercent>".length(), vatEnd).trim();
                }
                // Build XML
                StringBuilder xml = new StringBuilder();
                xml.append("<root>");
                xml.append("<purchaseorder>");
                xml.append("<ordernumber>").append(orderId).append("</ordernumber>");
                xml.append("<purchaseorderlines>");
                xml.append("<purchaseorderproductline method=\"add\">");
                xml.append("<productcode type=\"").append(productCodeType).append("\">").append(productNetvisorKey).append("</productcode>");
                xml.append("<vendorproductcode>").append(vendorProductCode).append("</vendorproductcode>");
                xml.append("<vendorproductname>").append(vendorProductName).append("</vendorproductname>");
                xml.append("<orderedamount>").append(amount).append("</orderedamount>");
                xml.append("<unitprice>").append(unitPrice).append("</unitprice>");
                xml.append("<vatpercent>").append(vatPercent).append("</vatpercent>");
                xml.append("<deliverydate format=\"ansi\">").append(deliveryDate).append("</deliverydate>");
                xml.append("</purchaseorderproductline>");
                xml.append("</purchaseorderlines>");
                xml.append("</purchaseorder>");
                xml.append("</root>");

                netvisorRequest.setResource(RESOURCE + "?method=edit&id=" + (orderNetvisorKey != null ? orderNetvisorKey : ""));
                return netvisorRequest.makePostRequest(xml.toString());
            }
            lineStart = purchaseOrderXml.indexOf(productLineTag, lineEnd);
        }
        return "Error: Product line with NetvisorKey " + productLineNetvisorKey + " not found.";
    }

    public String deliver(String xml) {
        String id = null;
        int start = xml.indexOf("<ordernumber>");
        int end = xml.indexOf("</ordernumber>");
        
        if (start != -1 && end != -1 && end > start)
            id = xml.substring(start + "<ordernumber>".length(), end).trim();

        String orderXml = getPurchaseOrder.getById(Integer.valueOf(id));
        String netvisorKey = null;
        int keyStart = orderXml.indexOf("<NetvisorKey>");
        int keyEnd = orderXml.indexOf("</NetvisorKey>");
        if (keyStart != -1 && keyEnd != -1 && keyEnd > keyStart)
            netvisorKey = orderXml.substring(keyStart + "<NetvisorKey>".length(), keyEnd).trim();

        netvisorRequest.setResource(RESOURCE + "?method=edit&id=" + (netvisorKey != null ? netvisorKey : ""));
        return netvisorRequest.makePostRequest(xml);
    }

    public String deliver(String[] xmlList) {
        StringBuilder responses = new StringBuilder();
        for (String xml : xmlList) {
            responses.append(deliver(xml)).append("\n");
        }
        return responses.toString();
    }

    public String approveOrder(Integer netvisorKey) {
        String xml = getPurchaseOrder.get(netvisorKey);

        StringBuilder updatedXml = new StringBuilder();
        updatedXml.append("<root>");
        updatedXml.append("<purchaseorder>");
        updatedXml.append("<ordernumber>");

        int orderStart = xml.indexOf("<OrderNumber>");
        int orderEnd = xml.indexOf("</OrderNumber>");
        String orderNumber = (orderStart != -1 && orderEnd != -1 && orderEnd > orderStart)
            ? xml.substring(orderStart + "<OrderNumber>".length(), orderEnd).trim()
            : "";
        updatedXml.append(orderNumber);
        updatedXml.append("</ordernumber>");
        updatedXml.append("<orderstatus>approved</orderstatus>");
        updatedXml.append("</purchaseorder>");
        updatedXml.append("</root>");

        netvisorRequest.setResource(RESOURCE + "?method=edit&id=" + (netvisorKey != null ? netvisorKey : ""));
        return netvisorRequest.makePostRequest(updatedXml.toString());
    }

    public String sentToVendor(Integer orderId) {
        String xml = getPurchaseOrder.getById(orderId);

        String netvisorKey = null;
        int start = xml.indexOf("<NetvisorKey>");
        int end = xml.indexOf("</NetvisorKey>");
        if (start != -1 && end != -1 && end > start)
            netvisorKey = xml.substring(start + "<NetvisorKey>".length(), end).trim();

        // Optionally, extract and use <OrderNumber> for the XML body
        int orderStart = xml.indexOf("<OrderNumber>");
        int orderEnd = xml.indexOf("</OrderNumber>");
        String orderNumber = (orderStart != -1 && orderEnd != -1 && orderEnd > orderStart)
            ? xml.substring(orderStart + "<OrderNumber>".length(), orderEnd).trim()
            : "";

        StringBuilder updatedXml = new StringBuilder();
        updatedXml.append("<root>");
        updatedXml.append("<purchaseorder>");
        updatedXml.append("<ordernumber>").append(orderNumber).append("</ordernumber>");
        updatedXml.append("<orderstatus>senttovendor</orderstatus>");
        updatedXml.append("</purchaseorder>");
        updatedXml.append("</root>");

        netvisorRequest.setResource(RESOURCE + "?method=edit&id=" + (netvisorKey != null ? netvisorKey : ""));
        return netvisorRequest.makePostRequest(updatedXml.toString());
    }

    public void sentToVendor(String xml) {
        LinkedList<Integer> orderIds = new LinkedList<>();
        int idx = 0;

        while ((idx = xml.indexOf("<Shipment ", idx)) != -1) {
            int bolIdx = xml.indexOf("BolNo=\"", idx);
            if (bolIdx != -1) {
                int bolStart = bolIdx + "BolNo=\"".length();
                int bolEnd = xml.indexOf("\"", bolStart);
                if (bolEnd != -1) {
                    String bolNo = xml.substring(bolStart, bolEnd);
                    try {
                        orderIds.add(Integer.valueOf(bolNo));
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid ShipmentNo (BolNo) value: " + bolNo);
                    }
                    idx = bolEnd;
                } else
                    idx += 8;
            } else
                idx += 8;
        }

        for (Integer orderId : orderIds)
            sentToVendor(orderId);
    }

}
