package com.muru.purchaseorderintegration.datatransfercontrollers;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ProductControllerTest {

    @Autowired
    private ProductController productController;

    @Test
    void testGetNetvisorKeys() {
        Integer[] keys = productController.getNetvisorKeys();
        System.out.println("Keys: " + Arrays.toString(keys));
    }
}
