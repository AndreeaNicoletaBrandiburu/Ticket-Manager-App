package com.example.ticketmanager.savedview;

import com.example.ticketmanager.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "saved_views")
public class SavedView {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000, nullable = false)
    private String query; // ex: status=OPEN&priority=HIGH

    @Column(nullable = false)
    private String filters; // stochează aceleași date ca query pentru compatibilitate

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Constructors
    public SavedView() {}

    public SavedView(Long id, String name, String query, String filters, User user) {
        this.id = id;
        this.name = name;
        this.query = query;
        this.filters = filters;
        this.user = user;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getFilters() { return filters; }
    public void setFilters(String filters) { this.filters = filters; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
