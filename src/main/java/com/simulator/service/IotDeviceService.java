package com.simulator.service;

import com.simulator.entity.DeviceStatus;
import com.simulator.entity.IotDevice;

import java.util.List;

public interface IotDeviceService {
    IotDevice createDevice(IotDevice device);
    List<IotDevice> getAllDevices();
    IotDevice getDeviceById(Long deviceId);
    IotDevice updateDeviceStatus(Long deviceId, DeviceStatus status);
}
