package com.aamjan.service;

import com.aamjan.dto.RegisterRequest;
import com.aamjan.model.Role;
import com.aamjan.model.User;
import com.aamjan.repository.RoleRepository;
import com.aamjan.repository.UserRepository;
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
        for (String name : List.of("CITIZEN", "OFFICER", "ADMIN")) {
            if (roleRepository.findByName(name).isEmpty()) roleRepository.save(new Role(name));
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

    public User createOfficer(RegisterRequest request) {
        if (request.getName() == null || request.getName().isBlank() || request.getEmail() == null || request.getEmail().isBlank() || request.getPassword() == null || request.getPassword().isBlank() || request.getDepartment() == null || request.getDepartment().isBlank()) throw new IllegalArgumentException("All officer fields are required.");
        if (userRepository.existsByEmail(request.getEmail())) throw new IllegalArgumentException("Email already in use.");
        Role role = roleRepository.findByName("OFFICER").orElseThrow(() -> new RuntimeException("Officer role not found"));
        User u = new User();
        u.setName(request.getName().trim());
        u.setEmail(request.getEmail().trim());
        u.setPassword(encoder.encode(request.getPassword()));
        u.setDepartment(request.getDepartment().trim());
        u.setRoles(new HashSet<>(Set.of(role)));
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
