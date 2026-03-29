package com.muru.purchaseorderintegration.datatransfercontrollers;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class PurchaseOrderControllerTest {

    @Autowired
    private PurchaseOrderController purchaseOrderController;

    @Test
    void testGetNetvisorKeys() throws InterruptedException {
        Integer[] keys = purchaseOrderController.getNetvisorKeys();
        assertNotNull(keys);
        System.out.println("Keys: " + java.util.Arrays.toString(keys));

        Thread.sleep(30 * 1000); // Just to ensure a time gap

        keys = purchaseOrderController.getNetvisorKeys();
        assertNotNull(keys);
        System.out.println("Keys after second call: " + java.util.Arrays.toString(keys));

        Thread.sleep(30 * 1000); // Just to ensure a time gap

        keys = purchaseOrderController.getNetvisorKeys();
        assertNotNull(keys);
        System.out.println("Keys after third call: " + java.util.Arrays.toString(keys));
    }

}
