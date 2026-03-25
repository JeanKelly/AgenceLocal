package com.example.agencelocal.service;

import com.example.agencelocal.model.VenteTicket;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

@Service
public class TicketPdfService {

    // ═══════════════════════════════════════
    // JENERE QR CODE — retounen byte[]
    // ═══════════════════════════════════════
    public byte[] generateQrCode(String content, int size) throws WriterException, IOException {
        QRCodeWriter writer = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, 1);
        hints.put(EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H);

        BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        return baos.toByteArray();
    }

    // ═══════════════════════════════════════
    // JENERE PDF TICKET — retounen byte[]
    // ═══════════════════════════════════════
    public byte[] generateTicketPdf(VenteTicket vente) throws Exception {

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer   = new PdfWriter(baos);
        PdfDocument pdf    = new PdfDocument(writer);
        Document document  = new Document(pdf, PageSize.A5);
        document.setMargins(30, 40, 30, 40);

        // Coulè
        DeviceRgb bleu     = new DeviceRgb(66,  153, 225);
        DeviceRgb bleufonce = new DeviceRgb(44, 82, 130);
        DeviceRgb vertclair = new DeviceRgb(72, 187, 120);
        DeviceRgb grisClair = new DeviceRgb(248, 250, 252);
        DeviceRgb grisBord  = new DeviceRgb(226, 232, 240);
        DeviceRgb texteGris = new DeviceRgb(100, 116, 139);

        // ─── HEADER ───────────────────────────────────
        Table header = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBackgroundColor(bleufonce)
                .setBorderRadius(new com.itextpdf.layout.properties.BorderRadius(8));

        Cell headerCell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPadding(16);

        // Logo + Nom
        Paragraph logo = new Paragraph("🎟  TicketLine")
                .setFontSize(22)
                .setBold()
                .setFontColor(ColorConstants.WHITE)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(4);
        headerCell.add(logo);

        Paragraph sousTitre = new Paragraph("BILLET D'ENTRÉE OFFICIEL")
                .setFontSize(9)
                .setFontColor(new DeviceRgb(148, 163, 184))
                .setTextAlignment(TextAlignment.CENTER)
                .setCharacterSpacing(2f);
        headerCell.add(sousTitre);

        header.addCell(headerCell);
        document.add(header);
        document.add(new Paragraph("\n").setFontSize(4));

        // ─── NOM EVENEMENT ────────────────────────────
        String nomEvenement = vente.getEvenement() != null
                ? (vente.getEvenement().getTitre() != null
                    ? vente.getEvenement().getTitre()
                    : vente.getEvenement().getNom())
                : "Évènement";

        Paragraph nomEv = new Paragraph(nomEvenement)
                .setFontSize(18)
                .setBold()
                .setFontColor(bleufonce)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(4);
        document.add(nomEv);

        // Catégorie badge
        if (vente.getEvenement() != null && vente.getEvenement().getCategorie() != null) {
            Paragraph cat = new Paragraph(vente.getEvenement().getCategorie().toUpperCase())
                    .setFontSize(8)
                    .setBold()
                    .setFontColor(bleu)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setCharacterSpacing(1.5f)
                    .setMarginBottom(10);
            document.add(cat);
        }

        // ─── LIGNE SEPARATRICE ────────────────────────
        LineSeparator sep = new LineSeparator(new SolidLine(0.5f));
        sep.setStrokeColor(grisBord);
        sep.setMarginBottom(12);
        document.add(sep);

        // ─── INFO SECTION (2 kolòn) ───────────────────
        Table infoTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(12);

        // Date debut
        String dateStr = "—";
        if (vente.getEvenement() != null && vente.getEvenement().getDateDebut() != null) {
            dateStr = vente.getEvenement().getDateDebut()
                    .format(DateTimeFormatter.ofPattern("dd MMMM yyyy",
                            java.util.Locale.FRENCH));
        }
        infoTable.addCell(infoCell("📅 Date", dateStr, grisClair, grisBord));

        // Prix
        String prixStr = vente.getPrixVenteUnitaire() != null
                ? String.format("%.2f HTG", vente.getPrixVenteUnitaire())
                : "—";
        infoTable.addCell(infoCell("💰 Prix unitaire", prixStr, grisClair, grisBord));

        // Quantite
        String qtyStr = vente.getNombreTicket() != null
                ? vente.getNombreTicket() + " ticket(s)"
                : "1";
        infoTable.addCell(infoCell("🎫 Quantité", qtyStr, grisClair, grisBord));

        // Total
        String totalStr = vente.getMontantTotal() != null
                ? String.format("%.2f HTG", vente.getMontantTotal())
                : "—";
        infoTable.addCell(infoCell("💳 Total payé", totalStr, new DeviceRgb(240,253,244), new DeviceRgb(134,239,172)));

        document.add(infoTable);

        // Acheteur
        if (vente.getUser() != null) {
            Table buyerTable = new Table(UnitValue.createPercentArray(new float[]{1}))
                    .setWidth(UnitValue.createPercentValue(100))
                    .setMarginBottom(12);
            Cell buyerCell = new Cell()
                    .setBackgroundColor(grisClair)
                    .setBorder(new SolidBorder(grisBord, 0.5f))
                    .setBorderRadius(new com.itextpdf.layout.properties.BorderRadius(6))
                    .setPadding(10);
            buyerCell.add(new Paragraph("👤 Acheteur")
                    .setFontSize(8).setFontColor(texteGris).setBold().setMarginBottom(3));
            buyerCell.add(new Paragraph(vente.getUser().getUsername())
                    .setFontSize(13).setBold().setFontColor(bleufonce));
            if (vente.getUser().getEmail() != null) {
                buyerCell.add(new Paragraph(vente.getUser().getEmail())
                        .setFontSize(9).setFontColor(texteGris).setMarginTop(2));
            }
            buyerTable.addCell(buyerCell);
            document.add(buyerTable);
        }

        // Date vente
        if (vente.getDateVente() != null) {
            Paragraph dateVente = new Paragraph("Acheté le : "
                    + vente.getDateVente().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")))
                    .setFontSize(8)
                    .setFontColor(texteGris)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(10);
            document.add(dateVente);
        }

        // ─── QR CODE ──────────────────────────────────
        String qrContent = "TICKETLINE|" + vente.getTicketCode()
                + "|" + nomEvenement
                + "|" + (vente.getUser() != null ? vente.getUser().getUsername() : "");

        byte[] qrBytes = generateQrCode(qrContent, 200);
        Image qrImage  = new Image(ImageDataFactory.create(qrBytes))
                .setWidth(120).setHeight(120)
                .setHorizontalAlignment(HorizontalAlignment.CENTER)
                .setMarginBottom(6);
        document.add(qrImage);

        // ─── CODE UNIQUE ──────────────────────────────
        Paragraph codeLabel = new Paragraph("CODE UNIQUE")
                .setFontSize(8).setBold()
                .setFontColor(texteGris)
                .setTextAlignment(TextAlignment.CENTER)
                .setCharacterSpacing(2f)
                .setMarginBottom(4);
        document.add(codeLabel);

        // Fond bleu pour le code
        Table codeTable = new Table(UnitValue.createPercentArray(new float[]{1}))
                .setWidth(UnitValue.createPercentValue(70))
                .setHorizontalAlignment(HorizontalAlignment.CENTER)
                .setMarginBottom(10);
        Cell codeCell = new Cell()
                .setBackgroundColor(bleufonce)
                .setBorderRadius(new com.itextpdf.layout.properties.BorderRadius(8))
                .setPadding(10)
                .setBorder(Border.NO_BORDER);
        codeCell.add(new Paragraph(vente.getTicketCode())
                .setFontSize(11).setBold()
                .setFontColor(ColorConstants.WHITE)
                .setTextAlignment(TextAlignment.CENTER)
                .setCharacterSpacing(1.5f));
        codeTable.addCell(codeCell);
        document.add(codeTable);

        // ─── FOOTER ───────────────────────────────────
        document.add(new LineSeparator(new SolidLine(0.5f))
                .setStrokeColor(grisBord).setMarginBottom(8));

        Paragraph footer = new Paragraph(
                "⚠️ Ce billet est unique et non transférable. " +
                "Présentez ce QR code à l'entrée de l'évènement.")
                .setFontSize(7.5f)
                .setFontColor(texteGris)
                .setTextAlignment(TextAlignment.CENTER)
                .setItalic();
        document.add(footer);

        Paragraph copyright = new Paragraph("© TicketLine — Système de gestion de tickets")
                .setFontSize(7)
                .setFontColor(new DeviceRgb(148, 163, 184))
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginTop(4);
        document.add(copyright);

        document.close();
        return baos.toByteArray();
    }

    // ─── HELPER: kreye yon sèl info cell ──────────────
    private Cell infoCell(String label, String value,
                           DeviceRgb bg, DeviceRgb border) {
        DeviceRgb texteGris  = new DeviceRgb(100, 116, 139);
        DeviceRgb bleufonce  = new DeviceRgb(44, 82, 130);

        Cell cell = new Cell()
                .setBackgroundColor(bg)
                .setBorder(new SolidBorder(border, 0.5f))
                .setBorderRadius(new com.itextpdf.layout.properties.BorderRadius(6))
                .setPadding(10)
                .setMargin(3);
        cell.add(new Paragraph(label)
                .setFontSize(8).setFontColor(texteGris).setBold().setMarginBottom(3));
        cell.add(new Paragraph(value)
                .setFontSize(12).setBold().setFontColor(bleufonce));
        return cell;
    }
}
