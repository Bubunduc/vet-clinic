package org.example.vetclinic.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "medical_cards")
public class MedicalCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    @JoinColumn(name = "pet_id", nullable = false, unique = true)
    private Pet pet;
    private String type;
    private String breed;
    private String vaccination;
    private String notes;
    private LocalDate lastVisit;
    public MedicalCard() {}

    public MedicalCard(Pet pet, String type, String breed, String vaccination, String notes, LocalDate lastVisit) {
        this.pet = pet;
        this.type = type;
        this.breed = breed;
        this.vaccination = vaccination;

        this.notes = notes;
        this.lastVisit = lastVisit;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Pet getPet() { return pet; }
    public void setPet(Pet pet) { this.pet = pet; }

    public String getVaccination() { return vaccination; }
    public void setVaccination(String vaccination) { this.vaccination = vaccination; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDate getLastVisit() { return lastVisit; }
    public void setLastVisit(LocalDate lastVisit) { this.lastVisit = lastVisit; }
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }
}

