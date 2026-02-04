package org.example.vetclinic.service;

import org.example.vetclinic.model.Pet;
import org.example.vetclinic.model.User;
import org.example.vetclinic.repository.PetRepository;
import org.example.vetclinic.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;



@Service
public class PetService {

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads";
    PetRepository petRepository;
    UserRepository userRepository;
    PetService(PetRepository petRepository, UserRepository userRepository) {
        this.petRepository = petRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public void addPet(String name, UserDetails userDetails, MultipartFile file) {
        User owner = userRepository.findByEmail(userDetails.getUsername());
        Pet pet = new Pet();
        pet.setName(name);
        pet.setOwner(owner);

        if (file != null && !file.isEmpty()) {
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("Можно загружать только изображения");
            }

            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path path = Paths.get(UPLOAD_DIR, fileName);

            try {
                Files.createDirectories(path.getParent());
                Files.write(path, file.getBytes());
                pet.setPhoto("/uploads/" + fileName);
            } catch (IOException e) {
                throw new RuntimeException("Ошибка сохранения файла", e);
            }
        } else {
            pet.setPhoto("/uploads/default-pet.png");
        }

        petRepository.save(pet);
    }
    public void deletePet(Long id,UserDetails userDetails) {
        Pet pet = petRepository.findById(id).orElse(null);
        User owner = userRepository.findByEmail(userDetails.getUsername());
        if (pet != null && pet.getOwner().getEmail().equals(owner.getEmail())) {
            petRepository.delete(pet);
        }
    }
}
