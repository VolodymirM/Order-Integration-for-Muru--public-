package com.muru.purchaseorderintegration.dataunits.netvisordata;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

public class Product implements NetvisorDataUnit {

    private String unitOfMeasure;
    private String itemId;
    private String description;
    private String unitWeightUOM;
    private double unitWeight;
    private String unitWidthUOM;
    private double unitWidth;
    private String unitLengthUOM;
    private double unitLength;
    private String unitHeightUOM;
    private double unitHeight;
    private String primaryEanCode;
    private String secondaryEanCode;

    // Tracking flags
    private boolean trackLot;
    private boolean trackBbd;

    // Alternate UOM (sales batch)
    private String altUom = "ME";  // sales unit
    private int altQuantity;
    private boolean isOrderingUom;
    private double altWeight;
    private String altWeightUOM = "KG";
    private double altHeight;
    private String altHeightUOM = "CM";
    private double altWidth;
    private String altWidthUOM = "CM";
    private double altLength;
    private String altLengthUOM = "CM";

    public Product(String xml, String extendedProductListXml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();

            // Parse getproduct.nv XML
            Document doc = builder.parse(new ByteArrayInputStream(xml.getBytes("UTF-8")));
            XPath xpath = XPathFactory.newInstance().newXPath();

            this.unitOfMeasure = xpath.evaluate("Root/Product/ProductBaseInformation/Unit", doc).trim().toUpperCase();
            this.itemId = xpath.evaluate("Root/Product/ProductBaseInformation/ProductCode", doc).trim();
            if (this.itemId.length() > 20) this.itemId = this.itemId.substring(0, 20);

            String rawName = xpath.evaluate("Root/Product/ProductBaseInformation/Name", doc).trim();
            String rawDescription = xpath.evaluate("Root/Product/ProductBaseInformation/Description", doc).trim();
            this.description = rawName.length() > 40 ? rawName.substring(0, 40) : rawName;

            // Extract alternate UOM metrics from description text
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "Quantity:\\s*([\\d\\.]+),\\s*Weight:\\s*([\\d\\.]+),\\s*Height:\\s*([\\d\\.]+),\\s*Lenght:\\s*([\\d\\.]+),\\s*Width:\\s*([\\d\\.]+)",
                java.util.regex.Pattern.CASE_INSENSITIVE
            );
            java.util.regex.Matcher matcher = pattern.matcher(rawDescription);
            if (matcher.find()) {
                this.altQuantity = (int) parseDouble(matcher.group(1));
                this.altWeight = parseDouble(matcher.group(2));
                this.altHeight = parseDouble(matcher.group(3));
                this.altLength = parseDouble(matcher.group(4));
                this.altWidth = parseDouble(matcher.group(5));
                this.isOrderingUom = true;
            }

            this.unitWeightUOM = xpath.evaluate("Root/Product/ProductAdditionalInformation/ProductNetWeight/@weightunit", doc).trim().toUpperCase();
            this.unitWeight = parseDouble(xpath.evaluate("Root/Product/ProductAdditionalInformation/ProductGrossWeight", doc).trim());

            switch (this.unitWeightUOM) {
                case "G" -> {
                    this.unitWeight = this.unitWeight / 1000.0;
                    this.unitWeightUOM = "KG";
                }
                case "MG" -> {
                    this.unitWeight = this.unitWeight / 1_000_000.0;
                    this.unitWeightUOM = "KG";
                }
                case "T" -> {
                    this.unitWeight = this.unitWeight * 1000.0;
                    this.unitWeightUOM = "KG";
                }
                default -> {
                }
            }

            this.unitWidthUOM = xpath.evaluate("Root/Product/ProductAdditionalInformation/ProductPackageInformation/PackageWidth/@unit", doc).trim().toUpperCase();
            this.unitWidth = parseDouble(xpath.evaluate("Root/Product/ProductAdditionalInformation/ProductPackageInformation/PackageWidth", doc).trim());

            this.unitLengthUOM = xpath.evaluate("Root/Product/ProductAdditionalInformation/ProductPackageInformation/PackageLength/@unit", doc).trim().toUpperCase();
            this.unitLength = parseDouble(xpath.evaluate("Root/Product/ProductAdditionalInformation/ProductPackageInformation/PackageLength", doc).trim());

