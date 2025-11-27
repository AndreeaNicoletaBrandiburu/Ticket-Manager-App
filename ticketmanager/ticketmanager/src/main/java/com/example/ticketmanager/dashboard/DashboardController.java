package com.example.ticketmanager.dashboard;

import com.example.ticketmanager.ticket.TicketRepository;
import com.example.ticketmanager.ticket.TicketStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final TicketRepository ticketRepository;

    public DashboardController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/admin/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute("total", ticketRepository.count());
        model.addAttribute("open", ticketRepository.countByStatusIn(List.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS)));
        model.addAttribute("resolved", ticketRepository.countByStatusIn(List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED)));

        model.addAttribute("low", ticketRepository.countByPriority("LOW"));
        model.addAttribute("medium", ticketRepository.countByPriority("MEDIUM"));
        model.addAttribute("high", ticketRepository.countByPriority("HIGH"));
        model.addAttribute("urgent", ticketRepository.countByPriority("URGENT"));

        return "admin/dashboard";
    }
}
