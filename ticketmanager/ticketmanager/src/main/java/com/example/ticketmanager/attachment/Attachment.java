package com.example.ticketmanager.attachment;

import com.example.ticketmanager.ticket.Ticket;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="attachments")
public class Attachment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="ticket_id", nullable=false)
    private Ticket ticket;

    @Column(nullable=false, length=255) private String filename;
    @Column(name="content_type", length=100) private String contentType;
    @Column(name="size") private Long size;
    @Column(name="storage_path", nullable=false, length=500) private String storagePath;
    @Column(name="uploaded_at", nullable=false) private Instant uploadedAt = Instant.now();

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Ticket getTicket() { return ticket; }
    public void setTicket(Ticket ticket) { this.ticket = ticket; }
    
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    
    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }
    
    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
    
    public Instant getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(Instant uploadedAt) { this.uploadedAt = uploadedAt; }
}
