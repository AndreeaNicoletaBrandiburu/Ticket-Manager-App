package com.example.ticketmanager.ticket;

import com.example.ticketmanager.ticket.dto.TicketResp;
import com.example.ticketmanager.ticket.dto.TicketForm;
import com.example.ticketmanager.user.UserRepository;
import com.example.ticketmanager.comment.CommentRepository;
import com.example.ticketmanager.ticket.TicketCommentRepository;
import com.example.ticketmanager.attachment.AttachmentService;
import com.example.ticketmanager.attachment.AttachmentRepository;
import com.example.ticketmanager.savedview.SavedViewRepository;
import com.example.ticketmanager.savedview.SavedView;
import com.example.ticketmanager.audit.AuditService;
import com.example.ticketmanager.audit.TicketAuditLogRepository;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.security.Principal;
import java.time.Instant;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;
import com.example.ticketmanager.user.Role;

@Controller
@RequestMapping("/tickets")
public class TicketPageController {
  private final TicketRepository tickets;
  private final UserRepository users;
  private final TicketService ticketService;
  private final CommentRepository commentRepository;
  private final TicketCommentRepository ticketCommentRepository;
  private final TicketCommentService ticketCommentService;
  private final AttachmentService attachmentService;
  private final AttachmentRepository attachmentRepository;
  private final SavedViewRepository savedViewRepository;
  private final AuditService auditService;
  private final TicketAuditLogRepository auditLogRepository;
  
    public TicketPageController(TicketRepository tickets, UserRepository users, TicketService ticketService, CommentRepository commentRepository, TicketCommentRepository ticketCommentRepository, TicketCommentService ticketCommentService, AttachmentService attachmentService, AttachmentRepository attachmentRepository, SavedViewRepository savedViewRepository, AuditService auditService, TicketAuditLogRepository auditLogRepository) {
    this.tickets = tickets;
    this.users = users;
    this.ticketService = ticketService;
    this.commentRepository = commentRepository;
    this.ticketCommentRepository = ticketCommentRepository;
    this.ticketCommentService = ticketCommentService;
    this.attachmentService = attachmentService;
    this.attachmentRepository = attachmentRepository;
    this.savedViewRepository = savedViewRepository;
    this.auditService = auditService;
    this.auditLogRepository = auditLogRepository;
  }

