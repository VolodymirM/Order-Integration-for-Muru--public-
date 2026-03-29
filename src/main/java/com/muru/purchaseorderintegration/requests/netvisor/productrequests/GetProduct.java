package com.muru.purchaseorderintegration.requests.netvisor.productrequests;

import java.io.IOException;

import javax.xml.parsers.ParserConfigurationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.w3c.dom.DOMException;
import org.xml.sax.SAXException;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

@Component
public class GetProduct {

    @Autowired
    private NetvisorRequest netvisorRequest;

    @Autowired
    private ExtendedProductList extendedProductList;

    private static final String RESOURCE = "getproduct.nv";

    public String get(Integer netvisorKey) {
        netvisorRequest.setResource(RESOURCE + "?id=" + netvisorKey.toString());
        return netvisorRequest.makeGetRequest();
    }

    public String getById(int id) {
        String extendedProductListXml = extendedProductList.get();
        Integer netvisorKey;
        try {
            javax.xml.parsers.DocumentBuilderFactory factory = javax.xml.parsers.DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            javax.xml.parsers.DocumentBuilder builder = factory.newDocumentBuilder();
            org.w3c.dom.Document doc = builder.parse(new java.io.ByteArrayInputStream(extendedProductListXml.getBytes("UTF-8")));
            org.w3c.dom.NodeList products = doc.getElementsByTagName("Product");
            for (int i = 0; i < products.getLength(); i++) {
                org.w3c.dom.Element product = (org.w3c.dom.Element) products.item(i);
                org.w3c.dom.Element productCodes = (org.w3c.dom.Element) product.getElementsByTagName("ProductCodes").item(0);
                String productCode = productCodes.getElementsByTagName("ProductCode").item(0).getTextContent();
                if (productCode != null && productCode.equals(String.valueOf(id))) {
                    netvisorKey = Integer.valueOf(product.getElementsByTagName("NetvisorKey").item(0).getTextContent());
                    return get(netvisorKey);
                }
            }
        } catch (IOException | ParserConfigurationException | DOMException | SAXException e) {
            System.err.println("Error parsing Extended Product List XML: " + e.getMessage());
        }
        return "";
    }

}
