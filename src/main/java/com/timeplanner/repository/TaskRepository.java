package com.timeplanner.repository;

import com.timeplanner.model.Day;
import com.timeplanner.model.Task;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class TaskRepository implements TaskRepositoryInterface
{
    @PersistenceContext
    private EntityManager em;

    public Task addTask(Task task)
    {
        em.persist(task);
        return task;
    }

    public Task editTask(Task task)
    {
        return em.merge(task);
    }

    public void deleteTask(Task task)
    {
        em.remove(task);
    }

    public Task getTaskById(Long id)
    {
        return em.find(Task.class, id);
    }

    public List<Task> getTasksOfDay(Day day)
    {
        TypedQuery<Task> q=em.createQuery("from Task t where t.day=:d",Task.class);
        q.setParameter("d",day);
        return q.getResultList();
    }
}
