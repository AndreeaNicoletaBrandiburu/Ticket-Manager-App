package com.example.ticketmanager.attachment;

import com.example.ticketmanager.attachment.AttachmentRepository;
import com.example.ticketmanager.ticket.Ticket;
import com.example.ticketmanager.ticket.TicketRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
public class AttachmentService {
    private final AttachmentRepository repo;
    private final TicketRepository tickets;
    private final Path baseDir;
    
    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
        "application/pdf", 
        "image/png", 
        "image/jpeg", 
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public AttachmentService(AttachmentRepository repo, TicketRepository tickets,
                             @Value("${app.uploads.dir:uploads}") String baseDir) throws IOException {
        this.repo = repo; this.tickets = tickets;
        this.baseDir = Paths.get(baseDir).toAbsolutePath().normalize();
        Files.createDirectories(this.baseDir);
    }

    public List<Attachment> list(Long ticketId){ return repo.findByTicketIdOrderByUploadedAtDesc(ticketId); }
    
    public void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("No file selected.");
        }

        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new IllegalArgumentException("File type not allowed. Accepted types: PDF, PNG, JPEG, DOCX");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File is too large. Maximum size: 5 MB");
        }
    }

    @Transactional
    public Attachment save(Long ticketId, MultipartFile file) throws IOException {
        validateFile(file);
        Ticket t = tickets.findById(ticketId).orElseThrow();
        String original = StringUtils.cleanPath(file.getOriginalFilename());
        String safeName = UUID.randomUUID() + "__" + original;
        Path dir = baseDir.resolve(String.valueOf(ticketId));
        Files.createDirectories(dir);
        Path dest = dir.resolve(safeName);
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

        Attachment att = new Attachment();
        att.setTicket(t);
        att.setFilename(original);
        att.setContentType(file.getContentType());
        att.setSize(file.getSize());
        att.setStoragePath(dest.toString());
        return repo.save(att);
    }

    public Resource load(Long attId){
        Attachment att = repo.findById(attId).orElseThrow();
        return new FileSystemResource(att.getStoragePath());
    }
    
    public Attachment getAttachment(Long attId){
        return repo.findById(attId).orElseThrow();
    }
    
    public Attachment getAttachmentByIdAndTicketId(Long attId, Long ticketId){
        return repo.findByIdAndTicketId(attId, ticketId).orElseThrow();
    }

    @Transactional
    public void delete(Long ticketId, Long attId) throws IOException {
        Attachment att = repo.findById(attId).orElseThrow();
        if(!att.getTicket().getId().equals(ticketId)) throw new IllegalArgumentException("Ticket mismatch");
        Files.deleteIfExists(Path.of(att.getStoragePath()));
        repo.delete(att);
    }
}
