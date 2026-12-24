package com.simulator.repository.impl;

import com.simulator.entity.IotDevice;
import com.simulator.repository.IotDeviceRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class IotDeviceRepositoryImpl implements IotDeviceRepository {

    private final SessionFactory sessionFactory;

    public IotDeviceRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session currentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public IotDevice save(IotDevice device) {
        if (device.getId() == null) {
            currentSession().persist(device);
            return device;
        }
        return currentSession().merge(device);
    }

    @Override
    public Optional<IotDevice> findById(Long id) {
        return Optional.ofNullable(currentSession().get(IotDevice.class, id));
    }

    @Override
    public Optional<IotDevice> findByDeviceCode(String deviceCode) {
        return currentSession()
                .createQuery("FROM IotDevice d WHERE d.deviceCode = :deviceCode", IotDevice.class)
                .setParameter("deviceCode", deviceCode)
                .uniqueResultOptional();
    }

    @Override
    public List<IotDevice> findAll() {
        return currentSession()
                .createQuery("FROM IotDevice d ORDER BY d.id ASC", IotDevice.class)
                .list();
    }
}
