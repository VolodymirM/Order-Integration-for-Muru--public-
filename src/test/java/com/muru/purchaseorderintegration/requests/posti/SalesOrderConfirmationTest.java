package com.muru.purchaseorderintegration.requests.posti;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.muru.purchaseorderintegration.dataunits.postidata.SalesOrderConfirm;
import com.muru.purchaseorderintegration.notifications.EmailNotification;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.GetSalesOrder;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderChange;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderComment;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderList;
import com.muru.purchaseorderintegration.requests.posti.salesordersrequests.GetSalesOrderConfirm;

@SpringBootTest
public class SalesOrderConfirmationTest {

    @Autowired
    private SalesOrderList salesOrderList;

    @Autowired
    private GetSalesOrder getSalesOrder;
    
    @Autowired
    private GetSalesOrderConfirm salesOrderConfirmation;

    @Autowired
    private SalesOrderChange salesOrderChange;

    @Autowired
    private SalesOrderComment salesOrderComment;

    @Autowired
    private EmailNotification emailNotification;

    @Test
    void salesOrderListTest() {
        String response = salesOrderList.get();
        assertNotNull(response);
        System.out.println(response);
    }

    @Test
    void testGetSalesOrder() {
        String response = getSalesOrder.getById(2);
        assertNotNull(response);
        System.out.println(response);
    }

    @Test
    void testOrderConfirmationGet() {
        String response = salesOrderConfirmation.get();
        assertNotNull(response);
        System.out.println(response);
    }

    @Test
    void testAddComment() {
        String response = salesOrderComment.addComment(23, "New Test comment");
        assertNotNull(response);
        System.out.println(response);
    }
    
    @Test
    void deliverSalesOrder() {
        String xml = """
<Orders xmlns="http://www.posti.com/wms/postiwmsxml/OutSalesOrderConfirmation/2016/1">
<Order CustomerPONo="4" OrderNo="1180384/01">
<MetaData CreationDateTime="2025-10-09T10:22:30.025933+03:00" DocumentType="OutSalesOrderConfirmation" Language="EN" MessageIdentifier="6077118" ReceiverOrganizationId="491"/>
<References>
<Reference Name="sendersReference2" Value="M.Hudd"/>
</References>
<OrderLines>
<OrderLine CustomerLinePONo="10" OrderedQty="140" OriginalOrderedQty="140" PrimeLineNo="10" ShipNode="83" ShippedQuantity="20">
<ShipmentLines>
<ShipmentLine ActualQuantity="140" CustomerPoLineNo="10" CustomerPoNo="133" ItemID="5086" ProductClass="UN" Quantity="140" ShipmentLineNo="10" UnitOfMeasure="PCE">
<Shipment ActualShipmentDate="2025-10-08T14:54:00+03:00" EnterpriseCode="491" FreightTerms="F19" ProNo="1251712" ShipNode="83" ShipmentNo="2147611" TotalWeight="30.20" TotalWeightUOM="KG"/>
<ShipmentTagSerials>
<ShipmentTagSerial LotNumber="17042025M" Quantity="140"/>
</ShipmentTagSerials>
<ContainerDetails>
<ContainerDetail>
<Container TrackingNo="JJFI67928700491251712"/>
</ContainerDetail>
</ContainerDetails>
</ShipmentLine>
</ShipmentLines>
</OrderLine>
</OrderLines>
</Order>
</Orders>
            """;
        SalesOrderConfirm salesOrderConfirm = new SalesOrderConfirm(getSalesOrder, salesOrderComment, salesOrderChange, xml);
        assertNotNull(salesOrderConfirm);
        
        if (!salesOrderConfirm.getDeliveredOrderIds().isEmpty())
            emailNotification.send(salesOrderConfirm.getDeliveredOrderIds());
    }
}
