package com.timeplanner.model;

import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@jakarta.persistence.Entity
@Table(name="refresh_tokens")
public class RefreshToken extends Entity<Long>
{
    @Column(name="token", unique = true, nullable = false)
    private String token;
    @Column(name="expiry_date", nullable = false)
    private LocalDateTime expiryDate;
    @ManyToOne
    @JoinColumn(name="user_id", nullable = false)
    private User user;
    public RefreshToken() {}
    public RefreshToken(String token, LocalDateTime expiryDate, User user)
    {
        this.token=token;
        this.expiryDate=expiryDate;
        this.user=user;
    }
    public RefreshToken(Long id, String token, LocalDateTime expiryDate, User user)
    {
        super(id);
        this.token=token;
        this.expiryDate=expiryDate;
        this.user=user;
    }
    public String getToken() { return this.token; }
    public LocalDateTime getExpiryDate() { return this.expiryDate; }
    public User getUser() { return this.user; }
    public void setToken(String token) { this.token=token; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate=expiryDate; }
    public void setUser(User user) { this.user=user; }
}
