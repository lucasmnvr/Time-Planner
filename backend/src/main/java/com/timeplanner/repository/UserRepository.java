package com.timeplanner.repository;

import com.timeplanner.model.User;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public class UserRepository implements UserRepositoryInterface
{
    @PersistenceContext
    private EntityManager em;

    public User addUser(User user)
    {
        TypedQuery<Long> q=em.createQuery("select count(u) from User u where u.username=:un or u.email=:em", Long.class);
        q.setParameter("un",user.getUsername());
        q.setParameter("em",user.getEmail());
        if (q.getSingleResult()==0L)
        {
            em.persist(user);
        }
        return user;
    }

    public User editUser(User user)
    {
        return em.merge(user);
    }

    public void deleteUser(User user)
    {
        em.remove(user);
    }

    public User getUserByUsername(String username)
    {
        TypedQuery<User> q=em.createQuery("from User s where s.username=:u",User.class);
        q.setParameter("u",username);
        return q.getSingleResult();
    }

    public User getUserByEmail(String email) {
        try
        {
            TypedQuery<User> q = em.createQuery("from User u where u.email = :e", User.class);
            q.setParameter("e", email);
            return q.getSingleResult();
        }
        catch (NoResultException e)
        {
            return null;
        }
    }

    public User getUserById(Long id)
    {
        return em.find(User.class,id);
    }

    public List<User> getUsers()
    {
        TypedQuery<User> q=em.createQuery("from User",User.class);
        return q.getResultList();
    }

    public boolean isUsernameAvailable(String username, Long id)
    {
        TypedQuery<Long> q=em.createQuery("select count(u) from User u where u.username=:un and u.id<>:currentId",Long.class);
        q.setParameter("un",username);
        q.setParameter("currentId",id);
        return q.getSingleResult() == 0L;
    }

    public boolean isEmailAvailable(String email, Long id)
    {
        TypedQuery<Long> q=em.createQuery("select count(u) from User u where u.email=:e and u.id<>:currentId",Long.class);
        q.setParameter("e",email);
        q.setParameter("currentId",id);
        return q.getSingleResult() == 0L;
    }
}
