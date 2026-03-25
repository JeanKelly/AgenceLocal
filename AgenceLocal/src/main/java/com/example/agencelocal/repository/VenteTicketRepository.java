package com.example.agencelocal.repository;

import com.example.agencelocal.model.VenteTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VenteTicketRepository extends JpaRepository<VenteTicket, Long> {
    List<VenteTicket> findByEvenement_Id(Long id);
    List<VenteTicket> findByUser_Id(Long id);

    // ✅ Pou validasyon QR code
    Optional<VenteTicket> findByTicketCode(String ticketCode);
}