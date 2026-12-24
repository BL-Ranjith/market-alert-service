package com.simulator.config;

import com.simulator.entity.Role;
import com.simulator.entity.User;
import com.simulator.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;

    public DataInitializer(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        if (!userService.existsByUsername("superadmin")) {
            User superAdmin = new User();
            superAdmin.setName("Super Admin");
            superAdmin.setUsername("superadmin");
            superAdmin.setEmail("superadmin@simulator.com");
            superAdmin.setPassword("SuperAdmin@123");
            superAdmin.setRole(Role.SUPER_ADMIN);
            superAdmin.setActive(true);
            userService.createUser(superAdmin);
        }
    }
}
