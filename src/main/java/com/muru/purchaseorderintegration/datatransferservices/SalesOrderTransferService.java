package com.muru.purchaseorderintegration.datatransferservices;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.muru.purchaseorderintegration.datatransfercontrollers.SalesOrderController;
import com.muru.purchaseorderintegration.dataunits.netvisordata.SalesOrder;
import com.muru.purchaseorderintegration.dataunits.postidata.SalesOrderConfirm;
import com.muru.purchaseorderintegration.notifications.EmailNotification;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.GetCustomer;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.GetSalesOrder;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderChange;
import com.muru.purchaseorderintegration.requests.netvisor.salesordersrequests.SalesOrderComment;
import com.muru.purchaseorderintegration.requests.posti.salesordersrequests.GetSalesOrderConfirm;
import com.muru.purchaseorderintegration.requests.posti.salesordersrequests.PostSalesOrder;

@Service
public class SalesOrderTransferService extends OrderTransferService {

    @Autowired
    private SalesOrderController salesOrderController;

    @Autowired
    private GetSalesOrder getSalesOrder;

    @Autowired
    private GetCustomer getCustomer;

    @Autowired
    private PostSalesOrder postSalesOrder;

    @Autowired
    private GetSalesOrderConfirm getSalesOrderConfirm;

    @Autowired
    private SalesOrderChange salesOrderChange;

    @Autowired
    private SalesOrderComment salesOrderComment;

    @Autowired
    private EmailNotification emailNotification;

    @Override
    protected void transferOrdersFromNetvisorToPosti() {
        try {
            Integer[] netvisorKeys = salesOrderController.getNetvisorKeys();
            if (netvisorKeys == null || netvisorKeys.length == 0)
                return;

            for (Integer netvisorKey : netvisorKeys) {
                try {
                    String salesOrderXml = getSalesOrder.get(netvisorKey);
                    SalesOrder salesOrder = new SalesOrder(salesOrderXml, getCustomer);
                    postSalesOrder.post(salesOrder.toPostiXml());
                } catch (Exception e) {
                    System.err.println("Error transferring sales order with Netvisor key " + netvisorKey + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    protected void transferConfirmationsFromPostiToNetvisor() {
        try {
            String orderConfirmXml = getSalesOrderConfirm.get();
            if (orderConfirmXml == null || orderConfirmXml.isEmpty())
                return;

            SalesOrderConfirm salesOrderConfirm = new SalesOrderConfirm(getSalesOrder, salesOrderComment, salesOrderChange, orderConfirmXml);
            if (!salesOrderConfirm.getDeliveredOrderIds().isEmpty())
                emailNotification.send(salesOrderConfirm.getDeliveredOrderIds());
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

}
