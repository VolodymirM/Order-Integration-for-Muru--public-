package com.muru.purchaseorderintegration.dataunits.postidata;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.LinkedList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.GetSalesOrder;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderChange;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderComment;

public class SalesOrderConfirm {

    private GetSalesOrder getSalesOrder;
    private SalesOrderComment salesOrderComment;
    private SalesOrderChange salesOrderChange;
    private LinkedList<Integer> deliveredOrderIds;

    public SalesOrderConfirm(GetSalesOrder getSalesOrder, SalesOrderComment salesOrderComment, SalesOrderChange salesOrderChange, String xml) {
        this.getSalesOrder = getSalesOrder;
        this.salesOrderComment = salesOrderComment;
        this.salesOrderChange = salesOrderChange;

        this.deliveredOrderIds = new LinkedList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(xml.getBytes("UTF-8")));

            NodeList orderNodes = doc.getElementsByTagNameNS("*", "Order");
            for (int i = 0; i < orderNodes.getLength(); i++) {
                Element orderElem = (Element) orderNodes.item(i);

                Integer orderId = Integer.valueOf(orderElem.getAttribute("CustomerPONo"));
                String orderXml = getSalesOrder.getById(orderId);
                if (orderXml == null || orderXml.isEmpty()) continue;

                Integer customerNetvisorKey = extractCustomerNetvisorKey(orderXml);
                if (customerNetvisorKey == -1) continue;

                Integer orderNetvisorKey = extractOrderNetvisorKey(orderXml);
                if (orderNetvisorKey == -1) continue;

                String orderNo = orderElem.getAttribute("OrderNo");

                Element metaDataElem = (Element) orderElem.getElementsByTagNameNS("*", "MetaData").item(0);
                String invoiceDateTime = metaDataElem.getAttribute("CreationDateTime");
                String invoiceDate = invoiceDateTime.split("T")[0];

                Order orderObj = new Order(customerNetvisorKey, invoiceDate);
                salesOrderComment.addComment(orderNetvisorKey, "New Delivery confirmation received. OrderNo: " + orderNo);

                NodeList orderLineNodes = orderElem.getElementsByTagNameNS("*", "OrderLine");

                LinkedList<OrderLine> orderLines = new LinkedList<>();
                for (int j = 0; j < orderLineNodes.getLength(); j++) {
                    Element orderLineElem = (Element) orderLineNodes.item(j);
                    
                    Element shipmentLineElem = (Element) orderLineElem
                        .getElementsByTagNameNS("*", "ShipmentLine").item(0);

                    Integer itemId = Integer.valueOf(shipmentLineElem.getAttribute("ItemID"));
                    if (itemId <= 0) continue;
                    
                    Integer deliveryAmount = Integer.valueOf(orderLineElem.getAttribute("ShippedQuantity"));
                    if (deliveryAmount <= 0) continue;
                    
                    Integer productNetvisorKey = extractOrderLineNetvisorKey(orderXml, itemId, deliveryAmount);
                    if (productNetvisorKey == -1) continue;

                    Element shipmentElem = (Element) shipmentLineElem
                        .getElementsByTagNameNS("*", "Shipment").item(0);

                    String deliveryDateTime = shipmentElem.getAttribute("ActualShipmentDate");
                    String deliveryDate = deliveryDateTime.split("T")[0];
                    String freightTerms = shipmentElem.getAttribute("FreightTerms");
                    String proNo = shipmentElem.getAttribute("ProNo");

                    String lotNumber = "";
                    NodeList lotNodes = shipmentLineElem.getElementsByTagNameNS("*", "ShipmentTagSerial");
                    if (lotNodes.getLength() > 0) {
                        Element lotElem = (Element) lotNodes.item(0);
                        lotNumber = lotElem.getAttribute("LotNumber");
                    }

                    String trackingNo = "";
                    NodeList containerNodes = shipmentLineElem.getElementsByTagNameNS("*", "Container");
                    if (containerNodes.getLength() > 0) {
                        Element containerElem = (Element) containerNodes.item(0);
                        trackingNo = containerElem.getAttribute("TrackingNo");
                    }

                    orderLines.add(new OrderLine(productNetvisorKey, deliveryAmount, deliveryDate));

                    salesOrderComment.addComment(orderNetvisorKey,
                        "Delivered ItemID: " + itemId +
                        ", Quantity: " + deliveryAmount +
                        ", LotNumber: " + (lotNumber != null && !lotNumber.isEmpty() ? lotNumber : "-") +
                        ", FreightTerms: " + (freightTerms != null && !freightTerms.isEmpty() ? freightTerms : "-") +
                        ", ProNo: " + (proNo != null && !proNo.isEmpty() ? proNo : "-") +
                        ", TrackingNo: " + (trackingNo != null && !trackingNo.isEmpty() ? trackingNo : "-")
                    );

                }

                orderObj.setOrderLines(orderLines);
                salesOrderChange.deliver(toNetvisorXml(orderObj));

                if (isOrderDelivered(orderId))
                    this.deliveredOrderIds.add(orderId);

            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            throw new RuntimeException("Failed to parse SalesOrderConfirm XML", e);
        }
    }

    private String toNetvisorXml(Order orderObj) {
        String ns = "http://www.netvisor.fi/schema/salesorderinvoicing";
        StringBuilder sb = new StringBuilder();
        sb.append("<salesorderinvoicing xmlns=\"").append(ns).append("\">");
        sb.append("<invoicingcustomer>");
        sb.append("<netvisorkey>").append(orderObj.getCustomerNetvisorKey()).append("</netvisorkey>");
        sb.append("<invoicedate format=\"ansi\">").append(orderObj.getInvoiceDate()).append("</invoicedate>");
        sb.append("<invoicingproductlines>");
        for (OrderLine line : orderObj.getOrderLines()) {
            sb.append("<invoicingproductline>");
            sb.append("<netvisorkey>").append(line.getProductNetvisorKey()).append("</netvisorkey>");
            sb.append("<deliverydate format=\"ansi\">").append(line.getDeliveryDate()).append("</deliverydate>");
            sb.append("<deliveryamount ispostdelivery=\"true\">").append(line.getDeliveryAmount()).append("</deliveryamount>");
            sb.append("</invoicingproductline>");
        }
        sb.append("</invoicingproductlines>");
        sb.append("</invoicingcustomer>");
        sb.append("</salesorderinvoicing>");
        System.out.println("Generated Netvisor XML for delivery:\n" + sb.toString() + "\n");
        return sb.toString();
    }

    private Integer extractCustomerNetvisorKey(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(xml.getBytes("UTF-8")));

            NodeList keyNodes = doc.getElementsByTagName("InvoicingCustomerNetvisorKey");
            if (keyNodes.getLength() > 0)
                return Integer.valueOf(keyNodes.item(0).getTextContent().trim());
            else 
                return -1;
        } catch (IOException | RuntimeException | ParserConfigurationException | SAXException e) {
            throw new RuntimeException("Failed to extract InvoicingCustomerNetvisorKey", e);
        }
    }

    private Integer extractOrderNetvisorKey(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(xml.getBytes("UTF-8")));

            NodeList keyNodes = doc.getElementsByTagName("SalesInvoiceNetvisorKey");
            if (keyNodes.getLength() > 0)
                return Integer.valueOf(keyNodes.item(0).getTextContent().trim());
            else 
                return -1;
        } catch (IOException | RuntimeException | ParserConfigurationException | SAXException e) {
            throw new RuntimeException("Failed to extract SalesInvoiceNetvisorKey", e);
        }
    }

    private Integer extractOrderLineNetvisorKey(String xml, Integer itemId, Integer deliveryAmount) {
        LinkedList<salesOrderXmlInvoiceLine> invoiceLines = new LinkedList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(xml.getBytes("UTF-8")));

            NodeList productLines = doc.getElementsByTagName("SalesInvoiceProductLine");
            for (int i = 0; i < productLines.getLength(); i++) {
                Element productLineElem = (Element) productLines.item(i);

                NodeList productIdentifiers = productLineElem.getElementsByTagName("productidentifier");
                boolean matchesItemId = false;
                for (int j = 0; j < productIdentifiers.getLength(); j++) {
                    Element identifierElem = (Element) productIdentifiers.item(j);
                    if ("customer".equals(identifierElem.getAttribute("type"))) {
                        try {
                            if (Integer.valueOf(identifierElem.getTextContent().trim()).equals(itemId)) {
                                matchesItemId = true;
                                break;
                            }
                        } catch (NumberFormatException e) {
                            // Ignore invalid number
                        }
                    }
                }
                if (!matchesItemId) continue;

                String lineStatus = "";
                NodeList statusNodes = productLineElem.getElementsByTagName("LineStatus");
                if (statusNodes.getLength() > 0)
                    lineStatus = statusNodes.item(0).getTextContent().trim();
                
                if (!"undelivered".equalsIgnoreCase(lineStatus)) continue;

                NodeList netvisorKeyNodes = productLineElem.getElementsByTagName("NetvisorKey");
                NodeList quantityNodes = productLineElem.getElementsByTagName("SalesInvoiceProductLineQuantity");
                if (netvisorKeyNodes.getLength() > 0 && quantityNodes.getLength() > 0) {
                    Integer netvisorKey = Integer.valueOf(netvisorKeyNodes.item(0).getTextContent().trim());
                    Integer quantity = Integer.valueOf(quantityNodes.item(0).getTextContent().trim());
                    invoiceLines.add(new salesOrderXmlInvoiceLine(netvisorKey, quantity));
                }
            }
            
            if (invoiceLines.isEmpty() )
                return -1;
            else {
                invoiceLines.removeIf(line -> line.getQuantity() < deliveryAmount);
                invoiceLines.sort((a, b) -> a.getQuantity().compareTo(b.getQuantity()));
                return invoiceLines.getFirst().getNetvisorKey();
            }

        } catch (IOException | ParserConfigurationException | SAXException | DOMException e) {
            throw new RuntimeException("Failed to extract NetvisorKey from SalesInvoiceProductLine", e);
        }
    }

    private boolean isOrderDelivered(Integer orderId) {
        String orderXml = getSalesOrder.getById(orderId);
        if (orderXml == null || orderXml.isEmpty()) return false;

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(orderXml.getBytes("UTF-8")));

            NodeList invoiceStatusNodes = doc.getElementsByTagName("InvoiceStatus");
            if (invoiceStatusNodes.getLength() > 0) {
                Element invoiceStatusElem = (Element) invoiceStatusNodes.item(0);
                String status = invoiceStatusElem.getAttribute("status");
                return "delivered".equalsIgnoreCase(status);
            }
        } catch (IOException | ParserConfigurationException | SAXException e) {
            return false;
        }
        return false;
    }

    public GetSalesOrder getGetSalesOrder() { return getSalesOrder; }
    public void setGetSalesOrder(GetSalesOrder getSalesOrder) { this.getSalesOrder = getSalesOrder; }
    public SalesOrderComment getSalesOrderComment() { return salesOrderComment; }
    public void setSalesOrderComment(SalesOrderComment salesOrderComment) { this.salesOrderComment = salesOrderComment; }
    public SalesOrderChange getSalesOrderChange() { return salesOrderChange; }
    public void setSalesOrderChange(SalesOrderChange salesOrderChange) { this.salesOrderChange = salesOrderChange; }
    public LinkedList<Integer> getDeliveredOrderIds() { return deliveredOrderIds; }

}

