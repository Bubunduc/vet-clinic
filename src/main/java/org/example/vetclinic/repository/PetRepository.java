package org.example.vetclinic.repository;

import org.example.vetclinic.model.Pet;

import org.example.vetclinic.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findAllByOwnerId(Long Id);
    List<Pet> findByOwner(User owner);

}
