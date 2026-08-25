package com.timeplanner.model;

import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@jakarta.persistence.Entity
@Table(name="users")
public class User extends Entity<Long>
{
    @Column(name="username", nullable = false)
    private String username;
    @Column(name="email", nullable = false)
    private String email;
    @Column(name="password", nullable = false)
    private String password;
    @OneToMany(mappedBy = "user")
    private List<Day> days=new ArrayList<>();
    @OneToMany(mappedBy = "user")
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
}
