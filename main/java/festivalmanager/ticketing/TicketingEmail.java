package festivalmanager.ticketing;

import java.io.ByteArrayOutputStream;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.RectangleReadOnly;
import com.itextpdf.text.pdf.PdfWriter;

import festivalmanager.festivals.Festival;
import festivalmanager.festivals.FestivalManager;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.BadElementException;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Element;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.Font;
import com.google.zxing.WriterException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.MimeMessageHelper;
import javax.mail.internet.MimeMessage;
import java.util.Base64;
import java.io.ByteArrayInputStream;
import javax.mail.MessagingException;
import java.io.IOException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;

@Service
public class TicketingEmail {
    private FestivalManager festivalManager;

    private final JavaMailSenderImpl javaMailSender;

	private SimpleMailMessage message = new SimpleMailMessage();

    public TicketingEmail(JavaMailSenderImpl javaMailSender, FestivalManager festivalManager){
        this.javaMailSender = javaMailSender;
        this.festivalManager = festivalManager;
    }

    
    /** 
     * @param to
     * @param subject
     * @param ticket
     * @throws WriterException
     * @throws IOException
     * @throws MessagingException
     * @throws BadElementException
     * @throws DocumentException
     */
    public void sendEmail(String to, String subject, Ticket ticket) throws WriterException, IOException,
					MessagingException, BadElementException, DocumentException {
        ticket.generateQRCode();
        ByteArrayInputStream imageStream = new ByteArrayInputStream(
			Base64.getDecoder().decode(ticket.getQrCodeImage())
		);
        ByteArrayResource imageResource = new ByteArrayResource(imageStream.readAllBytes());
        
         // Create iText Image from ByteArrayResource
        Image qrCodeImage = null;
        try {
            qrCodeImage = Image.getInstance(imageResource.getByteArray());
        } catch (BadElementException e) {
            System.err.println("Error creating image: " + e.getMessage());
            throw e;
        }

         // Generate PDF
         ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
         Document document = new Document(new RectangleReadOnly(595, 421));
         ByteArrayResource pdfResource = null;
         String festivalName = festivalManager.readFestival(ticket.getFestivalId()).getName();
         try {
            PdfWriter.getInstance(document, pdfOutputStream);
            document.open();
            
            // Create title
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, BaseColor.BLUE);
            Paragraph title = new Paragraph(festivalName, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(20); 
            document.add(title);
            // Create table
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(80);
            table.setSpacingBefore(10);
            table.setHorizontalAlignment(Element.ALIGN_CENTER);

            // Add text cell
            Font font = new Font(Font.FontFamily.HELVETICA, 30, Font.BOLD, BaseColor.DARK_GRAY);
            Phrase phrase = new Phrase("Simply show this ticket at the entrance", font);
            PdfPCell textCell = new PdfPCell(phrase);
            textCell.setFixedHeight(200);
            textCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            textCell.setBackgroundColor(BaseColor.YELLOW);
            textCell.setRotation(90);
            table.addCell(textCell);

            // Add QR code cell
            PdfPCell qrCodeCell = new PdfPCell(qrCodeImage, true);
            qrCodeCell.setFixedHeight(120);
            table.addCell(qrCodeCell);

            // Add table to document
            document.add(table);
            
            Font infoFont = new Font(Font.FontFamily.HELVETICA, 22, Font.NORMAL, BaseColor.BLACK);
            // Create new table
            PdfPTable infoTable = new PdfPTable(2); // 2 columns

            // Add Ticket Holder cell
            PdfPCell ticketHolderCell = new PdfPCell(new Phrase("Ticket Holder: ", infoFont));
            infoTable.addCell(ticketHolderCell);
            PdfPCell ticketHolderNameCell = new PdfPCell(new Phrase(ticket.getCustomerName(), infoFont));
            infoTable.addCell(ticketHolderNameCell);

            // Add Ticket Type cell
            PdfPCell ticketTicketTypeCell = new PdfPCell(new Phrase("Ticket Type: ", infoFont));
            infoTable.addCell(ticketTicketTypeCell);
            PdfPCell ticketTicketTypeNameCell = new PdfPCell(new Phrase(ticket.getTicketType(), infoFont));
            infoTable.addCell(ticketTicketTypeNameCell);

            // Add Festival Start cell
            PdfPCell festivalStartCell = new PdfPCell(new Phrase("Festival Start: ", infoFont));
            infoTable.addCell(festivalStartCell);
            Festival festival = festivalManager.readFestival(ticket.getFestivalId());
            Phrase festivalStartName = new Phrase(festival.getStartFormatted(), infoFont);
            PdfPCell festivalStartNameCell = new PdfPCell(festivalStartName);
            infoTable.addCell(festivalStartNameCell);

            // Add Festival End cell
            PdfPCell festivalEndCell = new PdfPCell(new Phrase("Festival End: ", infoFont));
            infoTable.addCell(festivalEndCell);
            Phrase festivalEndName = new Phrase(festival.getEndFormatted(), infoFont);
            PdfPCell festivalEndNameCell = new PdfPCell(festivalEndName);
            infoTable.addCell(festivalEndNameCell);

            // Add info table to document
            document.add(infoTable);
            
            document.close();
            pdfResource = new ByteArrayResource(pdfOutputStream.toByteArray());
        } catch (DocumentException e) {
            System.err.println("Error creating document: " + e.getMessage());
            throw e;
        }


         // Send email
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setSubject(subject);
        helper.setTo(to);
        String htmlContent = "<p>Dear " + ticket.getCustomerName() + ",</p>"
            + "<p>Thank you for your purchase! "
             +"We are thrilled to have you join us for the upcoming event, " 
             + festivalName + ".</p>"
            + "<p>You will find your ticket attached to this email. "
             +"This ticket is your entry pass, and feel free to join us at any of the festival days.</p>"
            + "<p>If you have any questions or need further assistance, "
             +"feel free to reply to this email or contact our customer support.</p>"
            + "<p>We look forward to seeing you at " + festivalName +"!</p>"
            + "<p>Best regards,<br/>FVIV GmbH</p>";
            helper.setText(htmlContent, true);
        helper.addAttachment("ticket.pdf", pdfResource, "application/pdf");
        javaMailSender.send(message);
    }

	public SimpleMailMessage getMessage() {
		return message;
	}
}
