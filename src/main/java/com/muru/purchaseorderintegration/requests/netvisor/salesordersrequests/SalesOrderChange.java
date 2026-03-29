package com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

import jakarta.annotation.PostConstruct;

@Component
public class SalesOrderChange {

    @Autowired
    private NetvisorRequest netvisorRequest;

    private static final String RESOURCE = "salesorderinvoicing.nv?method=deliveryonly";

    @PostConstruct
    public void init() {
        netvisorRequest.setResource(RESOURCE);
    }

    public String deliver(String xml) {
        return netvisorRequest.makePostRequest(xml);
    }

    public String deliver(String[] xmls) {
        StringBuilder responses = new StringBuilder();
        for (String xml : xmls) {
            String response = deliver(xml);
            responses.append(response).append("\n");
        }
        return responses.toString();
    }

}
