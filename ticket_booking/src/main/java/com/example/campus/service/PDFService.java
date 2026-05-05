package com.example.campus.service;

import com.example.campus.entity.Event;
import com.example.campus.entity.Student;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class PDFService {

    private final QRCodeService qrCodeService;

    public PDFService(QRCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    public byte[] generateTicketPDF(Student student, Event event, String ticketId) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A6); // Smaller "Ticket" size

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Font styles
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.BLUE);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            // Title
            Paragraph title = new Paragraph("EVENT TICKET", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            // QR Code
            String qrContent = "TICKET:" + ticketId + "|STUDENT:" + student.getName() + "|EVENT:" + event.getTitle();
            byte[] qrBytes = qrCodeService.generateQRCodeBytes(qrContent, 150, 150);
            if (qrBytes != null) {
                Image qrImage = Image.getInstance(qrBytes);
                qrImage.setAlignment(Element.ALIGN_CENTER);
                document.add(qrImage);
            }

            document.add(new Paragraph(" "));
            document.add(new LineSeparator());
            document.add(new Paragraph(" "));

            // Details table (simplified using paragraphs for A6 size)
            document.add(new Paragraph("Event: " + event.getTitle(), valueFont));
            document.add(new Paragraph("Ticket ID: " + ticketId, valueFont));
            document.add(new Paragraph("Student: " + student.getName(), valueFont));
            document.add(new Paragraph("Date: " + event.getDate(), valueFont));
            document.add(new Paragraph("Day: " + (event.getDay() != null ? event.getDay() : "N/A"), valueFont));
            document.add(new Paragraph("Time: " + event.getTime(), valueFont));
            document.add(new Paragraph("Location: " + (event.getLocationAddress() != null ? event.getLocationAddress() : "TBA"), valueFont));
            
            document.add(new Paragraph(" "));
            document.add(new LineSeparator());
            document.add(new Paragraph(" "));
            
            Paragraph footer = new Paragraph("Thank you for joining the event!", labelFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (DocumentException | IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
