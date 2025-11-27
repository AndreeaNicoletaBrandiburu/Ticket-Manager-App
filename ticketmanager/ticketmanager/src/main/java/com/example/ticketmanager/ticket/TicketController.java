package com.example.ticketmanager.ticket;

import com.example.ticketmanager.attachment.Attachment;
import com.example.ticketmanager.attachment.AttachmentRepository;
import com.example.ticketmanager.ticket.dto.CreateTicketReq;
import com.example.ticketmanager.ticket.dto.TicketResp;
import com.example.ticketmanager.user.User;
import com.example.ticketmanager.user.UserRepository;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
  private final TicketRepository tickets;
  private final UserRepository users;
  private final TicketService ticketService;

  private final AttachmentRepository attachmentRepository;

  public TicketController(TicketRepository tickets, UserRepository users, TicketService ticketService, AttachmentRepository attachmentRepository) {
    this.tickets = tickets; 
    this.users = users;
    this.ticketService = ticketService;
    this.attachmentRepository = attachmentRepository;
  }

  @GetMapping
  public List<TicketResp> all() {
    return tickets.findAll().stream()
        .map(t -> ticketService.enrichSlaFields(t))
        .toList();
  }

  @PostMapping
  public ResponseEntity<TicketResp> create(@RequestBody CreateTicketReq req) {
    User creator = users.findByEmail("admin@tm.local").orElseThrow();

    Ticket t = new Ticket();
    t.setTitle(req.title());
    t.setDescription(req.description());
    t.setPriority(req.priority());
    t.setStatus(TicketStatus.OPEN);
    t.setCreatedBy(creator);
    tickets.save(t);

    TicketResp resp = ticketService.enrichSlaFields(t);
    return ResponseEntity.created(URI.create("/api/tickets/" + t.getId())).body(resp);
  }

  @GetMapping("/{id}")
  public ResponseEntity<TicketResp> one(@PathVariable Long id) {
    return tickets.findById(id)
        .map(t -> ResponseEntity.ok(ticketService.enrichSlaFields(t)))
        .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/{ticketId}/attachments/{attachmentId}/download")
  public ResponseEntity<Resource> downloadAttachment(
          @PathVariable Long ticketId,
          @PathVariable Long attachmentId
  ) {
    Optional<Attachment> optionalAttachment = attachmentRepository.findById(attachmentId);

    if (optionalAttachment.isEmpty() || !optionalAttachment.get().getTicket().getId().equals(ticketId)) {
      return ResponseEntity.notFound().build();
    }

    Attachment attachment = optionalAttachment.get();

    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachment.getFilename() + "\"")
            .contentType(MediaType.parseMediaType(attachment.getContentType()))
            .body(new org.springframework.core.io.FileSystemResource(attachment.getStoragePath()));
  }
}
