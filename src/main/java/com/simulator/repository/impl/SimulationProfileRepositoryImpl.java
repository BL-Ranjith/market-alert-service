package com.simulator.repository.impl;

import com.simulator.entity.SimulationProfile;
import com.simulator.repository.SimulationProfileRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SimulationProfileRepositoryImpl implements SimulationProfileRepository {

    private final SessionFactory sessionFactory;

    public SimulationProfileRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session currentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public SimulationProfile save(SimulationProfile profile) {
        if (profile.getId() == null) {
            currentSession().persist(profile);
            return profile;
        }
        return currentSession().merge(profile);
    }

    @Override
    public Optional<SimulationProfile> findById(Long id) {
        return Optional.ofNullable(currentSession().get(SimulationProfile.class, id));
    }

    @Override
    public Optional<SimulationProfile> findByName(String name) {
        return currentSession()
                .createQuery("FROM SimulationProfile p WHERE p.name = :name", SimulationProfile.class)
                .setParameter("name", name)
                .uniqueResultOptional();
    }

    @Override
    public List<SimulationProfile> findAll() {
        return currentSession()
                .createQuery("FROM SimulationProfile p ORDER BY p.id ASC", SimulationProfile.class)
                .list();
    }
}
