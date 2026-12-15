package com.civicvision.service;

import com.civicvision.dto.RegisterRequest;
import com.civicvision.model.Role;
import com.civicvision.model.User;
import com.civicvision.repository.RoleRepository;
import com.civicvision.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.encoder = encoder;
    }

    @PostConstruct
    public void initRoles() {
        for (String roleName : List.of("CITIZEN", "OFFICER", "ADMIN")) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                roleRepository.save(new Role(roleName));
            }
        }

        if (userRepository.findByEmail("admin@CivicVision.local").isEmpty()) {
            User admin = new User();
            admin.setName("CivicVision Administrator");
            admin.setEmail("admin@CivicVision.local");
            admin.setPassword(encoder.encode("Admin@123"));
            admin.setRoles(new HashSet<>(Set.of(roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("Admin role not found")))));
            userRepository.save(admin);
        }
    }

    public User registerCitizen(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use");
        }

        User u = new User();
        u.setName(request.getName());
        u.setEmail(request.getEmail());
        u.setPassword(encoder.encode(request.getPassword()));

        Set<Role> roles = new HashSet<>();
        Role citizenRole = roleRepository.findByName("CITIZEN")
                .orElseThrow(() -> new RuntimeException("Role not found"));
        roles.add(citizenRole);

        u.setRoles(roles);
        return userRepository.save(u);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role.toUpperCase());
    }

    public Long getUserIdByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }

}