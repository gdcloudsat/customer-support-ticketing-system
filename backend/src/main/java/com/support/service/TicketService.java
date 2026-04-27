package com.support.service;

import com.support.dto.*;
import com.support.model.*;
import com.support.repository.CommentRepository;
import com.support.repository.TicketRepository;
import com.support.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public List<TicketResponse> getAllTickets() {
        User currentUser = getCurrentUser();
        List<Ticket> tickets;

        if (currentUser.getRole() == Role.ROLE_CUSTOMER) {
            tickets = ticketRepository.findByCustomer(currentUser);
        } else if (currentUser.getRole() == Role.ROLE_AGENT) {
            tickets = ticketRepository.findByAgent(currentUser);
            // Optionally, agents might see all unassigned tickets too
        } else {
            tickets = ticketRepository.findAll();
        }

        return tickets.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public TicketResponse getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        User currentUser = getCurrentUser();
        if (currentUser.getRole() == Role.ROLE_CUSTOMER && !ticket.getCustomer().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized access to ticket");
        }
        
        return mapToResponse(ticket);
    }

    @Transactional
    public TicketResponse createTicket(TicketRequest request) {
        User currentUser = getCurrentUser();
        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(Status.OPEN)
                .customer(currentUser)
                .build();
        
        return mapToResponse(ticketRepository.save(ticket));
    }

    @Transactional
    public TicketResponse updateTicket(Long id, TicketRequest request) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        User currentUser = getCurrentUser();
        
        if (currentUser.getRole() == Role.ROLE_CUSTOMER) {
            throw new RuntimeException("Customers cannot update ticket status or agent");
        }

        if (request.getStatus() != null) {
            ticket.setStatus(request.getStatus());
        }
        
        if (request.getAgentId() != null) {
            User agent = userRepository.findById(request.getAgentId())
                    .orElseThrow(() -> new RuntimeException("Agent not found"));
            ticket.setAgent(agent);
        }

        if (request.getPriority() != null) {
            ticket.setPriority(request.getPriority());
        }

        return mapToResponse(ticketRepository.save(ticket));
    }

    public List<CommentResponse> getComments(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        return commentRepository.findByTicketOrderByCreatedAtAsc(ticket)
                .stream().map(this::mapToCommentResponse).collect(Collectors.toList());
    }

    @Transactional
    public CommentResponse addComment(Long ticketId, CommentRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        User currentUser = getCurrentUser();

        Comment comment = Comment.builder()
                .content(request.getContent())
                .ticket(ticket)
                .user(currentUser)
                .build();

        return mapToCommentResponse(commentRepository.save(comment));
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private TicketResponse mapToResponse(Ticket ticket) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .customerName(ticket.getCustomer().getFullName())
                .agentName(ticket.getAgent() != null ? ticket.getAgent().getFullName() : "Unassigned")
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }

    private CommentResponse mapToCommentResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .userName(comment.getUser().getFullName())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
