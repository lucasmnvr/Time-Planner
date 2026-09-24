package com.timeplanner.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest
{
    @Mock
    private JavaMailSender mailSender;
    @Captor
    private ArgumentCaptor<SimpleMailMessage> messageCaptor;
    private EmailService emailService;

    private final String SENDER_EMAIL = "noreply@timeplanner.com";
    private final String DEST_EMAIL = "test@gmail.com";
    private final String OTP_CODE = "123456";

    @BeforeEach
    void setUp()
    {
        emailService = new EmailService(mailSender, SENDER_EMAIL);
    }

    @Test
    void sendOtpEmail_Success_ConstructsAndSendsEmail()
    {
        emailService.sendOtpEmail(DEST_EMAIL, OTP_CODE);
        verify(mailSender, times(1)).send(messageCaptor.capture());
        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertNotNull(sentMessage.getTo());
        assertEquals(DEST_EMAIL, sentMessage.getTo()[0]);
        assertEquals(SENDER_EMAIL, sentMessage.getFrom());
        assertEquals("TimePlanner authentication code", sentMessage.getSubject());
        assertNotNull(sentMessage.getText());
        assertTrue(sentMessage.getText().contains(OTP_CODE));
    }
}