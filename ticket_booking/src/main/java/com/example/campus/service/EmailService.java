package com.example.campus.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import com.example.campus.entity.Event;
import com.example.campus.entity.Student;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;

import java.util.Random;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final QRCodeService qrCodeService;
    private final PDFService pdfService;

    public EmailService(JavaMailSender mailSender, QRCodeService qrCodeService, PDFService pdfService) {
        this.mailSender = mailSender;
        this.qrCodeService = qrCodeService;
        this.pdfService = pdfService;
    }

    public String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    public void sendOtpEmail(String toEmail, String otp) {
        System.out.println("==================================================");
        System.out.println("OTP GENERATED FOR: " + toEmail);
        System.out.println("OTP CODE: " + otp);
        System.out.println("==================================================");

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Your OTP for Ticket Booking Event Registration");
            message.setText("Welcome to Ticket Booking Event!\n\nYour OTP for registration is: " + otp + "\n\nPlease enter this code to verify your account.");
            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void sendTicketBookingEmail(String toEmail, Student student, Event event, String ticketId) {
        String qrContent = "TICKET:" + ticketId + "|EVENT:" + event.getTitle() + "|STUDENT:" + student.getName();
        byte[] qrCodeBytes = qrCodeService.generateQRCodeBytes(qrContent, 300, 300);
        
        // Generate PDF Ticket
        byte[] pdfBytes = pdfService.generateTicketPDF(student, event, ticketId);

        String subject = "🎫 Ticket Booking Confirmed - " + event.getTitle();

        String htmlBody = "<!DOCTYPE html>"
            + "<html><head><meta charset='UTF-8'></head><body style='font-family: Arial, sans-serif; background-color: #f4f8fb; padding: 20px;'>"
            + "<div style='max-width: 600px; margin: 0 auto; background: #ffffff; border-radius: 16px; box-shadow: 0 4px 20px rgba(0,0,0,0.08); overflow: hidden;'>"
            + "<div style='background: linear-gradient(135deg, #8b0000, #6a0000); padding: 30px; text-align: center;'>"
            + "<h1 style='color: #ffffff; margin: 0; font-size: 24px;'>🎫 Ticket Booking Confirmed!</h1>"
            + "<p style='color: #ffd7d7; margin: 5px 0 0; font-size: 14px;'>Thank you for joining the event!</p>"
            + "</div>"
            + "<div style='padding: 30px;'>"
            + "<p style='font-size: 16px; color: #334155;'>Dear " + student.getName() + ",</p>"
            + "<p style='font-size: 16px; color: #334155;'>Your registration for <b>" + event.getTitle() + "</b> is successful. Please find your ticket details below and the attached PDF ticket.</p>"
            
            + "<div style='background: #fff5f5; border-radius: 12px; padding: 20px; margin: 20px 0; border: 1px solid #feb2b2;'>"
            + "<h2 style='color: #8b0000; margin-top: 0; font-size: 18px;'>📌 Event Summary</h2>"
            + "<table style='width: 100%; font-size: 15px; color: #4a5568;'>"
            + "<tr><td style='padding: 5px 0;'><b>Date:</b></td><td>" + event.getDate() + "</td></tr>"
            + "<tr><td style='padding: 5px 0;'><b>Day:</b></td><td>" + (event.getDay() != null ? event.getDay() : "N/A") + "</td></tr>"
            + "<tr><td style='padding: 5px 0;'><b>Time:</b></td><td>" + event.getTime() + "</td></tr>"
            + "<tr><td style='padding: 5px 0;'><b>Location:</b></td><td>" + (event.getLocationAddress() != null ? event.getLocationAddress() : "TBA") + "</td></tr>"
            + "<tr><td style='padding: 5px 0;'><b>Ticket ID:</b></td><td style='color: #c53030; font-weight: bold;'>" + ticketId + "</td></tr>"
            + "</table>"
            + "</div>"

            + "<div style='text-align: center;'>"
            + "<p style='color: #718096; font-size: 14px;'>Scan your QR Code for entry:</p>"
            + "<img src='cid:qrcode' alt='QR Code' style='width: 200px; height: 200px; border: 2px solid #8b0000; border-radius: 10px; padding: 5px;' />"
            + "</div>"
            
            + "<p style='font-size: 16px; color: #334155; margin-top: 20px;'><b>Thank you for joining the event!</b> We look forward to seeing you there.</p>"
            + "</div>"
            + "<div style='background: #f7fafc; padding: 20px; text-align: center; font-size: 12px; color: #a0aec0;'>"
            + "Ticket Booking Event System | VEL TECH UNIVERSITY"
            + "</div>"
            + "</div></body></html>";

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            // Inline QR Code
            if (qrCodeBytes != null) {
                ByteArrayDataSource qrDataSource = new ByteArrayDataSource(qrCodeBytes, "image/png");
                helper.addInline("qrcode", qrDataSource);
            }
            
            // PDF Attachment
            if (pdfBytes != null) {
                ByteArrayDataSource pdfDataSource = new ByteArrayDataSource(pdfBytes, "application/pdf");
                helper.addAttachment("Event_Ticket_" + ticketId + ".pdf", pdfDataSource);
            }

            mailSender.send(mimeMessage);
            System.out.println("Email with PDF ticket sent to " + toEmail);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    public void sendPaymentConfirmation(String toEmail, Event event) {
        // Simplified version if needed elsewhere
        sendOtpEmail(toEmail, "Payment Confirmed for " + event.getTitle());
    }
}
