package com.muru.purchaseorderintegration.datatransfercontrollers;

import java.time.LocalDate;
import java.util.LinkedList;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public abstract class Controller {

    protected LocalDate currentDate;
    protected LinkedList<Integer> usedNetvisorKeys;

    public Controller() {
        this.currentDate = LocalDate.now();
        this.usedNetvisorKeys = new LinkedList<>();
    }

    public Integer[] getNetvisorKeys() {
        checkTheDate();
        LinkedList<Integer> netvisorKeys = getTodaysNetvisorKeys();
        
        netvisorKeys.removeIf(usedNetvisorKeys::contains);
        usedNetvisorKeys.addAll(netvisorKeys);

        return netvisorKeys.toArray(Integer[]::new);
    }

    protected void checkTheDate() {
        LocalDate now = LocalDate.now();
        if (now.isAfter(this.currentDate)) {
            this.currentDate = now;
            this.usedNetvisorKeys.clear();
        }
    }

    protected String getTagValue(Element elem, String tag) {
        NodeList nl = elem.getElementsByTagName(tag);
        if (nl.getLength() > 0 && nl.item(0).getFirstChild() != null) {
            return nl.item(0).getFirstChild().getNodeValue();
        }
        return "";
    }

    protected abstract void initUsedNetvisorKeys();
    protected abstract LinkedList<Integer> getTodaysNetvisorKeys();

}
