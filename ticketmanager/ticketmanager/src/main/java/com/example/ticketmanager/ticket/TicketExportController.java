package com.example.ticketmanager.ticket;

import com.example.ticketmanager.ticket.TicketRepository;
import com.example.ticketmanager.user.UserRepository;
import com.example.ticketmanager.ticket.TicketService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.io.PrintWriter;
import java.security.Principal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
public class TicketExportController {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketService ticketService;

    public TicketExportController(TicketRepository ticketRepository, UserRepository userRepository, TicketService ticketService) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.ticketService = ticketService;
    }

    @GetMapping("/tickets/export")
    public void exportCsv(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String assigned,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "DESC") Sort.Direction dir,
            HttpServletResponse response,
            Principal principal) throws IOException {
        
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=tickets.csv");

        var currentUser = userRepository.findByEmail(principal.getName()).orElseThrow();

        List<Ticket> tickets = ticketService.searchTicketsWithFilters(
            q,
            status,
            priority,
            assigned,
            currentUser
        );

        if ("title".equals(sort)) {
            tickets.sort((t1, t2) -> dir == Sort.Direction.ASC ? 
                t1.getTitle().compareTo(t2.getTitle()) : 
                t2.getTitle().compareTo(t1.getTitle()));
        } else if ("status".equals(sort)) {
            tickets.sort((t1, t2) -> dir == Sort.Direction.ASC ? 
                t1.getStatus().compareTo(t2.getStatus()) : 
                t2.getStatus().compareTo(t1.getStatus()));
        } else if ("priority".equals(sort)) {
            tickets.sort((t1, t2) -> dir == Sort.Direction.ASC ? 
                t1.getPriority().compareTo(t2.getPriority()) : 
                t2.getPriority().compareTo(t1.getPriority()));
        } else {
            tickets.sort((t1, t2) -> dir == Sort.Direction.ASC ? 
                t1.getCreatedAt().compareTo(t2.getCreatedAt()) : 
                t2.getCreatedAt().compareTo(t1.getCreatedAt()));
        }

        PrintWriter writer = response.getWriter();
        writer.println("ID,Title,Status,Priority,Assigned To,SLA Due Date,Created At,Updated At");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Ticket t : tickets) {
            writer.printf("%d,\"%s\",%s,%s,%s,%s,%s,%s\n",
                t.getId(),
                t.getTitle().replace("\"", "\"\""),
                t.getStatus(),
                t.getPriority(),
                t.getAssignedTo() != null ? t.getAssignedTo().getName() : "",
                t.getSlaDueAt() != null ? t.getSlaDueAt().toString() : "",
                t.getCreatedAt().atZone(ZoneId.systemDefault()).format(fmt),
                t.getUpdatedAt() != null ? t.getUpdatedAt().atZone(ZoneId.systemDefault()).format(fmt) : ""
            );
        }

        writer.flush();
    }
}
