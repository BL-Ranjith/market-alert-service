package com.simulator.controller;

import com.simulator.entity.DeviceStatus;
import com.simulator.entity.IotDevice;
import com.simulator.service.IotDeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final IotDeviceService deviceService;

    public DeviceController(IotDeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @PostMapping
    public ResponseEntity<IotDevice> createDevice(@RequestBody IotDevice device) {
        return ResponseEntity.ok(deviceService.createDevice(device));
    }

    @GetMapping
    public ResponseEntity<List<IotDevice>> getAllDevices() {
        return ResponseEntity.ok(deviceService.getAllDevices());
    }

    @GetMapping("/{deviceId}")
    public ResponseEntity<IotDevice> getDevice(@PathVariable Long deviceId) {
        return ResponseEntity.ok(deviceService.getDeviceById(deviceId));
    }

    @PatchMapping("/{deviceId}/status")
    public ResponseEntity<IotDevice> updateStatus(@PathVariable Long deviceId,
                                                  @RequestBody Map<String, String> body) {
        DeviceStatus status = DeviceStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(deviceService.updateDeviceStatus(deviceId, status));
    }
}
