package com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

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
public class GetPurchaseOrder {

    @Autowired
    private NetvisorRequest netvisorRequest;

    @Autowired
    private PurchaseOrderList purchaseOrderList;

    private static final String RESOURCE = "getpurchaseorder.nv";

    public String get(Integer netvisorKey) {
        netvisorRequest.setResource(RESOURCE + "?netvisorkey=" + netvisorKey.toString());
        return netvisorRequest.makeGetRequest();
    }

    public String get(Integer[] netvisorKeyList) {
        netvisorRequest.setResource(RESOURCE + "?netvisorkey=" + Arrays.toString(netvisorKeyList));
        return netvisorRequest.makeGetRequest();
    }

    public String getById(Integer id) {
        String purchaseOrderListResponse = purchaseOrderList.get();

        Integer netvisorKey = null;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(purchaseOrderListResponse.getBytes(StandardCharsets.UTF_8)));
            NodeList orders = doc.getElementsByTagName("PurchaseOrder");
            for (int i = 0; i < orders.getLength(); i++) {
                Element order = (Element) orders.item(i);
                String orderNumberText = order.getElementsByTagName("OrderNumber").item(0).getTextContent();
                if (orderNumberText != null && Objects.equals(Integer.valueOf(orderNumberText), id)) {
                    String netvisorKeyText = order.getElementsByTagName("NetvisorKey").item(0).getTextContent();
                    netvisorKey = Integer.valueOf(netvisorKeyText);
                    break;
                }
            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            throw new RuntimeException("Failed to parse purchase order list XML", e);
        }

        return netvisorKey != null ? get(netvisorKey) : "";
    }

}
