package com.muru.purchaseorderintegration.requests.netvisor;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.muru.purchaseorderintegration.dataunits.netvisordata.PurchaseOrder;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.GetPurchaseOrder;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.PurchaseOrderList;
import com.muru.purchaseorderintegration.requests.posti.purchaseordersrequests.PostPurchaseOrder;

@SpringBootTest
public class GetPurchaseOrderTest {

    @Autowired
    private PurchaseOrderList purchaseOrderList;

    @Autowired
    private GetPurchaseOrder getPurchaseOrder;

    @Autowired
    private PostPurchaseOrder postPurchaseOrder;

    @Test
    void viewPurchaseOrders() {
        String response = purchaseOrderList.get();
        assertNotNull(response);
        System.out.println("Response (purchaseOrderList): " + response);
    }

    @Test
    void testGetRequest() {
        String response = getPurchaseOrder.getById(360);
        assertNotNull(response);
        System.out.println("Response (getPurchaseOrder): " + response + "\n");

        PurchaseOrder purchaseOrder = new PurchaseOrder(response);
        purchaseOrder.printData();

        System.out.println("\n" + purchaseOrder.toPostiXml());

        String postResponse = postPurchaseOrder.post(purchaseOrder.toPostiXml());
        assertNotNull(postResponse);
        System.out.println("\n" + postResponse);
    }

    @Test
    void getById() {
        String response = getPurchaseOrder.getById(370);
        assertNotNull(response);
        System.out.println("Response (getPurchaseOrder by ID): " + response);
    }
}
