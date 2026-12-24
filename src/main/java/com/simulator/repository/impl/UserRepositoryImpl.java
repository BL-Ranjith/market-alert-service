package com.simulator.repository.impl;

import com.simulator.entity.User;
import com.simulator.repository.UserRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Native Hibernate implementation of {@link UserRepository} using {@link SessionFactory}.
 */
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final SessionFactory sessionFactory;

    public UserRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session currentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public User save(User user) {
        currentSession().persist(user);
        return user;
    }

    @Override
    public User update(User user) {
        return currentSession().merge(user);
    }

    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(currentSession().get(User.class, id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return currentSession()
                .createQuery("FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username)
                .uniqueResultOptional();
    }

    @Override
    public boolean existsByUsername(String username) {
        Long count = currentSession()
                .createQuery("SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                .setParameter("username", username)
                .uniqueResult();
        return count != null && count > 0;
    }

    @Override
    public List<User> findAll() {
        return currentSession()
                .createQuery("FROM User", User.class)
                .getResultList();
    }

    @Override
    public void deleteById(Long id) {
        findById(id).ifPresent(user -> currentSession().remove(user));
    }
}
