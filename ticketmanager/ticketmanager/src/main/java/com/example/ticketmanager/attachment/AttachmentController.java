package com.example.ticketmanager.attachment;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tickets/{id}/attachments")
public class AttachmentController {
    private final AttachmentService service;
    public AttachmentController(AttachmentService service) { this.service = service; }

    @PostMapping
    public String upload(@PathVariable Long id, @RequestParam("file") MultipartFile file, RedirectAttributes ra) throws Exception {
        try {
            service.save(id, file);
            ra.addFlashAttribute("toastSuccess", "✅ Fișier încărcat cu succes: " + file.getOriginalFilename());
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("toastError", "❌ " + e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("toastError", "❌ Eroare la încărcarea fișierului: " + e.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @GetMapping("{attId}")
    public ResponseEntity<Resource> download(@PathVariable Long id, @PathVariable Long attId) {
        try {
            var attachment = service.getAttachmentByIdAndTicketId(attId, id);
            var res = service.load(attId);
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachment.getFilename() + "\"")
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                .body(res);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("{attId}/delete")
    public String delete(@PathVariable Long id, @PathVariable Long attId, RedirectAttributes ra) throws Exception {
        try {
            service.delete(id, attId);
            ra.addFlashAttribute("toastSuccess", "✅ Fișier șters cu succes.");
        } catch (Exception e) {
            ra.addFlashAttribute("toastError", "❌ Eroare la ștergerea fișierului.");
        }
        return "redirect:/tickets/" + id;
    }
}
