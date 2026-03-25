package com.example.agencelocal.controller;

import com.example.agencelocal.model.VenteTicket;
import com.example.agencelocal.repository.VenteTicketRepository;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
// ✅ Imports eksplisit — PAS wildcard, PAS java.awt.Image
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage; // ✅ BufferedImage OK — diferan ak java.awt.Image
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

@RestController
@RequestMapping("/agent/ticket")
public class TicketPdfController {

    @Autowired
    private VenteTicketRepository venteRepo;

    @GetMapping("/{venteId}/pdf")
    public ResponseEntity<byte[]> downloadTicketPdf(
            @PathVariable Long venteId,
            Authentication auth) {

        VenteTicket vente = venteRepo.findById(venteId).orElse(null);

        if (vente == null) {
            return ResponseEntity.notFound().build();
        }

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isOwner = vente.getUser() != null &&
                vente.getUser().getUsername().equals(auth.getName());

        if (!isAdmin && !isOwner) {
            return ResponseEntity.status(403).build();
        }

        try {
            byte[] pdfBytes = generateTicketPdf(vente);
            String filename = "ticket-" + vente.getTicketCode().substring(0, 8) + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    private byte[] generateTicketPdf(VenteTicket vente) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        PageSize ticketSize = new PageSize(420, 240);
        PdfWriter   writer  = new PdfWriter(baos);
        PdfDocument pdf     = new PdfDocument(writer);
        Document    doc     = new Document(pdf, ticketSize);
        doc.setMargins(16, 16, 16, 16);

        DeviceRgb bleuClair = new DeviceRgb(66,  153, 225);
        DeviceRgb vert      = new DeviceRgb(72,  187, 120);
        DeviceRgb blanc     = new DeviceRgb(255, 255, 255);
        DeviceRgb gris      = new DeviceRgb(160, 170, 190);

        PdfFont fontBold   = PdfFontFactory.createFont("Helvetica-Bold");
        PdfFont fontNormal = PdfFontFactory.createFont("Helvetica");
        PdfFont fontMono   = PdfFontFactory.createFont("Courier");

        Table layout = new Table(UnitValue.createPercentArray(new float[]{62f, 38f}))
                .useAllAvailableWidth();

        // ── KOLÒN GÒCH ──
        Cell leftCell = new Cell().setBorder(null).setPaddingRight(12);

        leftCell.add(new Paragraph("TICKETLINE")
                .setFont(fontBold).setFontSize(13)
                .setFontColor(bleuClair).setMarginBottom(2));

        leftCell.add(new Paragraph("---------------------------")
                .setFont(fontNormal).setFontSize(6)
                .setFontColor(gris).setMarginBottom(6));

        String titre = "Evenement";
        if (vente.getEvenement() != null) {
            if (vente.getEvenement().getTitre() != null) {
                titre = vente.getEvenement().getTitre();
            } else if (vente.getEvenement().getNom() != null) {
                titre = vente.getEvenement().getNom();
            }
        }
        leftCell.add(new Paragraph(titre)
                .setFont(fontBold).setFontSize(14)
                .setFontColor(blanc).setMarginBottom(4));

        if (vente.getEvenement() != null && vente.getEvenement().getCategorie() != null) {
            leftCell.add(new Paragraph(vente.getEvenement().getCategorie())
                    .setFont(fontNormal).setFontSize(9)
                    .setFontColor(bleuClair).setMarginBottom(8));
        }

        if (vente.getEvenement() != null && vente.getEvenement().getDateDebut() != null) {
            leftCell.add(new Paragraph("Date : " +
                    vente.getEvenement().getDateDebut()
                            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    .setFont(fontNormal).setFontSize(9)
                    .setFontColor(gris).setMarginBottom(4));
        }

        if (vente.getAgenceLocal() != null) {
            leftCell.add(new Paragraph(vente.getAgenceLocal().getNomAgence())
                    .setFont(fontNormal).setFontSize(9)
                    .setFontColor(gris).setMarginBottom(8));
        }

        leftCell.add(new Paragraph(
                vente.getNombreTicket() + " ticket(s)  x  " +
                String.format("%.0f", vente.getPrixVenteUnitaire()) + " HTG")
                .setFont(fontNormal).setFontSize(9)
                .setFontColor(gris).setMarginBottom(2));

        leftCell.add(new Paragraph("TOTAL : " +
                String.format("%.0f", vente.getMontantTotal()) + " HTG")
                .setFont(fontBold).setFontSize(13)
                .setFontColor(vert).setMarginBottom(8));

        leftCell.add(new Paragraph("---------------------------")
                .setFont(fontNormal).setFontSize(6)
                .setFontColor(gris).setMarginBottom(4));

        String code = vente.getTicketCode();
        String codeDisplay = code.substring(0, 8) + "..." + code.substring(code.length() - 4);
        leftCell.add(new Paragraph("CODE : " + codeDisplay)
                .setFont(fontMono).setFontSize(8)
                .setFontColor(bleuClair));

        if (vente.getDateVente() != null) {
            leftCell.add(new Paragraph("Vendu le : " +
                    vente.getDateVente().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                    .setFont(fontNormal).setFontSize(7)
                    .setFontColor(gris));
        }

        layout.addCell(leftCell);

        // ── KOLÒN DWAT — QR CODE ──
        Cell rightCell = new Cell().setBorder(null)
                .setTextAlignment(TextAlignment.CENTER)
                .setHorizontalAlignment(HorizontalAlignment.CENTER);

        byte[] qrBytes = generateQRCode(vente.getTicketCode(), 150);

        // ✅ com.itextpdf.layout.element.Image — pa java.awt.Image
        Image qrImage = new Image(ImageDataFactory.create(qrBytes))
                .setWidth(110).setHeight(110)
                .setHorizontalAlignment(HorizontalAlignment.CENTER)
                .setMarginTop(10);

        rightCell.add(qrImage);

        rightCell.add(new Paragraph("Scanner pour valider")
                .setFont(fontNormal).setFontSize(7)
                .setFontColor(gris).setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(4));

        rightCell.add(new Paragraph("TICKET VALIDE")
                .setFont(fontBold).setFontSize(8)
                .setFontColor(vert).setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(2));

        layout.addCell(rightCell);

        doc.add(layout);
        doc.close();

        return baos.toByteArray();
    }

    private byte[] generateQRCode(String ticketCode, int size)
            throws WriterException, Exception {

        String qrContent = "TICKETLINE:VALIDATE:" + ticketCode;

        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);

        QRCodeWriter writer    = new QRCodeWriter();
        BitMatrix    bitMatrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, size, size, hints);

        // ✅ BufferedImage (java.awt.image.BufferedImage) — pa java.awt.Image
        BufferedImage qrBuffered = MatrixToImageWriter.toBufferedImage(bitMatrix);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(qrBuffered, "PNG", out);
        return out.toByteArray();
    }
}