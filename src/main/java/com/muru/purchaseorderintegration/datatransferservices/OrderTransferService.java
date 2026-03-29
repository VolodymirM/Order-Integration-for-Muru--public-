package com.muru.purchaseorderintegration.datatransferservices;

public abstract class OrderTransferService {

    public void transfer() {
        transferOrdersFromNetvisorToPosti();
        transferConfirmationsFromPostiToNetvisor();
    }

    protected abstract void transferOrdersFromNetvisorToPosti();
    protected abstract void transferConfirmationsFromPostiToNetvisor();

}
