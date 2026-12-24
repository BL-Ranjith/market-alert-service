package com.simulator.repository;

import com.simulator.entity.IotDevice;

import java.util.List;
import java.util.Optional;

public interface IotDeviceRepository {
    IotDevice save(IotDevice device);
    Optional<IotDevice> findById(Long id);
    Optional<IotDevice> findByDeviceCode(String deviceCode);
    List<IotDevice> findAll();
}
