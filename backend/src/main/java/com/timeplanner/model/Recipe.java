package com.timeplanner.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import com.timeplanner.model.Entity;

import java.util.ArrayList;
import java.util.List;

@jakarta.persistence.Entity
@Table(name="recipes")
public class Recipe extends Entity<Long>
{
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name="user_id",nullable = false)
    private User user;
    @Column(name="title",nullable = false)
    private String title;
    @Column(name="ingredients",nullable = false)
    private String ingredients;
    @Column(name="preparation",nullable = false)
    private String preparation;
    @Column(name="calories",nullable = false)
    private int calories;
    @Column(name="protein",nullable = false)
    private int protein;
    @Column(name="carbs",nullable = false)
    private int carbs;
    @Column(name="fats",nullable = false)
    private int fats;
    @Column(name="is_recipe",nullable = false)
    private boolean isRecipe;
    @JsonIgnore
    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Meal> meals=new ArrayList<>();
    public Recipe(){}
    public Recipe(User user, String title, String ingredients, String preparation, int calories, int protein, int carbs, int fats, boolean isRecipe)
    {
        this.user=user;
        this.title=title;
        this.ingredients=ingredients;
        this.preparation=preparation;
        this.calories=calories;
        this.protein=protein;
        this.carbs=carbs;
        this.fats=fats;
        this.isRecipe=isRecipe;
    }
    public Recipe(Long id, User user, String title, String ingredients, String preparation, int calories, int protein, int carbs, int fats, boolean isRecipe)
    {
        super(id);
        this.user=user;
        this.title=title;
        this.ingredients=ingredients;
        this.preparation=preparation;
        this.calories=calories;
        this.protein=protein;
        this.carbs=carbs;
        this.fats=fats;
        this.isRecipe=isRecipe;
    }
    public User getUser()
    {
        return this.user;
    }
    public String getTitle()
    {
        return this.title;
    }
    public String getIngredients()
    {
        return this.ingredients;
    }
    public String getPreparation()
    {
        return this.preparation;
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
    public boolean getIsRecipe() { return this.isRecipe; }
    public void setUser(User user)
    {
        this.user=user;
    }
    public void setTitle(String title)
    {
        this.title=title;
    }
    public void setIngredients(String ingredients)
    {
        this.ingredients=ingredients;
    }
    public void setPreparation(String preparation)
    {
        this.preparation=preparation;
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
    public void setIsRecipe(boolean isRecipe) { this.isRecipe=isRecipe; }
}