            this.unitHeightUOM = xpath.evaluate("Root/Product/ProductAdditionalInformation/ProductPackageInformation/PackageHeight/@unit", doc).trim().toUpperCase();
            this.unitHeight = parseDouble(xpath.evaluate("Root/Product/ProductAdditionalInformation/ProductPackageInformation/PackageHeight", doc).trim());

            this.primaryEanCode = xpath.evaluate("Root/Product/ProductAdditionalInformation/PrimaryEanCode", doc).trim();
            this.secondaryEanCode = xpath.evaluate("Root/Product/ProductAdditionalInformation/SecondaryEanCode", doc).trim();

            // Parse extendedproductlist.nv XML
            Document extDoc = builder.parse(new ByteArrayInputStream(extendedProductListXml.getBytes("UTF-8")));
            XPath extXpath = XPathFactory.newInstance().newXPath();

            String batchMode = extXpath.evaluate(
                "Root/Products/Product[ProductCodes/ProductCode='" + this.itemId + "']/ProductStorageInformation/ProductBatchLinkingMode/Definition",
                extDoc
            ).trim();

            String normalizedDesc = rawDescription.replaceAll("\\s+", " ").toLowerCase();

            if (normalizedDesc.matches(".*bbd\\s*:\\s*true.*"))
                this.trackBbd = true;
            else
                this.trackBbd = batchMode != null && batchMode.toLowerCase().contains("date");

            if (normalizedDesc.matches(".*lotnumber\\s*:\\s*true.*"))
                this.trackLot = true;
            else
                this.trackLot = batchMode != null && batchMode.toLowerCase().contains("lot");

