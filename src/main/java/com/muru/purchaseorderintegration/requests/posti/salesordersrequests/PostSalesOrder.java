package com.muru.purchaseorderintegration.requests.posti.salesordersrequests;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.posti.PostiRequest;

import jakarta.annotation.PostConstruct;

@Component
public class PostSalesOrder {

    @Autowired
    private PostiRequest postiRequest;

    private static final String RESOURCE = "/salesOrders/v1";

    @PostConstruct
    protected void initResource() {
        postiRequest.setResource(RESOURCE);
    }

    public String post(String salesOrderXml) {
        return postiRequest.makePostRequest(salesOrderXml);
    }

}
