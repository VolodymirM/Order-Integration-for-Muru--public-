package com.muru.purchaseorderintegration.datatransferservices;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.muru.purchaseorderintegration.datatransfercontrollers.PurchaseOrderController;
import com.muru.purchaseorderintegration.dataunits.netvisordata.PurchaseOrder;
import com.muru.purchaseorderintegration.dataunits.postidata.PurchaseOrderConfirm;
import com.muru.purchaseorderintegration.requests.netvisor.productrequests.ExtendedProductList;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.GetPurchaseOrder;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.GetVendorList;
import com.muru.purchaseorderintegration.requests.netvisor.purchaseordersrequests.PurchaseOrderChange;
import com.muru.purchaseorderintegration.requests.posti.purchaseordersrequests.GetPurchaseOrderConfirm;
import com.muru.purchaseorderintegration.requests.posti.purchaseordersrequests.PostPurchaseOrder;

@Service
public class PurchaseOrderTransferService extends OrderTransferService {

    @Autowired
    private PurchaseOrderController purchaseOrderController;

    @Autowired
    private GetPurchaseOrder getPurchaseOrder;

    @Autowired
    private PostPurchaseOrder postPurchaseOrder;

    @Autowired
    private GetPurchaseOrderConfirm getPurchaseOrderConfirm;

    @Autowired
    private PurchaseOrderChange purchaseOrderChange;

    @Autowired
    private GetVendorList getVendorList;

    @Autowired
    private ExtendedProductList extendedProductList;

    @Override
    protected void transferOrdersFromNetvisorToPosti() {
        try {
            Integer[] netvisorKeys = purchaseOrderController.getNetvisorKeys();
            if (netvisorKeys == null || netvisorKeys.length == 0)
                return;

            for (Integer netvisorKey : netvisorKeys) {
                try {
                    PurchaseOrder purchaseOrder = new PurchaseOrder(getPurchaseOrder.get(netvisorKey));
                    postPurchaseOrder.post(purchaseOrder.toPostiXml());
                    purchaseOrderChange.approveOrder(netvisorKey);
                } catch (Exception e) {
                    System.err.println("Error transferring purchase order with Netvisor key " + netvisorKey + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    protected void transferConfirmationsFromPostiToNetvisor() {
        try {
            String xml = getPurchaseOrderConfirm.get();
            if (xml == null || xml.isEmpty())
                return;

            PurchaseOrderConfirm confirm = new PurchaseOrderConfirm(xml, getPurchaseOrder, purchaseOrderChange, getVendorList, extendedProductList);
            purchaseOrderChange.deliver(confirm.toNetvisorXml());
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

}