class salesOrderXmlInvoiceLine {
    private Integer netvisorKey;
    private Integer quantity;

    public salesOrderXmlInvoiceLine(Integer netvisorKey, Integer quantity) {
        this.netvisorKey = netvisorKey;
        this.quantity = quantity;
    }

    public Integer getNetvisorKey() { return netvisorKey; }
    public void setNetvisorKey(Integer netvisorKey) { this.netvisorKey = netvisorKey; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}

class Order {

    private Integer customerNetvisorKey; // GetSalesOrder -> InvoicingCustomerNetvisorKey
    private String invoiceDate; // Posti: CreationDateTime
    private LinkedList<OrderLine> orderLines;

    public Order(Integer customerNetvisorKey, String invoiceDate) {
        this.customerNetvisorKey = customerNetvisorKey;
        this.invoiceDate = invoiceDate;
        this.orderLines = new LinkedList<>();
    }

    public Integer getCustomerNetvisorKey() { return customerNetvisorKey; }
    public void setCustomerNetvisorKey(Integer customerNetvisorKey) { this.customerNetvisorKey = customerNetvisorKey; }
    public String getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(String invoiceDate) { this.invoiceDate = invoiceDate; }
    public LinkedList<OrderLine> getOrderLines() { return orderLines; }
    public void setOrderLines(LinkedList<OrderLine> orderLines) { this.orderLines = orderLines; }

}

class OrderLine {

    private Integer productNetvisorKey; // GetSalesOrder -> SalesInvoiceProductLine -> NetvisorKey
    private Integer deliveryAmount; // Posti: ShippedQuantity
    private String deliveryDate; // Posti: ActualShipmentDate

    public OrderLine(Integer productNetvisorKey, Integer deliveryAmount, String deliveryDate) {
        this.productNetvisorKey = productNetvisorKey;
        this.deliveryAmount = deliveryAmount;
        this.deliveryDate = deliveryDate;
    }

    public Integer getProductNetvisorKey() { return productNetvisorKey; }
    public void setProductNetvisorKey(Integer productNetvisorKey) { this.productNetvisorKey = productNetvisorKey; }
    public Integer getDeliveryAmount() { return deliveryAmount; }
    public void setDeliveryAmount(Integer deliveryAmount) { this.deliveryAmount = deliveryAmount; }
    public String getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(String deliveryDate) { this.deliveryDate = deliveryDate; }

}
