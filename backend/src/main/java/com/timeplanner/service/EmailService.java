package com.timeplanner.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService
{
    private final JavaMailSender mailSender;
    private final String senderEmail;

    public EmailService(JavaMailSender mailSender, @Value("${spring.mail.username}") String senderEmail)
    {
        this.mailSender = mailSender;
        this.senderEmail = senderEmail;
    }

    @Async
    public void sendOtpEmail(String toEmail, String otpCode)
    {
        SimpleMailMessage message=new SimpleMailMessage();
        message.setTo(toEmail);
        message.setFrom(senderEmail);
        message.setSubject("TimePlanner authentication code");
        message.setText("Hello, \n\n" +
                "Your authentication code is: " + otpCode + "\n\n" +
                "This code is available for 5 minutes. Do not share it with anyone. \n\n");
        mailSender.send(message);
    }
}
