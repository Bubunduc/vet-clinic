package org.example.vetclinic.repository;

import org.example.vetclinic.model.Appointment;
import org.example.vetclinic.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByVetOrderByAppointmentDate(User vet);
    List<Appointment> findByOwnerOrderByAppointmentDate(User owner);
    boolean existsByVetAndAppointmentDate(User vet, LocalDateTime dateTime);
    List<Appointment> findByVetAndAppointmentDateBetween(User vet, LocalDateTime start, LocalDateTime end);

}
