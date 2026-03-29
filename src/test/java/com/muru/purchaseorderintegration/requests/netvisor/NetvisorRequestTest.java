package com.muru.purchaseorderintegration.requests.netvisor;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class NetvisorRequestTest {

    @Autowired
    private NetvisorRequest netvisorRequest;

    @Test
    void testUpdateInvoiceOrderStatus() {
        String xmlPayload = """
            <salesorderinvoicing xmlns="http://www.netvisor.fi/schema/salesorderinvoicing">
              <invoicingcustomer>
                <netvisorkey>7</netvisorkey>
                <invoicedate format="ansi">2025-10-17</invoicedate>
                <invoicingproductlines>
                  <invoicingproductline>
                    <netvisorkey>48</netvisorkey> <!-- Use the correct line NetvisorKey -->
                    <deliverydate format="ansi">2025-10-17</deliverydate>
                    <deliveryamount ispostdelivery="true">60</deliveryamount>
                  </invoicingproductline>
                </invoicingproductlines>
              </invoicingcustomer>
            </salesorderinvoicing>
            """;
        netvisorRequest.setResource("salesorderinvoicing.nv?method=deliveryonly");
        String response = netvisorRequest.makePostRequest(xmlPayload);
        assertNotNull(response);
        System.out.println("Response (updateInvoiceOrderStatus): " + response);
    }
}
