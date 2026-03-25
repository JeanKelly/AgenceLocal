package com.example.agencelocal.controller;

import com.example.agencelocal.model.VenteTicket;
import com.example.agencelocal.service.TicketPdfService;
import com.example.agencelocal.service.VenteTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tickets")
public class TicketController {

    @Autowired private VenteTicketService venteTicketService;
    @Autowired private TicketPdfService   ticketPdfService;

    // ═══════════════════════════════════════
    // TÉLÉCHARGE PDF — /tickets/{id}/pdf
    // ═══════════════════════════════════════
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id,
                                               Authentication authentication) {
        // Jwenn vant la
        VenteTicket vente = venteTicketService.getVenteById(id)
                .orElse(null);

        if (vente == null) {
            return ResponseEntity.notFound().build();
        }

        // Verifye se pwopriyetè a k ap télécharge
        if (authentication != null
                && vente.getUser() != null
                && !vente.getUser().getUsername().equals(authentication.getName())) {
            // Admin ka télécharge ticket nenpòt moun
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (!isAdmin) {
                return ResponseEntity.status(403).build();
            }
        }

        try {
            byte[] pdfBytes = ticketPdfService.generateTicketPdf(vente);

            String filename = "ticket-" + vente.getTicketCode() + ".pdf";

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + filename + "\"")
                    .body(pdfBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ═══════════════════════════════════════
    // QR CODE IMAGE — /tickets/{id}/qr
    // ═══════════════════════════════════════
    @GetMapping("/{id}/qr")
    public ResponseEntity<byte[]> getQrCode(@PathVariable Long id) {
        VenteTicket vente = venteTicketService.getVenteById(id)
                .orElse(null);

        if (vente == null) return ResponseEntity.notFound().build();

        try {
            String qrContent = "TICKETLINE|" + vente.getTicketCode()
                    + "|" + (vente.getEvenement() != null ? vente.getEvenement().getTitre() : "")
                    + "|" + (vente.getUser() != null ? vente.getUser().getUsername() : "");

            byte[] qrBytes = ticketPdfService.generateQrCode(qrContent, 300);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(qrBytes);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}