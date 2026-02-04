package org.example.vetclinic.service;

import org.example.vetclinic.model.Appointment;
import org.example.vetclinic.model.Pet;
import org.example.vetclinic.model.User;
import org.example.vetclinic.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class AppointmentService {
    public enum AppointmentResult {
        SUCCESS,
        PAST_TIME,
        OUTSIDE_WORKING_HOURS,
        BUSY
    }

    AppointmentRepository appointmentRepository;
    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }
    @Transactional
    public AppointmentResult createAppointment(Pet pet,
                                               User vet,
                                               LocalDateTime dateTime,
                                               String reason) {

        //Запрет записи в прошлое
        if (dateTime.isBefore(LocalDateTime.now())) {
            return AppointmentResult.PAST_TIME;
        }

        //Проверка рабочего времени
        LocalTime time = dateTime.toLocalTime();

        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(18, 0);

        if (time.isBefore(start) || time.isAfter(end)) {
            return AppointmentResult.OUTSIDE_WORKING_HOURS;
        }


        //Проверка занятости врача
        if (!isVetAvailable(vet,dateTime)) {
            return AppointmentResult.BUSY;
        }

        //Создание записи
        Appointment appointment = new Appointment();
        appointment.setPet(pet);
        appointment.setVet(vet);
        appointment.setAppointmentDate(dateTime);
        appointment.setReason(reason);

        appointmentRepository.save(appointment);

        return AppointmentResult.SUCCESS;
    }


    @Transactional
    public void deleteByVet(Appointment appointment, User vet) {
        if (!appointment.getVet().getId().equals(vet.getId())) {
            throw new RuntimeException("Вы не можете удалить эту запись");
        }

        appointmentRepository.delete(appointment);
    }
    @Transactional
    public void deleteByOwner(Appointment appointment, User owner) {
        if (!appointment.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Вы не можете удалить эту запись");
        }
        appointmentRepository.delete(appointment);
    }
    public boolean isVetAvailable(User vet, LocalDateTime dateTime) {
        LocalDateTime start = dateTime;
        LocalDateTime end = dateTime.plusMinutes(30); // слот 30 минут
        return appointmentRepository.findByVetAndAppointmentDateBetween(vet, start, end).isEmpty();
    }
    public void changeStatus(Long appointmentId)
    {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Запись не найдена"));
        appointment.setCompleted(true);
        appointmentRepository.save(appointment);
    }


}
