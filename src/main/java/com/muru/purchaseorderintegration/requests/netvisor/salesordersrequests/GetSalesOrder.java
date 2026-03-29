package com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

@Component
public class GetSalesOrder {

    @Autowired
    private NetvisorRequest netvisorRequest;

    @Autowired
    private SalesOrderList salesOrderList;

    private static final String RESOURCE = "getorder.nv";

    public String get(Integer netvisorKey) {
        netvisorRequest.setResource(RESOURCE + "?netvisorkey=" + netvisorKey);
        return netvisorRequest.makeGetRequest();
    }

    public String get(Integer[] netvisorKeyList) {
        netvisorRequest.setResource(RESOURCE + "?netvisorkey=" + java.util.Arrays.toString(netvisorKeyList));
        return netvisorRequest.makeGetRequest();
    }

    public String getById(Integer id) {
        String salesOrderListXml = salesOrderList.get();

        Integer netvisorKey = null;
        
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(salesOrderListXml.getBytes(StandardCharsets.UTF_8)));
            NodeList invoices = doc.getElementsByTagName("SalesInvoice");
            for (int i = 0; i < invoices.getLength(); i++) {
                Element invoice = (Element) invoices.item(i);
                String invoiceNumber = invoice.getElementsByTagName("InvoiceNumber").item(0).getTextContent();
                if (invoiceNumber != null && invoiceNumber.equals(String.valueOf(id))) {
                    String netvisorKeyStr = invoice.getElementsByTagName("NetvisorKey").item(0).getTextContent();
                    netvisorKey = Integer.valueOf(netvisorKeyStr);
                    break;
                }
            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            throw new RuntimeException("Failed to parse salesOrderListXml", e);
        }

        return netvisorKey != null ? get(netvisorKey) : "";
    }

}
