package com.company.helpdesk.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import com.company.helpdesk.dto.PageResponse;
import com.company.helpdesk.enums.TicketPriority;

import com.company.helpdesk.dto.CommentRequest;
import com.company.helpdesk.dto.CommentResponse;
import com.company.helpdesk.dto.TicketRequest;
import com.company.helpdesk.dto.TicketResponse;
import com.company.helpdesk.dto.TicketUpdateRequest;
import com.company.helpdesk.entity.Ticket;
import com.company.helpdesk.entity.TicketComment;
import com.company.helpdesk.entity.User;
import com.company.helpdesk.enums.TicketStatus;
import com.company.helpdesk.enums.UserRole;
import com.company.helpdesk.exception.BusinessRuleException;
import com.company.helpdesk.exception.ResourceNotFoundException;
import com.company.helpdesk.repo.CommentRepository;
import com.company.helpdesk.repo.TicketRepository;

@Service
@Transactional(readOnly = true)   // default for every method: read-only DB session
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final UserService userService;

    public TicketService(TicketRepository ticketRepository,
                         CommentRepository commentRepository,
                         UserService userService) {
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.userService = userService;
    }

    // ---------- Tickets ----------

    @Transactional   // this method writes, so override readOnly
    public TicketResponse create(TicketRequest request) {
        User creator = userService.getUserOrThrow(request.createdBy());

        Ticket ticket = new Ticket();
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setPriority(request.priority());
        ticket.setCreatedBy(creator);
        // status is set to OPEN automatically by @PrePersist in Ticket

        return TicketResponse.from(ticketRepository.save(ticket));
    }

    // Every filter is optional: null means "don't filter by this"
    public PageResponse<TicketResponse> findAll(TicketStatus status, TicketPriority priority,
                                                Long assignedTo, Long createdBy, String search,
                                                Pageable pageable) {
        Specification<Ticket> filters = Specification.allOf(
                (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status),
                (root, query, cb) -> priority == null ? null : cb.equal(root.get("priority"), priority),
                (root, query, cb) -> assignedTo == null ? null : cb.equal(root.get("assignedTo").get("id"), assignedTo),
                (root, query, cb) -> createdBy == null ? null : cb.equal(root.get("createdBy").get("id"), createdBy),
                (root, query, cb) -> search == null ? null
                        : cb.like(cb.lower(root.get("title")), "%" + search.toLowerCase() + "%"));

        Page<TicketResponse> page = ticketRepository.findAll(filters, pageable).map(TicketResponse::from);
        return PageResponse.from(page);
    }

    public TicketResponse findById(Long id) {
        return TicketResponse.from(getTicketOrThrow(id));
    }

    // saveAndFlush so @PreUpdate runs now and updatedAt in the response is current
    @Transactional
    public TicketResponse update(Long id, TicketUpdateRequest request) {
        Ticket ticket = getTicketOrThrow(id);
        ensureNotClosed(ticket);

        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setPriority(request.priority());

        return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
    }

    @Transactional
    public TicketResponse assign(Long id, Long agentId) {
        Ticket ticket = getTicketOrThrow(id);
        ensureNotClosed(ticket);

        User agent = userService.getUserOrThrow(agentId);
        if (agent.getRole() != UserRole.SUPPORT_AGENT) {
            throw new BusinessRuleException("User " + agentId + " is not a SUPPORT_AGENT");
        }

        ticket.setAssignedTo(agent);
        return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
    }

    @Transactional
    public TicketResponse changeStatus(Long id, TicketStatus newStatus) {
        Ticket ticket = getTicketOrThrow(id);
        ensureNotClosed(ticket);

        if (newStatus.ordinal() != ticket.getStatus().ordinal() + 1) {     
        throw new BusinessRuleException(
            "Cannot change status from " + ticket.getStatus() + " to " + newStatus);
        }
    

        if (newStatus == TicketStatus.IN_PROGRESS && ticket.getAssignedTo() == null) {
            throw new BusinessRuleException("Ticket must be assigned before it can be IN_PROGRESS");
        }

        ticket.setStatus(newStatus);
        return TicketResponse.from(ticketRepository.saveAndFlush(ticket));
    }

    // ---------- Comments ----------

    @Transactional
    public CommentResponse addComment(Long ticketId, CommentRequest request) {
        Ticket ticket = getTicketOrThrow(ticketId);
        ensureNotClosed(ticket);
        User author = userService.getUserOrThrow(request.userId());

        TicketComment comment = new TicketComment();
        comment.setTicket(ticket);
        comment.setUser(author);
        comment.setComment(request.comment());

        return CommentResponse.from(commentRepository.save(comment));
    }

    public List<CommentResponse> getComments(Long ticketId) {
        getTicketOrThrow(ticketId);   // 404 if the ticket doesn't exist
        return commentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream().map(CommentResponse::from).toList();
    }

    // ---------- Helpers ----------

    private Ticket getTicketOrThrow(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket " + id + " not found"));
    }

    // Business rule: a CLOSED ticket can't be edited, reassigned, or have its status changed
    private void ensureNotClosed(Ticket ticket) {
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Ticket " + ticket.getId() + " is CLOSED and cannot be changed");
        }
    }
}

