package com.timeplanner.repository;

import com.timeplanner.model.RefreshToken;
import com.timeplanner.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class RefreshTokenRepository implements RefreshTokenRepositoryInterface
{
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public RefreshToken save(RefreshToken refreshToken)
    {
        if (refreshToken.getId()==null)
        {
            entityManager.persist(refreshToken);
            return refreshToken;
        }
        else
        {
            return entityManager.merge(refreshToken);
        }
    }

    @Override
    public Optional<RefreshToken> findByToken(String token)
    {
        try
        {
            RefreshToken result=entityManager.createQuery("select r from RefreshToken r where r.token=:t", RefreshToken.class)
                    .setParameter("t", token)
                    .getSingleResult();
            return Optional.of(result);
        }
        catch (NoResultException e)
        {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public void delete(RefreshToken refreshToken)
    {
        if (entityManager.contains(refreshToken))
        {
            entityManager.remove(refreshToken);
        }
        else
        {
            entityManager.remove(entityManager.merge(refreshToken));
        }
    }

    @Override
    @Transactional
    public void deleteByUser(User user)
    {
        entityManager.createQuery("delete from RefreshToken r where r.user=:u")
                .setParameter("u",user)
                .executeUpdate();
    }
}