            // Alternate UOM details (if available in extended product list)
            if (this.altQuantity == 0 || this.altWeight == 0.0 || this.altHeight == 0.0 || this.altLength == 0.0 || this.altWidth == 0.0) {
                String qty = extXpath.evaluate(
                    "Root/Products/Product[ProductCodes/ProductCode='" + this.itemId + "']/ProductShipmentInformation/ProductSalesUnitQuantity",
                    extDoc
                ).trim();
                if (!qty.isEmpty()) {
                    this.altQuantity = (int) parseDouble(qty);
                    this.isOrderingUom = true; // default to true
                }

                this.altWeight = parseDouble(extXpath.evaluate(
                    "Root/Products/Product[ProductCodes/ProductCode='" + this.itemId + "']/ProductShipmentInformation/SalesUnitGrossWeight",
                    extDoc
                ).trim());

                this.altHeight = parseDouble(extXpath.evaluate(
                    "Root/Products/Product[ProductCodes/ProductCode='" + this.itemId + "']/ProductShipmentInformation/SalesUnitHeight",
                    extDoc
                ).trim());

                this.altLength = parseDouble(extXpath.evaluate(
                    "Root/Products/Product[ProductCodes/ProductCode='" + this.itemId + "']/ProductShipmentInformation/SalesUnitLength",
                    extDoc
                ).trim());

                this.altWidth = parseDouble(extXpath.evaluate(
                    "Root/Products/Product[ProductCodes/ProductCode='" + this.itemId + "']/ProductShipmentInformation/SalesUnitWidth",
                    extDoc
                ).trim());
            }

        } catch (IOException | ParserConfigurationException | XPathExpressionException | SAXException | IllegalArgumentException e) {
            System.err.println("Error parsing product XML: " + e.getMessage());
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.replace(",", ".").trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    @Override
    public String toPostiXml() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

        StringBuilder xmlBuilder = new StringBuilder();
        xmlBuilder.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>");
        xmlBuilder.append("<ItemList xmlns=\"http://www.posti.com/wms/postiwmsxml/InItemMaster/2016/1\">");
        xmlBuilder.append("<MetaData SourceOrganizationId=\"491\" Language=\"EN\" DocumentType=\"InItemMaster\" CreationDateTime=\"")
                  .append(LocalDateTime.now().format(formatter)).append("\"/>");

        xmlBuilder.append("<Item UnitOfMeasure=\"").append(unitOfMeasure).append("\" ItemID=\"").append(itemId).append("\">");

        xmlBuilder.append("<PrimaryInformation ")
                  .append("Description=\"").append(description).append("\" ")
                  .append("UnitWeightUOM=\"").append(unitWeightUOM).append("\" UnitWeight=\"").append(unitWeight).append("\" ")
                  .append("UnitWidthUOM=\"").append(unitWidthUOM).append("\" UnitWidth=\"").append(unitWidth).append("\" ")
                  .append("UnitLengthUOM=\"").append(unitLengthUOM).append("\" UnitLength=\"").append(unitLength).append("\" ")
                  .append("UnitHeightUOM=\"").append(unitHeightUOM).append("\" UnitHeight=\"").append(unitHeight).append("\"/>");

        // BBD / Lot tracking flags
        String lotValue = trackLot ? "02" : "03";
        String bbdValue = trackBbd ? "01" : "03";

        if (trackLot || trackBbd) {
            xmlBuilder.append("<InventoryParameters TagControlFlag=\"Y\"/>");
        } else {
            xmlBuilder.append("<InventoryParameters TagControlFlag=\"N\"/>");
        }

        xmlBuilder.append("<InventoryTagAttributes LotNumber=\"")
                .append(lotValue)
                .append("\">")
                .append("<Extn ExtnBestBeforeDate=\"")
                .append(bbdValue)
                .append("\"/>")
                .append("</InventoryTagAttributes>");
        
        // EAN codes
        if ((primaryEanCode != null && !primaryEanCode.isEmpty()) || (secondaryEanCode != null && !secondaryEanCode.isEmpty())) {
            xmlBuilder.append("<ItemAliasList>");
            if (primaryEanCode != null && !primaryEanCode.isEmpty()) {
                xmlBuilder.append("<ItemAlias AliasValue=\"").append(primaryEanCode).append("\" AliasName=\"EAN1\"/>");
            }
            if (secondaryEanCode != null && !secondaryEanCode.isEmpty()) {
                xmlBuilder.append("<ItemAlias AliasValue=\"").append(secondaryEanCode).append("\" AliasName=\"EAN2\"/>");
            }
            xmlBuilder.append("</ItemAliasList>");
        }

        // Alternate UOM (sales batch)
        if (altQuantity > 0) {
            xmlBuilder.append("<AlternateUOMList>");
            xmlBuilder.append("<AlternateUOM UnitOfMeasure=\"").append(altUom).append("\" ")
                      .append("Quantity=\"").append(altQuantity).append("\" ")
                      .append("IsOrderingUOM=\"").append(isOrderingUom ? "Y" : "N").append("\" ")
                      .append("Height=\"").append(altHeight).append("\" HeightUOM=\"").append(altHeightUOM).append("\" ")
                      .append("Length=\"").append(altLength).append("\" LengthUOM=\"").append(altLengthUOM).append("\" ")
                      .append("Width=\"").append(altWidth).append("\" WidthUOM=\"").append(altWidthUOM).append("\" ")
                      .append("Weight=\"").append(altWeight).append("\" WeightUOM=\"").append(altWeightUOM).append("\"/>");
            xmlBuilder.append("</AlternateUOMList>");
        }

        xmlBuilder.append("</Item>");
        xmlBuilder.append("</ItemList>");
        return xmlBuilder.toString();
    }

    // Test printing
    public void printData() {
        System.out.println("\nProduct Data:");
        System.out.println("Product Code: " + itemId);
        System.out.println("Description: " + description);
        System.out.println("Unit: " + unitOfMeasure);
        System.out.println("Unit Weight: " + unitWeight + " " + unitWeightUOM);
        System.out.println("Unit Width: " + unitWidth + " " + unitWidthUOM);
        System.out.println("Unit Length: " + unitLength + " " + unitLengthUOM);
        System.out.println("Unit Height: " + unitHeight + " " + unitHeightUOM);
        System.out.println("Primary EAN Code: " + primaryEanCode);
        System.out.println("Secondary EAN Code: " + secondaryEanCode);
        System.out.println("Track Lot: " + trackLot);
        System.out.println("Track BBD: " + trackBbd);

        System.out.println("Alternate UOM: " + altUom);
        System.out.println("Quantity per sales unit: " + altQuantity);
        System.out.println("Ordering UOM: " + (isOrderingUom ? "Yes" : "No"));
        System.out.println("Alt Height: " + altHeight + " " + altHeightUOM);
        System.out.println("Alt Length: " + altLength + " " + altLengthUOM);
        System.out.println("Alt Width: " + altWidth + " " + altWidthUOM);
        System.out.println("Alt Weight: " + altWeight + " " + altWeightUOM);
    }
}
