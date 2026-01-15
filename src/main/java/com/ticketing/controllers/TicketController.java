package com.ticketing.controllers;

import com.ticketing.dto.TicketDTO;
import com.ticketing.models.Ticket;
import com.ticketing.models.User;
import com.ticketing.models.Role;
import com.ticketing.repositories.UserRepository;
import com.ticketing.services.TicketService;
import com.ticketing.exceptions.ResourceNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final UserRepository userRepository;

    public TicketController(TicketService ticketService, UserRepository userRepository) {
        this.ticketService = ticketService;
        this.userRepository = userRepository;
    }

    // ================= CREATE TICKET (USER) =================
    @PostMapping
    public TicketDTO createTicket(@RequestBody Ticket ticket, Principal principal) {
        User owner = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return ticketService.createTicket(ticket, owner.getId());
    }

    // ================= USER'S OWN TICKETS =================
    @GetMapping("/mine")
    public List<TicketDTO> myTickets(Principal principal) {
        User owner = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return ticketService.getTicketsForUser(owner);
    }

    // ================= SINGLE TICKET =================
    @GetMapping("/{id}")
    public TicketDTO getTicket(@PathVariable Long id, Principal principal) {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return ticketService.getTicketDTOWithAccessCheck(id, user);
    }

    // ================= ADD COMMENT =================
    @PostMapping("/{id}/comment")
    public TicketDTO addComment(
            @PathVariable Long id,
            @RequestBody String text,
            Principal principal
    ) {
        User author = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return ticketService.addComment(id, text, author);
    }

    // ================= CHANGE STATUS =================
    @PutMapping("/{id}/status")
    public TicketDTO changeStatus(
            @PathVariable Long id,
            @RequestParam String statusStr,
            Principal principal
    ) {
        User user = userRepository.findByUsername(principal.getName()).orElseThrow();
        return ticketService.changeStatus(id, statusStr, user);
    }


    // ================= ASSIGN TICKET (ADMIN / SUPPORT) =================
    @PutMapping("/{id}/assign")
    public TicketDTO assign(
            @PathVariable Long id,
            @RequestParam Long assigneeId,
            Principal principal
    ) {
        User admin = userRepository.findByUsername(principal.getName()).orElseThrow();

        if (!admin.getRoles().contains(Role.ROLE_ADMIN)) {
            throw new RuntimeException("Only admin can assign tickets");
        }

        return ticketService.assignTicket(id, assigneeId);
    }


    // ================= ALL TICKETS (ADMIN) =================
    @GetMapping("/all")
    public List<TicketDTO> allTickets(Principal principal) {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getRoles().contains(Role.ROLE_ADMIN)) {
            throw new RuntimeException("Only ADMIN can view all tickets");
        }

        return ticketService.getAllTickets();
    }

    // ================= SUPPORT ASSIGNED TICKETS =================
    @GetMapping("/assigned")
    public List<TicketDTO> assignedTickets(Principal principal) {
        User support = userRepository.findByUsername(principal.getName())
                .orElseThrow();

        if (!support.getRoles().contains(Role.ROLE_SUPPORT)) {
            throw new RuntimeException("Only support can view assigned tickets");
        }

        return ticketService.getTicketsAssignedToSupport(support);
    }

}
