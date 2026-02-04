package org.example.vetclinic.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Entity
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime appointmentDate;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne
    @JoinColumn(name = "vet_id", nullable = false)
    private User vet;

    @ManyToOne
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;
    String reason;
    @Column(nullable = false)
    private boolean completed = false;



    public Appointment() {}

    public Appointment(Pet pet, User vet, LocalDateTime appointmentDate) {
        this.pet = pet;
        this.vet = vet;
        this.appointmentDate = appointmentDate;
        this.owner = pet.getOwner();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(LocalDateTime appointmentDate) { this.appointmentDate = appointmentDate; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public User getVet() { return vet; }
    public void setVet(User vet) { this.vet = vet; }

    public Pet getPet() { return pet; }
    public void setPet(Pet pet) {
        this.pet = pet;
        this.owner = pet.getOwner();
    }

    public String getReason() {
        return reason;
    }
    public void setReason(String reason) {
        this.reason = reason;
    }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
