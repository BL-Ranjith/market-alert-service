package com.simulator.service.impl;

import com.simulator.entity.DeviceStatus;
import com.simulator.entity.IotDevice;
import com.simulator.repository.IotDeviceRepository;
import com.simulator.service.IotDeviceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class IotDeviceServiceImpl implements IotDeviceService {

    private final IotDeviceRepository deviceRepository;

    public IotDeviceServiceImpl(IotDeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @Override
    public IotDevice createDevice(IotDevice device) {
        if (device.getDeviceCode() == null || device.getDeviceCode().isBlank()) {
            throw new IllegalArgumentException("deviceCode is required");
        }
        deviceRepository.findByDeviceCode(device.getDeviceCode()).ifPresent(existing -> {
            throw new IllegalArgumentException("Device already exists with deviceCode: " + device.getDeviceCode());
        });
        if (device.getStatus() == null) {
            device.setStatus(DeviceStatus.ACTIVE);
        }
        if (device.getCreatedAt() == null) {
            device.setCreatedAt(java.time.LocalDateTime.now());
        }
        return deviceRepository.save(device);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IotDevice> getAllDevices() {
        return deviceRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public IotDevice getDeviceById(Long deviceId) {
        return deviceRepository.findById(deviceId)
                .orElseThrow(() -> new IllegalArgumentException("Device not found with id: " + deviceId));
    }

    @Override
    public IotDevice updateDeviceStatus(Long deviceId, DeviceStatus status) {
        IotDevice device = getDeviceById(deviceId);
        device.setStatus(status);
        return deviceRepository.save(device);
    }
}
