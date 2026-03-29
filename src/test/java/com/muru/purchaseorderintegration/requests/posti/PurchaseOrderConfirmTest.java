package com.muru.purchaseorderintegration.requests.posti;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.muru.purchaseorderintegration.dataunits.postidata.PurchaseOrderConfirm;
import com.muru.purchaseorderintegration.requests.netvisor.productrequests.ExtendedProductList;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.GetPurchaseOrder;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.GetVendorList;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.PurchaseOrderChange;
import com.muru.purchaseorderintegration.requests.posti.purchaseordersrequests.GetPurchaseOrderConfirm;

@SpringBootTest
public class PurchaseOrderConfirmTest {

    @Autowired
    private GetPurchaseOrderConfirm getPurchaseOrderConfirm;

    @Autowired
    private PurchaseOrderChange purchaseOrderChange;

    @Autowired
    private GetPurchaseOrder getPurchaseOrder;

    @Autowired
    private GetVendorList getVendorList;

    @Autowired
    private ExtendedProductList extendedProductList;

    @Test
    void getPurchaseOrderConfirm() {
        String response = getPurchaseOrderConfirm.get();
        assertNotNull(response);
        System.out.println("Get Purchase Order Confirm Response: " + response);
    }

    @Test
    void extendedProductList() {
        String response = extendedProductList.get();
        assertNotNull(response);
        System.out.println("Extended Product List Response: " + response);
    }

    @Test
    void getVendorList() {
        String response = getVendorList.get();
        assertNotNull(response);
        System.out.println("Vendor List Response: " + response);
    }

    @Test
    void changeStatus() {
        String response = purchaseOrderChange.sentToVendor(360);
        assertNotNull(response);
        System.out.println("SentToVendor Response: " + response);
    }

    @Test
    void getPurchaseOrder() {
        String response = getPurchaseOrder.getById(366);
        assertNotNull(response);
        System.out.println("Get Purchase Order Response: " + response);
    }

    @Test
    void approveOrder() {
        String response = purchaseOrderChange.approveOrder(30);
        assertNotNull(response);
        System.out.println("Approve Order Response: " + response);
    }

    @Test
    void testPurchaseOrder() {
        String xml = """
<?xml version="1.0" encoding="UTF-8"?>
<Receipts xmlns="http://www.posti.com/wms/postiwmsxml/OutReceiptConfirmation/2016/1">
   <Receipt ArrivalDateTime="2025-09-23T11:02:00+03:00"
            EnterpriseCode="491"
            ReceivingNode="83">
      <MetaData CreationDateTime="2025-09-23T11:10:19.205723+03:00"
                DocumentType="OutReceiptConfirmation"
                MessageIdentifier="5844961"
                ReceiverOrganizationId="491"/>
      <ReceiptLines>
        <ReceiptLine DispositionCode="STOCKED"
                      InventoryStatus="UN"
                      ItemID="5082"
                      LotNumber="16042025M1"
                      OrderNo="4057919/01"
                      PrimeLineNo="10"
                      ProductClass="NORM"
                      Quantity="14"
                      UnitOfMeasure="PCE">
            <Extn ExtnBestBeforeDate="2026-02-19"/>
            <OrderLine CustomerLinePONo="10" OrderedQty="14">
                <ItemDetails ItemID="5082"/>
                <Order CustomerPONo="366"/>
            </OrderLine>
            <ShipmentLine ItemID="5082"
                          Quantity="14"
                          ReceivedQuantity="14"
                          ShipmentLineNo="10"
                          UnitOfMeasure="PCE"/>
        </ReceiptLine>
        </ReceiptLines>
      <Shipment BolNo="366" ReceivingNode="83" ShipmentNo="5844961"/>
   </Receipt>
</Receipts>""";

        purchaseOrderChange.sentToVendor(xml);

        PurchaseOrderConfirm confirm = new PurchaseOrderConfirm(xml, getPurchaseOrder, purchaseOrderChange, getVendorList, extendedProductList);

        // Set order status to senttovendor before delivery
        String[] deliveryXmls = confirm.toNetvisorXml();

        System.out.println("\nDelivery XML: " + String.join("\n", deliveryXmls));

        // Now send the delivery
        String response = purchaseOrderChange.deliver(deliveryXmls);
        assertNotNull(response);
        System.out.println("\nDelivery Response: " + response);

    }

}
                                
