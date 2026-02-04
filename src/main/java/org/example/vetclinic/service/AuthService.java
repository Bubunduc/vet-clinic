package org.example.vetclinic.service;

import org.example.vetclinic.model.Role;
import org.example.vetclinic.model.User;
import org.example.vetclinic.repository.RoleRepository;
import org.example.vetclinic.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    public AuthService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {

            return false;
        }
        else
        {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            Role role = roleRepository.findByName("USER");
            user.setRole(role);
            userRepository.save(user);
            return true;
        }

    }
}
