package org.example.vetclinic.repository;


import org.example.vetclinic.model.MedicalCard;
import org.example.vetclinic.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalCardRepository extends JpaRepository<MedicalCard, Long> {
    MedicalCard findByPetId(Long petId);
}
