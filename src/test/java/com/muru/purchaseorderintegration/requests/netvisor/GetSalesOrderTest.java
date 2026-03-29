package com.muru.purchaseorderintegration.requests.netvisor;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.muru.purchaseorderintegration.dataunits.netvisordata.SalesOrder;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.GetCustomer;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.GetSalesOrder;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderList;
import com.muru.purchaseorderintegration.requests.posti.salesordersrequests.PostSalesOrder;

@SpringBootTest
public class GetSalesOrderTest {

    @Autowired
    private GetCustomer getCustomer;

    @Autowired
    private SalesOrderList salesOrderList;

    @Autowired
    private GetSalesOrder getSalesOrder;

    @Autowired
    private PostSalesOrder postSalesOrder;

    @Test
    void testGetCustomer() {
        String response = getCustomer.get(8);
        assertNotNull(response);
        System.out.println("Get Customer Response: " + response);
    }

    @Test
    void testSalesOrdersList() {
        String response = salesOrderList.get();
        assertNotNull(response);
        System.out.println("Sales Orders List Response: " + response);
    }

    @Test
    void testGetSalesOrder() {
        String response = getSalesOrder.getById(210);
        assertNotNull(response);
        System.out.println("Get Sales Order Response: " + response + "\n");

        SalesOrder salesOrder = new SalesOrder(response, getCustomer);
        salesOrder.printData();

        System.out.println("\n" + salesOrder.toPostiXml() + "\n");

        String postiResponse = postSalesOrder.post(salesOrder.toPostiXml());
        assertNotNull(postiResponse);
        System.out.println("\n" + postiResponse);
    }

    @Test
    void testSentOrderXml() {
        String xml = "";
        String postiResponse = postSalesOrder.post(xml);
        assertNotNull(postiResponse);
        System.out.println("\n" + postiResponse);

    }
}
