package com.simulator.repository;

import com.simulator.entity.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for {@link User} persistence operations.
 */
public interface UserRepository {

    User save(User user);

    User update(User user);

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    List<User> findAll();

    void deleteById(Long id);
}
