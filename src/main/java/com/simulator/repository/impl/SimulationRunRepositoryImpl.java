package com.simulator.repository.impl;

import com.simulator.entity.SimulationRun;
import com.simulator.entity.SimulationRunStatus;
import com.simulator.repository.SimulationRunRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SimulationRunRepositoryImpl implements SimulationRunRepository {

    private final SessionFactory sessionFactory;

    public SimulationRunRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session currentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public SimulationRun save(SimulationRun run) {
        if (run.getId() == null) {
            currentSession().persist(run);
            return run;
        }
        return currentSession().merge(run);
    }

    @Override
    public Optional<SimulationRun> findById(Long id) {
        return Optional.ofNullable(currentSession().get(SimulationRun.class, id));
    }

    @Override
    public List<SimulationRun> findAll() {
        return currentSession()
                .createQuery("FROM SimulationRun r ORDER BY r.id DESC", SimulationRun.class)
                .list();
    }

    @Override
    public List<SimulationRun> findByStatus(SimulationRunStatus status) {
        return currentSession()
                .createQuery("FROM SimulationRun r WHERE r.status = :status ORDER BY r.id ASC", SimulationRun.class)
                .setParameter("status", status)
                .list();
    }
}
