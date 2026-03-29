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

import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderList;

import jakarta.annotation.PostConstruct;

@Service
public class SalesOrderController extends Controller {

    @Autowired
    private SalesOrderList salesOrderList;

    public SalesOrderController() {
        super();
    }

    @PostConstruct
    @Override
    protected void initUsedNetvisorKeys() {
        this.usedNetvisorKeys = getTodaysNetvisorKeys();
    }

    @Override
    protected LinkedList<Integer> getTodaysNetvisorKeys() {
        String xml = salesOrderList.get();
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
            NodeList invoices = root.getElementsByTagName("SalesInvoice");
            LocalDate today = LocalDate.now();

            for (int i = 0; i < invoices.getLength(); i++) {
                Element invoiceElem = (Element) invoices.item(i);
                String invoiceDateStr = getTagValue(invoiceElem, "Invoicedate");
                if (invoiceDateStr != null && !invoiceDateStr.isEmpty()) {
                    LocalDate invoiceDate = LocalDate.parse(invoiceDateStr.substring(0, 10), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    if (invoiceDate.equals(today)) {
                        String keyStr = getTagValue(invoiceElem, "NetvisorKey");
                        if (keyStr != null && !keyStr.isEmpty()) {
                            keys.add(Integer.valueOf(keyStr));
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            throw new RuntimeException("Failed to parse sales orders XML", e);
        }

        return keys;
    }

}
