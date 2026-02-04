package org.example.vetclinic.service;

import org.example.vetclinic.model.MedicalCard;
import org.example.vetclinic.model.Pet;
import org.example.vetclinic.model.User;
import org.example.vetclinic.repository.MedicalCardRepository;
import org.example.vetclinic.repository.PetRepository;
import org.example.vetclinic.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedCardService {
    PetRepository petRepository;
    MedicalCardRepository medCardRepository;
    UserRepository userRepository;
    public MedCardService(PetRepository petRepository, MedicalCardRepository medCardRepository, UserRepository userRepository) {
        this.petRepository = petRepository;
        this.medCardRepository = medCardRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public void addCard(Long petId,
                        String type,
                        String breed,
                        String vaccination,
                        String notes,
                        String lastVisit)
    {
        Pet pet = petRepository.findById(petId).orElseThrow(() -> new RuntimeException("Питомец не найден"));

        MedicalCard card = new MedicalCard();
        card.setPet(pet);
        card.setType(type);
        card.setBreed(breed);
        card.setVaccination(vaccination);
        card.setNotes(notes);

        if (lastVisit != null && !lastVisit.isEmpty()) {
            card.setLastVisit(java.time.LocalDate.parse(lastVisit));
        }

        medCardRepository.save(card);
    }
    @Transactional
    public void editCard(Long id,
                         String type,
                         String breed,
                         String vaccination,
                         String notes,
                         String lastVisit)
    {
        MedicalCard card = medCardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Медицинская карта не найдена"));

        card.setType(type);
        card.setBreed(breed);
        card.setVaccination(vaccination);
        card.setNotes(notes);

        if (lastVisit != null && !lastVisit.isEmpty()) {
            card.setLastVisit(java.time.LocalDate.parse(lastVisit));
        } else {
            card.setLastVisit(null);
        }

        medCardRepository.save(card);
    }
    public boolean isOwnerOrVet(UserDetails userDetails,Long petId)
    {
        User user = userRepository.findByEmail(userDetails.getUsername());
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Питомец не найден"));
        boolean response = (pet.getOwner().getId().equals(user.getId())) || user.getRole().getName().equals("VET");
        return response;
    }
}
