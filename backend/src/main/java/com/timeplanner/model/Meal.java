package com.timeplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@jakarta.persistence.Entity
@Table(name="meals")
public class Meal extends Entity<Long>
{
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name="day_id",nullable = false)
    private Day day;
    @ManyToOne
    @JoinColumn(name="recipe_id",nullable = false)
    private Recipe recipe;
    @Column(name="servings",nullable = false)
    private float servings;
    public Meal(){}
    public Meal(Day day,Recipe recipe,float servings)
    {
        this.day=day;
        this.recipe=recipe;
        this.servings=servings;
    }
    public Meal(Long id, Day day,Recipe recipe,float servings)
    {
        super(id);
        this.day=day;
        this.recipe=recipe;
        this.servings=servings;
    }
    public Day getDay()
    {
        return this.day;
    }
    public Recipe getRecipe()
    {
        return this.recipe;
    }
    public float getServings()
    {
        return this.servings;
    }
    public void setDay(Day day)
    {
        this.day=day;
    }
    public void setRecipe(Recipe recipe)
    {
        this.recipe=recipe;
    }
    public void setServings(float servings)
    {
        this.servings=servings;
    }
}
