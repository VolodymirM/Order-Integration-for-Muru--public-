package com.muru.purchaseorderintegration.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.muru.purchaseorderintegration.datatransferservices.ProductTransferService;
import com.muru.purchaseorderintegration.datatransferservices.PurchaseOrderTransferService;
import com.muru.purchaseorderintegration.datatransferservices.SalesOrderTransferService;
import com.muru.purchaseorderintegration.requests.netvisor.productrequests.ExtendedProductList;
import com.muru.purchaseorderintegration.requests.posti.connectiontestrequests.GetItem;

@Service
public class Application {

    @Autowired
    private ExtendedProductList extendedProductList;

    @Autowired
    private GetItem getItem;

    @Autowired
    private ProductTransferService productTransferService;

    @Autowired
    private PurchaseOrderTransferService purchaseOrderTransferService;

    @Autowired
    private SalesOrderTransferService salesOrderTransferService;

    @Scheduled(fixedDelayString = "#{${application.sleeptime} * 60 * 1000}", initialDelay = 1000)
    public void run() {
        try {
            productTransferService.transfer();
            purchaseOrderTransferService.transfer();
            salesOrderTransferService.transfer();
        } catch (Exception e) {
            System.err.println("Error during data transfer: " + e.getMessage());
        }
    }

    public boolean testConnection() {

        try {
            String response = extendedProductList.get();
            if (response != null) {
                System.out.println("Connection test to Netvisor system successful.");
            } else {
                System.err.println("ERROR: Connection test to Netvisor system failed.");
                System.err.println("Check your internet connection and used credentials in \"application.properties\" file. ");
                return false;
            }
        } catch (Exception e) {
            System.err.println("ERROR: Connection test to Netvisor system failed.");
            System.err.println("Check your internet connection and used credentials in \"application.properties\" file. ");
            return false;
        }

        try {
            String response = getItem.get();
            if (response != null) {
                System.out.println("Connection test to Posti system successful.\n");
                
                try {Thread.sleep(1000);} 
                catch (InterruptedException e) {Thread.currentThread().interrupt();}
                
                return true;
            } else {
                System.err.println("ERROR: Connection test to Posti system failed.");
                System.err.println("Check your internet connection and used credentials in \"application.properties\" file. ");
                return false;
            }
        } catch (Exception e) {
            System.err.println("ERROR: Connection test to Posti system failed.");
            System.err.println("Check your internet connection and used credentials in \"application.properties\" file. ");
            return false;
        }

    }

}
