package com.timeplanner.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@jakarta.persistence.Entity
@Table(name="days", uniqueConstraints = {
        @UniqueConstraint(name="UC_user_day", columnNames = {"user_id", "date"})
})
public class Day extends Entity<Long>
{
    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;
    @Column(name="date", nullable = false)
    private LocalDate date;
    @Column(name="mark")
    @Enumerated(EnumType.STRING)
    private DayMark mark;
    @Column(name="weight")
    private float weight;
    @Column(name="calories")
    private int calories;
    @Column(name="protein")
    private int protein;
    @Column(name="carbs")
    private int carbs;
    @Column(name="fats")
    private int fats;
    @Column(name="steps")
    private int steps;
    @OneToMany(mappedBy = "day")
    private List<Task> tasks=new ArrayList<>();
    @OneToMany(mappedBy = "day")
    private List<Meal> meals=new ArrayList<>();
    public Day(){}
    public Day(User user, LocalDate date)
    {
        this.user=user;
        this.date=date;
        this.mark=null;
        this.weight=-1;
        this.calories=-1;
        this.protein=-1;
        this.carbs=-1;
        this.fats=-1;
        this.steps=-1;
    }
    public Day(Long id, User user, LocalDate date)
    {
        super(id);
        this.user=user;
        this.date=date;
        this.mark=null;
        this.weight=-1;
        this.calories=-1;
        this.protein=-1;
        this.carbs=-1;
        this.fats=-1;
        this.steps=-1;
    }
    public Day(Long id, User user, LocalDate date, DayMark mark, float weight, int calories, int protein, int carbs, int fats, int steps)
    {
        super(id);
        this.user=user;
        this.date=date;
        this.mark=mark;
        this.weight=weight;
        this.calories=calories;
        this.protein=protein;
        this.carbs=carbs;
        this.fats=fats;
        this.steps=steps;
    }
    public Day(User user, LocalDate date, DayMark mark, float weight, int calories, int protein, int carbs, int fats, int steps)
    {
        this.user=user;
        this.date=date;
        this.mark=mark;
        this.weight=weight;
        this.calories=calories;
        this.protein=protein;
        this.carbs=carbs;
        this.fats=fats;
        this.steps=steps;
    }
    public User getUser()
    {
        return this.user;
    }
    public LocalDate getDate()
    {
        return this.date;
    }
    public DayMark getMark()
    {
        return this.mark;
    }
    public float getWeight()
    {
        return this.weight;
    }
    public int getCalories()
    {
        return this.calories;
    }
    public int getProtein()
    {
        return this.protein;
    }
    public int getCarbs()
    {
        return this.carbs;
    }
    public int getFats()
    {
        return this.fats;
    }
    public int getSteps()
    {
        return this.steps;
    }
    public void setUser(User user)
    {
        this.user=user;
    }
    public void setDate(LocalDate date)
    {
        this.date=date;
    }
    public void setMark(DayMark mark)
    {
        this.mark=mark;
    }
    public void setWeight(float weight)
    {
        this.weight=weight;
    }
    public void setCalories(int calories)
    {
        this.calories=calories;
    }
    public void setProtein(int protein)
    {
        this.protein=protein;
    }
    public void setCarbs(int carbs)
    {
        this.carbs=carbs;
    }
    public void setFats(int fats)
    {
        this.fats=fats;
    }
    public void setSteps(int steps)
    {
        this.steps=steps;
    }
}
