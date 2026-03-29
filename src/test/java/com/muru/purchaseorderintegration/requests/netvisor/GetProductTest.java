package com.muru.purchaseorderintegration.requests.netvisor;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.muru.purchaseorderintegration.dataunits.netvisordata.Product;
import com.muru.purchaseorderintegration.requests.netvisor.productrequests.ExtendedProductList;
import com.muru.purchaseorderintegration.requests.netvisor.productrequests.GetProduct;
import com.muru.purchaseorderintegration.requests.posti.productrequests.PostProduct;

@SpringBootTest
public class GetProductTest {

    @Autowired
    private ExtendedProductList extendedProductList;

    @Autowired
    private GetProduct getProduct;

    @Autowired
    private PostProduct postProduct;

    @Test
    void testExtendedProductList() {
        String response = extendedProductList.get();
        assertNotNull(response);
        System.out.println("Extended Product List Response: " + response);
    }

    @Test
    void testGet() {
        String response = getProduct.getById(5059);
        assertNotNull(response);
        System.out.println(response);

        String extendedProductListResponse = extendedProductList.get();
        assertNotNull(extendedProductListResponse);

        Product product = new Product(response, extendedProductListResponse);
        product.printData();

        System.out.println("\n" + product.toPostiXml());

        String postResponse = postProduct.post(product.toPostiXml());
        assertNotNull(postResponse);
        System.out.println("\n" + postResponse);
    }

}
