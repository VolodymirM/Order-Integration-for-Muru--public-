package com.muru.purchaseorderintegration.datatransfercontrollers;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.PurchaseOrderList;

import jakarta.annotation.PostConstruct;

@Service
public class PurchaseOrderController extends Controller {

    @Autowired
    private PurchaseOrderList purchaseOrderList;

    public PurchaseOrderController() {
        super();
    }

    @PostConstruct
    @Override
    public void initUsedNetvisorKeys() {
        this.usedNetvisorKeys = getTodaysNetvisorKeys();
    }

    @Override
    protected LinkedList<Integer> getTodaysNetvisorKeys() {
        String xml = purchaseOrderList.get();
        if (xml == null || xml.isEmpty()) {
            return new LinkedList<>();
        }

        LinkedList<Integer> keys = new LinkedList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(xml.getBytes("UTF-8")));

            Element root = doc.getDocumentElement();
            NodeList orders = root.getElementsByTagName("PurchaseOrder");
            LocalDate today = LocalDate.now();

            for (int i = 0; i < orders.getLength(); i++) {
                Element orderElem = (Element) orders.item(i);
                String orderDateStr = getTagValue(orderElem, "OrderDate");
                if (orderDateStr != null && !orderDateStr.isEmpty()) {
                    LocalDate orderDate = LocalDate.parse(orderDateStr.substring(0, 10), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    if (orderDate.equals(today)) {
                        String keyStr = getTagValue(orderElem, "NetvisorKey");
                        if (keyStr != null && !keyStr.isEmpty()) {
                            keys.add(Integer.valueOf(keyStr));
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            throw new RuntimeException("Failed to parse purchase orders XML", e);
        }

        return keys;
    }

}
