package festivalmanager.ticketing;


import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;
import java.util.Random;
import java.io.IOException;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.util.Base64;


@Entity
public class Ticket {


    private String status;
    private String customerName;
    private Double ticketPrice;
    private String ticketType;
	private Long festivalId;
    private String qrCodeImage;
	private LocalDateTime saleDate;

    private @EmbeddedId TicketId ticketId = new TicketId();

	@SuppressWarnings("unused")public Ticket(){}

    public Ticket(String customerName,Long festivalId) {
        this.customerName = customerName;
        this.festivalId = festivalId;
    }
    
    /** 
     * @throws WriterException
     * @throws IOException
     */
    public void generateQRCode() throws WriterException, IOException {
        this.qrCodeImage = generateQR(this.ticketId.getTicketNumber(), 200, 200);
    }

    public static String generateQR(String text, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
        byte[] pngData = pngOutputStream.toByteArray();
        return Base64.getEncoder().encodeToString(pngData);
    }

	// An inner class for creating a ticket number, which acts as a unique identifier for a ticket
	@Embeddable
	public static final class TicketId {

		private String ticketNumber;
		private Random random = new Random();
		public TicketId(){
			this.ticketNumber = String.format("%08d", random.nextInt(100000000));
		}

		public String getTicketNumber() {
			return ticketNumber;
		}

		//Returns true, if a given ticketNumber string is equal to the inherent ticketNumber string of the object
		public boolean numberCheck(String ticketNumber){
            return this.ticketNumber.equals(ticketNumber);
        }
	}

    public String getCustomerName() {
        return customerName;
    }

	public TicketId getTicketID(){return ticketId;}

	public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }   
    public String getStatus() {
        return status;
    }  
    public void setStatus(String status) {
        this.status = status;
    }
    public void setTicketPrice(Double ticketPrice) {
        this.ticketPrice = ticketPrice;
    }
    public Double getTicketPrice() {
        return ticketPrice;
    }
    public void setTicketType(String ticketType){
        this.ticketType = ticketType;
    }
    public String getTicketType(){
        return ticketType;
    }
    public void setFestivalId(Long festivalId) {
        this.festivalId = festivalId;
    }
    public Long getFestivalId() {
        return festivalId;
    }
    public String getQrCodeImage() {
        return qrCodeImage;
    }
	public LocalDateTime getSaleDate() {
		return saleDate;
	}

	public void setSaleDate(LocalDateTime saleDate) {
		this.saleDate = saleDate;
	}

}

