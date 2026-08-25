package com.timeplanner.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Entity<ID>
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private ID id;
    public Entity(){}
    public Entity(ID id)
    {
        this.id=id;
    }
    public ID getId()
    {
        return this.id;
    }
    public void setId(ID id)
    {
        this.id=id;
    }
}
