package com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.requests.netvisor.NetvisorRequest;

import jakarta.annotation.PostConstruct;

@Component
public class SalesOrderComment {

    @Autowired
    private NetvisorRequest netvisorRequest;
    
    private static final String RESOURCE = "salesinvoicecomment.nv";

    @PostConstruct
    public void init() {
        netvisorRequest.setResource(RESOURCE);
    }

    public String addComment(Integer salesOrderNetvisorKey, String comment) {
        String escapedComment = comment == null ? "" : comment
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;");

        String xml = """
            <salesinvoicecomments xmlns="http://www.netvisor.fi/schema/salesinvoicecomment">
              <salesinvoicecomment>
            <invoicetype>order</invoicetype>
            <invoicenetvisorkey>%d</invoicenetvisorkey>
            <comment>%s</comment>
              </salesinvoicecomment>
            </salesinvoicecomments>
            """.formatted(salesOrderNetvisorKey, escapedComment);

        return netvisorRequest.makePostRequest(xml);
    }

}