  @GetMapping
  public String list(Model model,
                     @RequestParam(defaultValue = "0") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(defaultValue = "createdAt") String sort,
                     @RequestParam(defaultValue = "DESC") Sort.Direction dir,
                     @RequestParam(required = false) String q,
                     @RequestParam(required = false) String status,
                     @RequestParam(required = false) String priority,
                     @RequestParam(required = false) String assigned,
                     @RequestParam(required = false) Long savedViewId,
                     @RequestParam(value = "flash", required = false) String flash,
                     Principal principal) {

    Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sort));
    var currentUser = users.findByEmail(principal.getName()).orElseThrow();

    if (savedViewId != null) {
        var savedView = savedViewRepository.findById(savedViewId).orElse(null);
        if (savedView != null && savedView.getUser().getId().equals(currentUser.getId())) {
            return "redirect:/tickets?" + savedView.getQuery();
        }
    }

    Page<Ticket> pageData = ticketService.searchWithFilters(
        q,
        status != null && !status.equals("ALL") ? TicketStatus.valueOf(status) : null,
        priority,
        assigned != null ? assigned : "ALL",
        currentUser,
        pageable
    );

    Page<TicketResp> pageResp = pageData.map(t -> ticketService.enrichSlaFields(t));

    Map<Long, TicketUiActions> actionsMap = pageData.getContent().stream()
        .collect(Collectors.toMap(
            Ticket::getId,
            t -> TicketUiActions.from(t.getStatus(), currentUser.getRole())
        ));

    var savedViews = savedViewRepository.findByUser(currentUser);
    
    model.addAttribute("page", pageResp);
    model.addAttribute("actionsMap", actionsMap);
    model.addAttribute("currentUserRole", currentUser.getRole());
    model.addAttribute("role", currentUser.getRole().name());
    model.addAttribute("username", currentUser.getEmail());
    model.addAttribute("savedViews", savedViews);
    model.addAttribute("q", q != null ? q : "");
    model.addAttribute("statusSelected", status != null ? status : "ALL");
    model.addAttribute("prioritySelected", priority != null ? priority : "ALL");
    model.addAttribute("assignedSelected", assigned != null ? assigned : "ALL");
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir.name());
    model.addAttribute("size", size);
    model.addAttribute("flash", flash);
    
    model.addAttribute("allStatuses", TicketStatus.values());
    model.addAttribute("allPriorities", List.of("LOW", "MEDIUM", "HIGH", "URGENT"));
    
    return "tickets/list";
  }

  @GetMapping("/new")
  public String createForm(Model model, Principal principal) {
    var currentUser = users.findByEmail(principal.getName()).orElseThrow();
    model.addAttribute("pageTitle", "New Ticket");
    model.addAttribute("form", new TicketForm());
    model.addAttribute("allUsers", users.findAll());
    model.addAttribute("role", currentUser.getRole().name());
    model.addAttribute("username", currentUser.getEmail());
    return "tickets/form";
  }

  @PostMapping
  public String create(@Valid @ModelAttribute("form") TicketForm form,
                       BindingResult br, RedirectAttributes ra, Model model, Principal principal) {
    if (br.hasErrors()) {
      model.addAttribute("pageTitle", "New Ticket");
      var currentUser = users.findByEmail(principal.getName()).orElseThrow();
      model.addAttribute("role", currentUser.getRole().name());
      model.addAttribute("username", currentUser.getEmail());
      model.addAttribute("allUsers", users.findAll());
      return "tickets/form";
    }
    var creator = users.findByEmail(principal.getName()).orElseThrow();
    var t = new Ticket();
    t.setTitle(form.getTitle());
    t.setDescription(form.getDescription());
    t.setPriority(form.getPriority());
    t.setStatus(TicketStatus.OPEN);
    t.setCreatedBy(creator);
    
    if (form.getSlaMinutes() != null) {
        t.setSlaDueAt(ticketService.calcSlaDueAtFromMinutes(form.getSlaMinutes()));
    } else {
        Instant now = Instant.now();
        t.setCreatedAt(now);
        t.setUpdatedAt(now);
        t.setSlaDueAt(ticketService.calculateDueAt(form.getPriority(), now));
    }
    
    tickets.save(t);
    
    auditService.logTicketCreation(t.getId(), creator.getEmail(), t.getTitle());
    
    ra.addFlashAttribute("toastSuccess", "Ticket created.");
    return "redirect:/tickets";
  }

  @GetMapping("/{id}")
  public String show(@PathVariable Long id, Model model, Principal principal) {
    var t = tickets.findById(id).orElseThrow();
    var user = users.findByEmail(principal.getName()).orElseThrow();
    
    if (user.getRole() == Role.END_USER && !t.getCreatedBy().getId().equals(user.getId())) {
      return "redirect:/tickets?flash=forbidden";
    }
    
    var comments = commentRepository.findByTicketIdOrderByCreatedAtDesc(id);
    var ticketComments = ticketCommentService.getCommentsForTicket(id);
    var ticketResp = ticketService.enrichSlaFields(t);
    var attachments = attachmentService.list(id);
    var auditLogs = auditLogRepository.findByTicketIdOrderByPerformedAtDesc(id);
    
    model.addAttribute("ticket", ticketResp);
    model.addAttribute("comments", comments);
    model.addAttribute("ticketComments", ticketComments);
    model.addAttribute("attachments", attachments);
    model.addAttribute("auditLogs", auditLogs);
    model.addAttribute("statusClass", TicketUi.statusBadge(t.getStatus().name()));
    model.addAttribute("priorityClass", TicketUi.priorityBadge(t.getPriority()));
    model.addAttribute("actions", TicketUiActions.from(t.getStatus(), user.getRole()));
    return "tickets/show";
  }

  @PostMapping("/{id}/assign")
  public String assignToMe(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
    try {
      var user = users.findByEmail(principal.getName()).orElseThrow();
      
      if (user.getRole() == Role.END_USER) {
        ra.addFlashAttribute("toastError", "Only agents can self-assign tickets.");
        return "redirect:/tickets/" + id;
      }
      
      ticketService.assignToMe(id, principal.getName());
      
      auditService.logAssignment(id, user.getEmail(), user.getName());
      
      ra.addFlashAttribute("toastSuccess", "Ticket assigned to you!");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Failed to assign ticket.");
    }
    return "redirect:/tickets/" + id;
  }

  @GetMapping("/{id}/edit")
  public String editForm(@PathVariable Long id, Model model, Principal principal) {
    var t = tickets.findById(id).orElseThrow();
    var currentUser = users.findByEmail(principal.getName()).orElseThrow();
    var form = new TicketForm(t.getTitle(), t.getDescription(), t.getPriority(), null, 
                             t.getAssignedTo() != null ? t.getAssignedTo().getId() : null);
    model.addAttribute("id", id);
    model.addAttribute("pageTitle", "Edit Ticket");
    model.addAttribute("form", form);
    model.addAttribute("allUsers", users.findAll());
    model.addAttribute("role", currentUser.getRole().name());
    model.addAttribute("username", currentUser.getEmail());
    return "tickets/edit";
  }

  @PostMapping("/{id}")
  public String update(@PathVariable Long id,
                       @Valid @ModelAttribute("form") TicketForm form,
                       BindingResult br, RedirectAttributes ra, Model model, Principal principal) {
    if (br.hasErrors()) {
      model.addAttribute("id", id);
      model.addAttribute("pageTitle", "Edit Ticket");
      return "tickets/form";
    }
    var t = tickets.findById(id).orElseThrow();
    String oldPriority = t.getPriority();
    
    t.setTitle(form.getTitle());
    t.setDescription(form.getDescription());
    t.setPriority(form.getPriority());
    
    if (form.getAssignedToId() != null) {
        var user = users.findById(form.getAssignedToId()).orElseThrow();
        t.setAssignedTo(user);
    } else {
        t.setAssignedTo(null);
    }
    
    if (form.getSlaMinutes() != null) {
        t.setSlaDueAt(ticketService.calcSlaDueAtFromMinutes(form.getSlaMinutes()));
    } else if (!oldPriority.equals(form.getPriority())) {
        t.setSlaDueAt(ticketService.calculateDueAt(form.getPriority(), t.getCreatedAt()));
    }
    
    tickets.save(t);
    
    if (!oldPriority.equals(form.getPriority())) {
      String actor = principal != null ? principal.getName() : "System";
      auditService.logPriorityChange(t.getId(), actor, oldPriority, form.getPriority());
    }
    
    ra.addFlashAttribute("toastSuccess", "Ticket updated.");
    return "redirect:/tickets";
  }

  @PostMapping("/{id}/delete")
  public String delete(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
    try {
      var ticket = tickets.findById(id).orElseThrow();
      String ticketTitle = ticket.getTitle();
      String userEmail = principal.getName();
      
      tickets.deleteById(id);
      
      auditService.logTicketDeletion(id, userEmail, ticketTitle);
      
      ra.addFlashAttribute("toastSuccess", "Ticket deleted.");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Cannot delete ticket.");
    }
    return "redirect:/tickets";
  }


  @PostMapping("/{id}/start")
  public String start(@PathVariable Long id, Principal p, RedirectAttributes ra) {
    try {
      var user = users.findByEmail(p.getName()).orElseThrow();
      
      if (user.getRole() != Role.ADMIN && user.getRole() != Role.AGENT) {
        ra.addFlashAttribute("toastError", "You don't have permission to start this ticket.");
        return "redirect:/tickets/" + id;
      }
      
      String actor = p != null ? p.getName() : "System";
      ticketService.applyAction(id, TicketAction.START, actor);
      ra.addFlashAttribute("toastSuccess", "Ticket started.");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Cannot start this ticket.");
    }
    return "redirect:/tickets/" + id;
  }

  @PostMapping("/{id}/resolve")
  public String resolve(@PathVariable Long id, Principal p, RedirectAttributes ra) {
    try {
      var user = users.findByEmail(p.getName()).orElseThrow();
      
      if (user.getRole() != Role.ADMIN && user.getRole() != Role.AGENT) {
        ra.addFlashAttribute("toastError", "You don't have permission to resolve this ticket.");
        return "redirect:/tickets/" + id;
      }
      
      String actor = p != null ? p.getName() : "System";
      ticketService.applyAction(id, TicketAction.RESOLVE, actor);
      ra.addFlashAttribute("toastSuccess", "Ticket resolved.");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Cannot resolve this ticket.");
    }
    return "redirect:/tickets/" + id;
  }

  @PostMapping("/{id}/close")
  public String close(@PathVariable Long id, Principal p, RedirectAttributes ra) {
    try {
      var user = users.findByEmail(p.getName()).orElseThrow();
      
      if (user.getRole() != Role.ADMIN && user.getRole() != Role.AGENT) {
        ra.addFlashAttribute("toastError", "You don't have permission to close this ticket.");
        return "redirect:/tickets/" + id;
      }
      
      String actor = p != null ? p.getName() : "System";
      ticketService.applyAction(id, TicketAction.CLOSE, actor);
      ra.addFlashAttribute("toastSuccess", "Ticket closed.");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Cannot close this ticket.");
    }
    return "redirect:/tickets/" + id;
  }

  @PostMapping("/{id}/reopen")
  public String reopen(@PathVariable Long id, Principal p, RedirectAttributes ra) {
    try {
      var ticket = tickets.findById(id).orElseThrow();
      var user = users.findByEmail(p.getName()).orElseThrow();

      boolean allowed = user.getRole() == Role.ADMIN
                     || user.getRole() == Role.AGENT
                     || ticket.getCreatedBy().getEmail().equals(p.getName())
                     || (ticket.getAssignedTo()!=null && ticket.getAssignedTo().getEmail().equals(p.getName()));
      if (!allowed) {
        ra.addFlashAttribute("toastError", "You don't have permission to reopen this ticket.");
        return "redirect:/tickets/" + id;
      }

      ticketService.applyAction(id, TicketAction.REOPEN, p.getName());
      ra.addFlashAttribute("toastSuccess", "Ticket reopened.");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Cannot reopen this ticket.");
    }
    return "redirect:/tickets/" + id;
  }

  @PostMapping("/{id}/comments")
  public String addComment(@PathVariable Long id, @RequestParam String text, Principal principal, RedirectAttributes ra) {
    try {
      var ticket = tickets.findById(id).orElseThrow();
      var user = users.findByEmail(principal.getName()).orElseThrow();
      
      if (user.getRole() == Role.END_USER && !ticket.getCreatedBy().getId().equals(user.getId())) {
        ra.addFlashAttribute("toastError", "You can't comment on someone else's ticket.");
        return "redirect:/tickets/" + id;
      }
      
      var comment = new com.example.ticketmanager.comment.Comment();
      comment.setTicket(ticket);
      comment.setAuthor(user);
      comment.setBody(text);
      comment.setCreatedAt(Instant.now());
      commentRepository.save(comment);
      
      auditService.logComment(id, user.getEmail());
      
      ra.addFlashAttribute("toastSuccess", "Comment added.");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Failed to add comment.");
    }
    return "redirect:/tickets/" + id;
  }

  @PostMapping("/{id}/comment")
  public String addTicketComment(@PathVariable Long id, @RequestParam String message, Principal principal, RedirectAttributes ra) {
    try {
      var ticket = tickets.findById(id).orElseThrow();
      var user = users.findByEmail(principal.getName()).orElseThrow();
      
      if (user.getRole() == Role.END_USER && !ticket.getCreatedBy().getId().equals(user.getId())) {
        ra.addFlashAttribute("toastError", "You can't comment on someone else's ticket.");
        return "redirect:/tickets/" + id;
      }
      
      ticketCommentService.addComment(ticket, user, message);
      
      auditService.logComment(id, user.getEmail());
      
      ra.addFlashAttribute("toastSuccess", "Comment added!");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Failed to add comment.");
    }
    return "redirect:/tickets/" + id;
  }

  @PostMapping("/views/save")
  public String saveView(
          @RequestParam String name,
          @RequestParam String query,
          Principal principal,
          RedirectAttributes ra
  ) {
    try {
      
      var user = users.findByEmail(principal.getName()).orElseThrow();
      
      var view = new SavedView();
      view.setName(name);
      view.setQuery(query);
      view.setFilters(query);
      view.setUser(user);
      
      
      savedViewRepository.save(view);
      
      ra.addFlashAttribute("toastSuccess", "View saved as '" + name + "'");
    } catch (Exception e) {
      ra.addFlashAttribute("toastError", "Failed to save view: " + e.getMessage());
    }
    return "redirect:/tickets?" + query;
  }

  @GetMapping("/{ticketId}/comments/edit/{commentId}")
  public String editCommentForm(@PathVariable Long ticketId, @PathVariable Long commentId, Model model, Principal principal) {
    var comment = ticketCommentRepository.findById(commentId).orElseThrow();
    var user = users.findByEmail(principal.getName()).orElseThrow();
    
    boolean canEdit = comment.getUser().getEmail().equals(principal.getName()) ||
                     user.getRole() == Role.ADMIN ||
                     (user.getRole() == Role.AGENT && comment.getTicket().getAssignedTo() != null &&
                      comment.getTicket().getAssignedTo().getId().equals(user.getId()));
    
    if (!canEdit) {
      return "redirect:/tickets/" + ticketId + "?error=Not allowed";
    }
    model.addAttribute("comment", comment);
    model.addAttribute("ticketId", ticketId);
    return "comments/edit";
  }

  @PostMapping("/{ticketId}/comments/edit/{commentId}")
  public String editCommentSubmit(@PathVariable Long ticketId, @PathVariable Long commentId,
                                  @RequestParam String message, Principal principal, RedirectAttributes ra) {
    var comment = ticketCommentRepository.findById(commentId).orElseThrow();
    var user = users.findByEmail(principal.getName()).orElseThrow();
    
    boolean canEdit = comment.getUser().getEmail().equals(principal.getName()) ||
                     user.getRole() == Role.ADMIN ||
                     (user.getRole() == Role.AGENT && comment.getTicket().getAssignedTo() != null &&
                      comment.getTicket().getAssignedTo().getId().equals(user.getId()));
    
    if (!canEdit) {
      ra.addFlashAttribute("toastError", "You can't edit this comment.");
      return "redirect:/tickets/" + ticketId;
    }
    comment.setContent(message);
    ticketCommentRepository.save(comment);
    
    auditService.log(comment.getTicket().getId(), "COMMENT_EDIT", principal.getName(), "Edited a comment");
    
    ra.addFlashAttribute("toastSuccess", "Comment updated.");
    return "redirect:/tickets/" + ticketId;
  }

  @PostMapping("/{ticketId}/comments/delete/{commentId}")
  public String deleteComment(@PathVariable Long ticketId, @PathVariable Long commentId, Principal principal, RedirectAttributes ra) {
    var comment = ticketCommentRepository.findById(commentId).orElseThrow();
    var user = users.findByEmail(principal.getName()).orElseThrow();
    
    boolean canDelete = comment.getUser().getEmail().equals(principal.getName()) ||
                       user.getRole() == Role.ADMIN ||
                       (user.getRole() == Role.AGENT && comment.getTicket().getAssignedTo() != null &&
                        comment.getTicket().getAssignedTo().getId().equals(user.getId()));
    
    if (!canDelete) {
      ra.addFlashAttribute("toastError", "You can't delete this comment.");
      return "redirect:/tickets/" + ticketId;
    }
    ticketCommentRepository.delete(comment);
    
    auditService.log(ticketId, "COMMENT_DELETE", principal.getName(), "Deleted a comment");
    
    ra.addFlashAttribute("toastSuccess", "Comment deleted.");
    return "redirect:/tickets/" + ticketId;
  }

  @GetMapping("/{ticketId}/attachments/{attachmentId}/download")
  public ResponseEntity<Resource> downloadAttachment(
          @PathVariable Long ticketId,
          @PathVariable Long attachmentId
  ) {
    try {
      var attachment = attachmentRepository.findByIdAndTicketId(attachmentId, ticketId)
          .orElseThrow(() -> new RuntimeException("Attachment not found"));
      
      var resource = attachmentService.load(attachmentId);
      
      return ResponseEntity.ok()
              .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachment.getFilename() + "\"")
              .contentType(MediaType.parseMediaType(attachment.getContentType()))
              .body(resource);
    } catch (Exception e) {
      return ResponseEntity.notFound().build();
    }
  }
}
