package com.timeplanner.repository;

import com.timeplanner.model.Day;
import com.timeplanner.model.Meal;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class MealRepository implements MealRepositoryInterface
{
    @PersistenceContext
    private EntityManager em;

    public Meal addMeal(Meal meal)
    {
        em.persist(meal);
        return meal;
    }

    public Meal editMeal(Meal meal)
    {
        return em.merge(meal);
    }

    public void deleteMeal(Meal meal)
    {
        Meal aux=em.find(Meal.class,meal.getId());
        em.remove(aux);
    }

    public Meal getMealById(Long id)
    {
        return em.find(Meal.class,id);
    }

    public List<Meal> getMealsOfDay(Day day)
    {
        TypedQuery<Meal> q=em.createQuery("from Meal m where m.day=:d",Meal.class);
        q.setParameter("d",day);
        return q.getResultList();
    }
}
