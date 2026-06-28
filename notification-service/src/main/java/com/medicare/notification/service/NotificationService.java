package com.medicare.notification.service;

import com.medicare.notification.entity.NotificationLog;
import com.medicare.notification.repository.NotificationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationLogRepository repository;

    @Transactional
    public void sendEmail(String toEmail, String subject, String body) {
        // Print to Console to simulate SMTP dispatch
        System.out.println("=================================================");
        System.out.println("SIMULATING EMAIL DISPATCH");
        System.out.println("TO:      " + toEmail);
        System.out.println("SUBJECT: " + subject);
        System.out.println("BODY:    " + body);
        System.out.println("=================================================");

        NotificationLog log = NotificationLog.builder()
                .recipientEmail(toEmail)
                .subject(subject)
                .message(body)
                .status("SENT")
                .build();
        repository.save(log);
    }

    public List<NotificationLog> getHistory() {
        return repository.findAll();
    }
}
