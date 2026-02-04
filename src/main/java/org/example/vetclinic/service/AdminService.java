package org.example.vetclinic.service;

import org.example.vetclinic.model.Role;
import org.example.vetclinic.model.User;
import org.example.vetclinic.repository.RoleRepository;
import org.example.vetclinic.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

@Service
public class AdminService {

    UserRepository userRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;
    public AdminService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
    public boolean register(String email,
                            String password,
                            Long roleId,
                            String firstName,
                            String lastName,
                            String middleName) {

        if (userRepository.existsByEmail(email)){

            return false;
        }
        else
        {
            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new RuntimeException("Role not found"));
            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setMiddleName(middleName);
            userRepository.save(user);
            return true;
        }

    }
}
