package org.example.vetclinic.service;

import org.example.vetclinic.model.Pet;
import org.example.vetclinic.model.User;
import org.example.vetclinic.repository.PetRepository;
import org.example.vetclinic.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfileService {
    PetRepository petRepository;
    ProfileService(PetRepository petRepository) {
        this.petRepository = petRepository;
    }


}
