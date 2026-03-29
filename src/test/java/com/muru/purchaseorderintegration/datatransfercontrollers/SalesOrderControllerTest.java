package com.muru.purchaseorderintegration.datatransfercontrollers;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class SalesOrderControllerTest {

    @Autowired
    private SalesOrderController salesOrderController;

    @Test
    void testGetNetvisorKeys() {
        Integer[] keys = salesOrderController.getNetvisorKeys();
        assertNotNull(keys);
        System.out.println("Keys: " + java.util.Arrays.toString(keys));
    }

}
