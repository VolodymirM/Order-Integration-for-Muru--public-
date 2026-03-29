package com.muru.purchaseorderintegration.datatransferservices;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.muru.purchaseorderintegration.datatransfercontrollers.ProductController;
import com.muru.purchaseorderintegration.dataunits.netvisordata.Product;
import com.muru.purchaseorderintegration.requests.netvisor.productrequests.ExtendedProductList;
import com.muru.purchaseorderintegration.requests.netvisor.productrequests.GetProduct;
import com.muru.purchaseorderintegration.requests.posti.productrequests.PostProduct;

@Service
public class ProductTransferService {

    @Autowired
    private ProductController productController;

    @Autowired
    private GetProduct getProduct;

    @Autowired
    private ExtendedProductList extendedProductList;

    @Autowired
    private PostProduct postProduct;

    public void transfer() {
        try {
            Integer[] netvisorKeys = productController.getNetvisorKeys();
            if (netvisorKeys == null || netvisorKeys.length == 0)
                return;

            String extendedProductListResponse = extendedProductList.get();
            for (Integer netvisorKey : netvisorKeys) {
                try {
                    String response = getProduct.get(netvisorKey);
                    Product product = new Product(response, extendedProductListResponse);
                    postProduct.post(product.toPostiXml());
                } catch (Exception e) {
                    System.err.println("Error transferring product with Netvisor key " + netvisorKey + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

}