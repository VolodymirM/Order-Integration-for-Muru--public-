package com.muru.purchaseorderintegration.notifications;

import java.util.LinkedList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.muru.purchaseorderintegration.configurations.EmailConfig;

import jakarta.annotation.PostConstruct;

@Component
public class EmailNotification {

    @Autowired
    private JavaMailSender emailSender;

    @Autowired
    private EmailConfig emailConfig;

    private SimpleMailMessage message;

    @PostConstruct
    public void init() {
        message = new SimpleMailMessage();
        message.setFrom(emailConfig.getFrom());
        message.setTo(emailConfig.getTo());
        message.setSubject("🔔 Notification: Uninvoiced Sales Orders 🔔");
    }
    
    public void send(LinkedList<Integer> uninvoicedOrderNumbers) {
        StringBuilder ordersList = new StringBuilder();
        for (Integer orderNumber : uninvoicedOrderNumbers) {
            ordersList.append(" #").append(orderNumber);
        }
        message.setText(String.format("""
            Dear user,

            You have the following sales orders that haven’t been invoiced yet:%s
            
            For more details, please check Netvisor → Sales → My tasks in progress (Sales).

            Sincerely,
            Your Integration
            """, ordersList.toString()));
        emailSender.send(message);
    }

}
