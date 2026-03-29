package com.muru.purchaseorderintegration.dataunits.netvisordata;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.GetCustomer;

public class SalesOrder implements NetvisorDataUnit {

    private static final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
    private GetCustomer getCustomer;
    
    // Data to be transferred to Posti
    private String reqDeliveryDate; // Netvisor: SalesInvoiceDeliveryDate
    private String custCustPONo; // Netvisor: SalesInvoiceReferencenumber
    private String customerPONo; // Netvisor: SalesInvoiceNumber
    private String carrierServiceCode; // Netvisor: DeliveryMethod
    private String country; // Netvisor: InvoicingCustomerCountryCode
    private String city;
    private String firstName;
    private String company; // Netvisor: InvoicingCustomerName
    private String zipCode;
    private String addressLine1;
    private String dayPhone;
    private String emailId;
    private String sendersReference2;

    private ArrayList<SOProduct> products;

    public SalesOrder(String xml, GetCustomer getCustomer) {
        this.getCustomer = getCustomer;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(xml.getBytes("UTF-8")));

            Element root = doc.getDocumentElement();
            Node salesInvoiceNode = root.getElementsByTagName("SalesInvoice").item(0);
            if (salesInvoiceNode != null && salesInvoiceNode.getNodeType() == Node.ELEMENT_NODE) {
                Element siElem = (Element) salesInvoiceNode;
                
                this.reqDeliveryDate = getTagValue(siElem, "SalesInvoiceDeliveryDate");
                this.customerPONo = getTagValue(siElem, "SalesInvoiceNumber");
                this.custCustPONo = getTagValue(siElem, "SalesInvoiceReferencenumber");
                
                String countryValue = getTagValue(siElem, "DeliveryAddressCountryCode");
                this.country = getCountryCode(countryValue) != null ? getCountryCode(countryValue) : countryValue;

                this.city = getTagValue(siElem, "DeliveryAddressTown");
                this.firstName = getTagValue(siElem, "DeliveryAddressName");
                
                this.company = getTagValue(siElem, "InvoicingCustomerName");
                if (this.company != null)
                    switch (this.company) {
                        case "LIDL":
                        case "MINIMANIT":
                        case "TOKMANNI":
                            this.carrierServiceCode = "PR1";
                            break;
                        case "SOK":
                        case "KESKO":
                            this.carrierServiceCode = "NOUTO";
                            break;
                        case "VERKKOKAUPPA":
                            this.carrierServiceCode = "16";
                            break;
                        default:
                            String deliveryMethod = getTagValue(siElem, "DeliveryMethod");
                            switch (deliveryMethod) {
                                case "Viedään":
                                    this.carrierServiceCode = "16";
                                    break;
                                case "Noudetaan":
                                    this.carrierServiceCode = "NOUTO";
                                    break;
                                default:
                                    this.carrierServiceCode = "PR1";
                                    break;
                            }
                            break;
                    }

                this.zipCode = getTagValue(siElem, "DeliveryAddressPostnumber");
                this.addressLine1 = getTagValue(siElem, "DeliveryAddressLine");

                String customerNetvisorKey = getTagValue(siElem, "InvoicingCustomerNetvisorKey");
                if (customerNetvisorKey != null && !customerNetvisorKey.isEmpty())
                    getCustomerContactData(Integer.valueOf(customerNetvisorKey));
                else {
                    this.emailId = "";
                    this.dayPhone = "";
                }

                if (firstName != null && firstName.trim().contains(" ")) {
                    String[] parts = firstName.trim().split("\\s+");
                    if (parts.length >= 2) {
                        this.sendersReference2 = parts[0].substring(0, 1).toUpperCase() + "." + parts[1];
                        for (int i = 2; i < parts.length; i++)
                            this.sendersReference2 += " " + parts[i];
                    } else {
                        this.sendersReference2 = firstName;
                    }
                } else {
                    this.sendersReference2 = firstName;
                }

                this.products = new ArrayList<>();
                NodeList invoiceLines = siElem.getElementsByTagName("InvoiceLine");
                for (int i = 0; i < invoiceLines.getLength(); i++) {
                    Element invoiceLineElem = (Element) invoiceLines.item(i);
                    NodeList productLines = invoiceLineElem.getElementsByTagName("SalesInvoiceProductLine");
                    for (int j = 0; j < productLines.getLength(); j++) {
                        Element prodElem = (Element) productLines.item(j);
                        SOProduct product = new SOProduct(
                            getTagValue(prodElem, "ProductName"),
                            getTagValue(prodElem, "SalesInvoiceProductLineQuantity"),
                            getTagValue(prodElem, "productidentifier"),
                            getTagValue(prodElem, "SalesInvoiceProductLineUnit").toUpperCase(),
                            String.valueOf((j + 1) * 10)
                        );
                        this.products.add(product);
                    }
                }
            }
        } catch (IOException | ParserConfigurationException | SAXException e) {
            throw new RuntimeException("Failed to parse SalesOrder XML", e);
        }
    }

    @Override
    public String toPostiXml() {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        sb.append("<Order xmlns=\"http://www.posti.com/wms/postiwmsxml/InSalesOrder/2016/1\" ")
          .append("ShipNode=\"83\" ")
          .append("ReqDeliveryDate=\"").append(reqDeliveryDate != null ? reqDeliveryDate + "T00:00:00+02:00" : "").append("\" ")
          .append("OrderType=\"T\" ")
          .append("CarrierServiceCode=\"").append(carrierServiceCode != null ? carrierServiceCode : "").append("\" ")
          .append("CustCustPONo=\"").append(custCustPONo != null ? custCustPONo : "").append("\" ")
          .append("CustomerPONo=\"").append(customerPONo != null ? customerPONo : "").append("\">");

        sb.append("<MetaData SourceOrganizationId=\"491\"")
          .append(" Language=\"FI\"")
          .append(" DocumentType=\"InSalesOrder\"")
          .append(" CreationDateTime=\"")
          .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")))
          .append("\"/>");

        sb.append("<OrderLines>");
        for (SOProduct product : products) {
            sb.append("<OrderLine ShipNode=\"83\" ")
              .append("CustomerLinePONo=\"").append(product.getCustomerLinePONo()).append("\" ")
              .append("OrderedQty=\"").append(product.getOrderedQty() != null ? product.getOrderedQty() : "").append("\"");

            if (product.getUnitOfMeasure() != null && !product.getUnitOfMeasure().equalsIgnoreCase("KPL"))
                sb.append(" UnitOfMeasure=\"").append(product.getUnitOfMeasure()).append("\"");
            
            sb.append(">");
            sb.append("<Item ItemID=\"").append(product.getItemId() != null ? product.getItemId() : "")
              .append("\" ItemDesc=\"").append(product.getItemDesc() != null ? product.getItemDesc() : "")
              .append("\"/>");
            sb.append("</OrderLine>");
        }
        sb.append("</OrderLines>");

        sb.append("<PersonInfoShipTo Country=\"").append(country != null ? country : "")
          .append("\" City=\"").append(city != null ? city : "")
          .append("\" FirstName=\"").append(firstName != null ? firstName : "");

        if (dayPhone != null && !dayPhone.isEmpty())
            sb.append(" ").append(formatPhoneNumber(dayPhone, country != null ? country : ""));

        sb.append("\" Company=\"").append(company != null ? company : "")
          .append("\" ZipCode=\"").append(zipCode != null ? zipCode : "")
          .append("\" AddressLine1=\"").append(addressLine1 != null ? addressLine1 : "")
          .append("\" DayPhone=\"").append(dayPhone != null ? dayPhone : "")
          .append("\" EmailId=\"").append(emailId != null ? emailId : "")
          .append("\"/>");

        sb.append("<References>");
        sb.append("<Reference Name=\"sendersReference2\" Value=\"").append(sendersReference2 != null ? sendersReference2 : "").append("\"/>");
        sb.append("</References>");

        sb.append("</Order>");
        return sb.toString();
    }

    
    private String getTagValue(Element elem, String tag) {
        NodeList nl = elem.getElementsByTagName(tag);
        if (nl.getLength() > 0 && nl.item(0).getFirstChild() != null) {
            return nl.item(0).getFirstChild().getNodeValue();
        }
        return "";
    }

    private String formatPhoneNumber(String rawNumber, String defaultRegion) {
        try {
            Phonenumber.PhoneNumber numberProto;
            
            if (rawNumber.startsWith("+"))
                numberProto = phoneUtil.parse(rawNumber, null);
            else
                numberProto = phoneUtil.parse(rawNumber, defaultRegion);

            return phoneUtil.format(numberProto, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL);
        } catch (NumberParseException e) {
            return rawNumber;
        }
    }

    private void getCustomerContactData(Integer customerNetvisorKey) {
        String response = getCustomer.get(customerNetvisorKey);
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new java.io.ByteArrayInputStream(response.getBytes("UTF-8")));

            Element root = doc.getDocumentElement();
            NodeList contactPersons = root.getElementsByTagName("CustomerContactPerson");
            boolean found = false;

            if (firstName != null && !firstName.trim().isEmpty()) {
                String[] nameParts = firstName.trim().split("\\s+", 2);
                String searchFirstName = nameParts.length > 0 ? nameParts[0] : "";
                String searchLastName = nameParts.length > 1 ? nameParts[1] : "";

                for (int i = 0; i < contactPersons.getLength(); i++) {
                    Element personElem = (Element) contactPersons.item(i);
                    String personFirstName = getTagValue(personElem, "ContactPersonFirstName");
                    String personLastName = getTagValue(personElem, "ContactPersonLastName");

                    if (personFirstName.equalsIgnoreCase(searchFirstName) &&
                        personLastName.equalsIgnoreCase(searchLastName)) {
                        this.emailId = getTagValue(personElem, "ContactPersonEmail");
                        this.dayPhone = getTagValue(personElem, "ContactPersonPhoneNumber");
                        found = true;
                        break;
                    }
                }
            }

            if (!found) {
                NodeList detailsList = root.getElementsByTagName("CustomerContactDetails");
                if (detailsList.getLength() > 0) {
                    Element detailsElem = (Element) detailsList.item(0);
                    this.firstName = getTagValue(detailsElem, "ContactPerson");
                    this.emailId = getTagValue(detailsElem, "ContactPersonEmail");
                    this.dayPhone = getTagValue(detailsElem, "ContactPersonPhone");
                } else {
                    this.firstName = "";
                    this.emailId = "";
                    this.dayPhone = "";
                }
            }
        } catch (IOException | ParserConfigurationException | DOMException | SAXException e) {
            this.emailId = "";
            this.dayPhone = "";
        }
    }

    private String getCountryCode(String countryName) {
        if (countryName == null || countryName.isEmpty()) return null;
        String normalized = countryName.trim().toLowerCase();
        for (String iso : Locale.getISOCountries()) {
            Locale locale = new Locale("", iso);
            if (locale.getDisplayCountry().toLowerCase().equals(normalized) ||
                locale.getDisplayCountry(Locale.ENGLISH).toLowerCase().equals(normalized))
                return iso;
        }
        return null;
    }

    // For testing
    public void printData() {
        System.out.println("Requested Delivery Date: " + reqDeliveryDate);
        System.out.println("Customer PO No: " + customerPONo);
        System.out.println("Cust Cust PO No: " + custCustPONo);
        System.out.println("Country: " + country);
        System.out.println("City: " + city);
        System.out.println("First Name: " + firstName);
        System.out.println("Company: " + company);
        System.out.println("Zip Code: " + zipCode);
        System.out.println("Address Line 1: " + addressLine1);
        System.out.println("Day Phone: " + dayPhone);
        System.out.println("Email ID: " + emailId);
        System.out.println("Sender's Reference 2: " + sendersReference2);
        System.out.println("Products:");
        for (SOProduct product : products) {
            product.printData();
            System.out.println();
        }
    }
}

