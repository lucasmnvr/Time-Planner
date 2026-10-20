package com.timeplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalTime;

@jakarta.persistence.Entity
@Table(name="tasks")
public class Task extends Entity<Long>
{
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name="day_id",nullable = false)
    private Day day;
    @Column(name="start_time",nullable = false)
    private LocalTime startTime;
    @Column(name="end_time",nullable = false)
    private LocalTime endTime;
    @Column(name="description",nullable = false)
    private String description;
    public Task(){}
    public Task(Day day, LocalTime start, LocalTime end, String description)
    {
        this.day=day;
        this.startTime=start;
        this.endTime=end;
        this.description=description;
    }
    public Task(Long id, Day day, LocalTime start, LocalTime end, String description)
    {
        super(id);
        this.day=day;
        this.startTime=start;
        this.endTime=end;
        this.description=description;
    }
    public Day getDay()
    {
        return this.day;
    }
    public LocalTime getStartTime()
    {
        return this.startTime;
    }
    public LocalTime getEndTime()
    {
        return this.endTime;
    }
    public String getDescription()
    {
        return this.description;
    }
    public void setDay(Day day)
    {
        this.day=day;
    }
    public void setStartTime(LocalTime start)
    {
        this.startTime=start;
    }
    public void setEndTime(LocalTime end)
    {
        this.endTime=end;
    }
    public void setDescription(String description)
    {
        this.description=description;
    }
}
