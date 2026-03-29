package com.muru.purchaseorderintegration.requests.posti;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.muru.purchaseorderintegration.requests.posti.connectiontestrequests.GetItem;

@SpringBootTest
public class PostiRequestTest {
    
    @Autowired
    private PostiRequest postiRequest;

    @Autowired
    private GetItem getItem;

    @Test
    void testMakeGetRequest() {
        postiRequest.setResource("/items/v1");
        String response = postiRequest.makeGetRequest();
        assertNotNull(response);
        System.out.println("Response (GET): " + response);
    }

    @Test
    void testGetItem() {
        String response = getItem.get();
        assertNotNull(response);
        System.out.println("Response (GetItem): " + response);
    }

    @Test
    void testSalesOrderConfirmation() {
        postiRequest.setResource("/salesOrderConfirmation/v1");
        String response = postiRequest.makeGetRequest();
        assertNotNull(response);
        System.out.println("Response (Sales Order Confirmation GET): " + response);
    }
}
