package com.timeplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@jakarta.persistence.Entity
@Table(name="users")
public class User extends Entity<Long>
{
    @Column(name="username", nullable = false, unique = true)
    private String username;
    @Column(name="email", nullable = false, unique = true)
    private String email;
    @JsonIgnore
    @Column(name="password", nullable = false)
    private String password;
    @Column(name="role", nullable=false)
    @ColumnDefault("'USER'")
    private String role;
    @Column(name="is_verified", nullable=false)
    @ColumnDefault("false")
    private boolean isVerified;
    @JsonIgnore
    @Column(name="otp_code")
    private String otpCode;
    @JsonIgnore
    @Column(name="otp_expiry")
    private LocalDateTime otpExpiry;
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Day> days=new ArrayList<>();
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Recipe> recipes=new ArrayList<>();
    public User(){}
    public User(String username,String email,String password)
    {
        this.username=username;
        this.email=email;
        this.password=password;
    }
    public User(Long id, String username,String email,String password)
    {
        super(id);
        this.username=username;
        this.email=email;
        this.password=password;
    }
    public String getUsername()
    {
        return this.username;
    }
    public String getEmail()
    {
        return this.email;
    }
    public String getPassword()
    {
        return this.password;
    }
    public String getRole() { return this.role; }
    public boolean getIsVerified() { return this.isVerified; }
    public String getOtpCode() { return this.otpCode; }
    public LocalDateTime getOtpExpiry() { return this.otpExpiry; }
    public void setUsername(String username)
    {
        this.username=username;
    }
    public void setEmail(String email)
    {
        this.email=email;
    }
    public void setPassword(String password)
    {
        this.password=password;
    }
    public void setRole(String role) { this.role=role; }
    public void setIsVerified(boolean isVerified) { this.isVerified=isVerified; }
    public void setOtpCode(String otpCode) { this.otpCode=otpCode; }
    public void setOtpExpiry(LocalDateTime otpExpiry) { this.otpExpiry=otpExpiry; }
}
