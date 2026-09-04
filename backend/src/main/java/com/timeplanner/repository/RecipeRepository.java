package com.timeplanner.repository;

import com.timeplanner.model.Recipe;
import com.timeplanner.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class RecipeRepository implements RecipeRepositoryInterface
{
    @PersistenceContext
    private EntityManager em;

    public Recipe addRecipe(Recipe recipe)
    {
        em.persist(recipe);
        return recipe;
    }

    public Recipe editRecipe(Recipe recipe)
    {
        return em.merge(recipe);
    }

    public void deleteRecipe(Recipe recipe)
    {
        em.remove(recipe);
    }

    public Recipe getRecipeById(Long id)
    {
        return em.find(Recipe.class,id);
    }

    public List<Recipe> getRecipesOfUser(User user)
    {
        TypedQuery<Recipe> q=em.createQuery("from Recipe r where r.user=:u and r.isRecipe=true",Recipe.class);
        q.setParameter("u",user);
        return q.getResultList();
    }

    public List<Recipe> getQuickRecipesOfUser(User user)
    {
        TypedQuery<Recipe> q=em.createQuery("from Recipe r where r.user=:u and r.isRecipe=false",Recipe.class);
        q.setParameter("u",user);
        return q.getResultList();
    }
}
