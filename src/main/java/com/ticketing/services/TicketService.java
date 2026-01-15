package com.ticketing.services;

import com.ticketing.dto.TicketDTO;
import com.ticketing.dto.CommentDTO;
import com.ticketing.models.*;
import com.ticketing.repositories.*;
import com.ticketing.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public TicketService(
            TicketRepository ticketRepository,
            CommentRepository commentRepository,
            UserRepository userRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    // ================= CREATE =================
    public TicketDTO createTicket(Ticket ticket, Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));

        ticket.setOwner(owner);
        ticket.setStatus(Ticket.Status.OPEN);

        return toDTO(ticketRepository.save(ticket));
    }

    // ================= GET ONE =================
    public Ticket getTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
    }

    public TicketDTO getTicketDTOWithAccessCheck(Long id, User user) {
        Ticket t = getTicket(id);

        boolean allowed =
                t.getOwner().getId().equals(user.getId()) ||
                (t.getAssignee() != null && t.getAssignee().getId().equals(user.getId())) ||
                user.getRoles().contains(Role.ROLE_ADMIN) ||
                user.getRoles().contains(Role.ROLE_SUPPORT);

        if (!allowed) throw new RuntimeException("Access denied");

        return toDTO(t);
    }

    // ================= USER TICKETS =================
    public List<TicketDTO> getTicketsForUser(User user) {
        return ticketRepository.findByOwner(user)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ================= ADMIN ALL =================
    public List<TicketDTO> getAllTickets() {
        return ticketRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ================= SUPPORT ASSIGNED =================
    public List<TicketDTO> getTicketsAssignedToSupport(User support) {
        return ticketRepository.findByAssignee(support)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ================= COMMENT =================
    public TicketDTO addComment(Long ticketId, String text, User author) {
        Ticket ticket = getTicket(ticketId);

        Comment comment = new Comment(text, author, ticket);
        commentRepository.save(comment);

        ticket.getComments().add(comment);
        return toDTO(ticketRepository.save(ticket));
    }

    // ================= STATUS =================
    public TicketDTO changeStatus(Long ticketId, String statusStr, User user) {
        Ticket t = getTicket(ticketId);

        boolean allowed =
                user.getRoles().contains(Role.ROLE_ADMIN) ||
                user.getRoles().contains(Role.ROLE_SUPPORT);

        if (!allowed) throw new RuntimeException("Access denied");

        t.setStatus(Ticket.Status.valueOf(statusStr.toUpperCase()));
        return toDTO(ticketRepository.save(t));
    }

    // ================= ASSIGN =================
    public TicketDTO assignTicket(Long ticketId, Long assigneeId) {
        Ticket t = getTicket(ticketId);

        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));

        t.setAssignee(assignee);
        return toDTO(ticketRepository.save(t));
    }

    // ================= DTO MAPPER =================
    private TicketDTO toDTO(Ticket t) {
        TicketDTO dto = new TicketDTO();

        dto.setId(t.getId());
        dto.setSubject(t.getSubject());
        dto.setDescription(t.getDescription());
        dto.setPriority(t.getPriority().name());
        dto.setStatus(t.getStatus().name());

        dto.setOwnerId(t.getOwner().getId());
        dto.setOwnerUsername(t.getOwner().getUsername());

        if (t.getAssignee() != null) {
            dto.setAssigneeId(t.getAssignee().getId());
            dto.setAssigneeUsername(t.getAssignee().getUsername());
        }

        // ✅ Instant → LocalDateTime (Java 8 safe)
        if (t.getCreatedAt() != null) {
            dto.setCreatedAt(
                    LocalDateTime.ofInstant(
                            t.getCreatedAt(),
                            ZoneId.systemDefault()
                    )
            );
        }

        // ✅ MAP COMMENTS (Java 8)
        dto.setComments(
                t.getComments()
                        .stream()
                        .map(c -> {
                            CommentDTO cd = new CommentDTO();
                            cd.setId(c.getId());
                            cd.setText(c.getText());
                            cd.setAuthorUsername(c.getAuthor().getUsername());
                            cd.setCreatedAt(c.getCreatedAt());
                            return cd;
                        })
                        .collect(Collectors.toList())
        );

        return dto;
    }
}
