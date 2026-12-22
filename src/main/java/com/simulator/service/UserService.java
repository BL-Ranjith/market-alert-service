package com.simulator.service;

import com.simulator.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing users and Super Admin operations.
 */
public interface UserService {

    User createUser(User user);

    User updateUser(Long id, User user);

    Optional<User> getUserById(Long id);

    Optional<User> getUserByUsername(String username);

    boolean existsByUsername(String username);

    List<User> getAllUsers();

    User updateUserRole(Long id, com.simulator.entity.Role role);

    void deleteUser(Long id);
}
