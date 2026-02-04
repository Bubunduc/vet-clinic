package org.example.vetclinic.config;
import org.example.vetclinic.model.Role;
import org.example.vetclinic.model.User;
import org.example.vetclinic.repository.RoleRepository;
import org.example.vetclinic.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner init(RoleRepository roleRepository, UserRepository userRepository) {
        return args -> {
            // --- создаём роли, если их нет ---
            if (roleRepository.count() == 0) {
                Role userRole = new Role("USER");
                Role vetRole = new Role("VET");
                Role adminRole = new Role("ADMIN");

                roleRepository.save(userRole);
                roleRepository.save(vetRole);
                roleRepository.save(adminRole);
            }

            // --- создаём админа, если его нет ---
            if (!userRepository.existsByEmail("admin@example.com")) {
                Role adminRole = roleRepository.findByName("ADMIN");

                User admin = new User();
                admin.setFirstName("Данила");
                admin.setLastName("Румянцев");
                admin.setMiddleName("Сергеевич");
                admin.setEmail("admin@example.com");
                // шифруем пароль (лучше всегда хранить хеш)
                admin.setPassword(new BCryptPasswordEncoder().encode("admin"));
                admin.setRole(adminRole);

                userRepository.save(admin);
            }
        };
    }
}