// Helper class for SalesOrder products
class SOProduct {

    private String customerLinePONo;
    private String orderedQty; // Netvisor: SalesInvoiceProductLineQuantity
    private String itemId; // Netvisor: productidentifier
    private String itemDesc; // Netvisor: ProductName
    private String unitOfMeasure; // Netvisor: SalesInvoiceProductLineUnit
    
    public SOProduct(String itemDesc, String orderedQty, String itemId, String unitOfMeasure, String customerLinePONo) {
        this.itemDesc = itemDesc;
        this.orderedQty = orderedQty;
        this.itemId = itemId;
        this.unitOfMeasure = unitOfMeasure;
        this.customerLinePONo = customerLinePONo;
    }

    public String getItemDesc() { return itemDesc; }
    public void setItemDesc(String itemDesc) { this.itemDesc = itemDesc; }
    public String getOrderedQty() { return orderedQty; }
    public void setOrderedQty(String orderedQty) { this.orderedQty = orderedQty; }
    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }
    public String getUnitOfMeasure() { return unitOfMeasure; }
    public void setUnitOfMeasure(String unitOfMeasure) { this.unitOfMeasure = unitOfMeasure; }
    public String getCustomerLinePONo() { return customerLinePONo; }
    public void setCustomerLinePONo(String customerLinePONo) { this.customerLinePONo = customerLinePONo; }

    // remove
    public void printData() {
        System.out.println("  Customer Line PO No: " + customerLinePONo);
        System.out.println("  Item ID: " + itemId);
        System.out.println("  Item Desc: " + itemDesc);
        System.out.println("  Ordered Qty: " + orderedQty);
        System.out.println("  Unit Of Measure: " + unitOfMeasure);
    }

}