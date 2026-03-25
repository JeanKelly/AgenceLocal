/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.agencelocal.controller;

/**
 *
 * @author KHAdmin
 */
import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.service.EvenementService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/events")
public class EvenementController {

    @Autowired
    private EvenementService evenementService;

    // 🔹 Liste evènman selon role
    @GetMapping
    public String listEvents(Authentication auth, Model model) {
        model.addAttribute("events",
                evenementService.getEventsForCurrentUser(auth));
        return "events/list";
    }

    // 🔹 Edit form
    @GetMapping("/edit/{id}")
    public String editEvent(@PathVariable Long id, Model model) {

        EvenementLocal event = evenementService
                .getEventById(id)
                .orElseThrow();

        model.addAttribute("event", event);
        return "events/edit";
    }

    // 🔹 Update event
    @PostMapping("/update/{id}")
    public String updateEvent(@PathVariable Long id,
                              @ModelAttribute EvenementLocal event,
                              Authentication auth) {

        evenementService.updateEvent(id, event);
        return "redirect:/events";
    }
}