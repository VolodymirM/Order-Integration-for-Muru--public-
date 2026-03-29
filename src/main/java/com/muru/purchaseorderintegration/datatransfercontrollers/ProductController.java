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

import com.muru.purchaseorderintegration.requests.netvisor.productrequests.ExtendedProductList;

import jakarta.annotation.PostConstruct;

@Service
public class ProductController extends Controller {

    @Autowired
    private ExtendedProductList extendedProductList;

    public ProductController() {
        super();
    }

    @Override
    @PostConstruct
    public void initUsedNetvisorKeys() {
        this.usedNetvisorKeys = getTodaysNetvisorKeys();
    }

    @Override
    protected LinkedList<Integer> getTodaysNetvisorKeys() {
        String xml = extendedProductList.get();
        if (xml == null || "".equals(xml)) {
            return new LinkedList<>();
        }

        LinkedList<Integer> keys = new LinkedList<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(xml.getBytes("UTF-8")));

            Element root = doc.getDocumentElement();
            NodeList products = root.getElementsByTagName("Product");
            LocalDate today = LocalDate.now();
            
            for (int i = 0; i < products.getLength(); i++) {
                Element productElem = (Element) products.item(i);
                String lastChangedDate = "";
                NodeList featuresList = productElem.getElementsByTagName("ProductFeatures");
                
                if (featuresList.getLength() > 0) {
                    Element featuresElem = (Element) featuresList.item(0);
                    NodeList lcdList = featuresElem.getElementsByTagName("LastChangedDate");
                    if (lcdList.getLength() > 0 && lcdList.item(0).getFirstChild() != null)
                        lastChangedDate = lcdList.item(0).getFirstChild().getNodeValue().trim();
                }
                if (!lastChangedDate.isEmpty()) {
                    LocalDate changedDate = LocalDate.parse(lastChangedDate.substring(0, 10), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    if (changedDate.equals(today)) {
                        String keyStr = getTagValue(productElem, "NetvisorKey");
                        if (keyStr != null && !keyStr.isEmpty())
                            keys.add(Integer.valueOf(keyStr));
                    }
                }
            }
        } catch (IOException | NumberFormatException | ParserConfigurationException | DOMException | SAXException e) {
            throw new RuntimeException("Failed to parse products XML", e);
        }
        
        return keys;
    }

}