//backend\src\main\java\com\CivicVision\repository\UserRepository.java
package com.civicvision.repository;

import com.civicvision.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name = :roleName OR r.name = CONCAT('ROLE_', :roleName)")
    List<User> findByRole(@Param("roleName") String roleName);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r " +
           "WHERE r.name = 'OFFICER' AND LOWER(u.department) = LOWER(:department)")
    List<User> findOfficersByDepartment(@Param("department") String department);
}