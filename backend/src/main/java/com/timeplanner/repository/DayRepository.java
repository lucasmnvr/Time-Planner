package com.timeplanner.repository;

import com.timeplanner.model.Day;
import com.timeplanner.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@Transactional
public class DayRepository implements DayRepositoryInterface
{
    @PersistenceContext
    private EntityManager em;

    public Day addDay(Day day)
    {
        TypedQuery<Long> q=em.createQuery("select count(d) from Day d where d.date=:a and d.user=:u",Long.class);
        q.setParameter("a",day.getDate());
        q.setParameter("u",day.getUser());
        if (q.getSingleResult()==0L)
        {
            em.persist(day);
        }
        return day;
    }

    public Day editDay(Day day)
    {
        return em.merge(day);
    }

    public void deleteDay(Day day)
    {
        em.remove(day);
    }

    public Day getDayByDate(LocalDate date,User user)
    {
        TypedQuery<Day> q=em.createQuery("from Day d where d.date=:a and d.user=:u",Day.class);
        q.setParameter("a",date);
        q.setParameter("u",user);
        return q.getSingleResult();
    }

    public Day getDayById(Long id)
    {
        return em.find(Day.class,id);
    }

    public List<Day> getDaysOfUser(User user)
    {
        TypedQuery<Day> q=em.createQuery("from Day d where d.user=:a",Day.class);
        q.setParameter("a",user);
        return q.getResultList();
    }
}
