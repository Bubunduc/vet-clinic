package org.example.vetclinic.controller;

import org.example.vetclinic.model.*;
import org.example.vetclinic.repository.*;
import org.example.vetclinic.service.AppointmentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final AppointmentRepository appointmentRepository;

    public AppointmentController(AppointmentService appointmentService,
                                 UserRepository userRepository,
                                 PetRepository petRepository,
                                 AppointmentRepository appointmentRepository) {
        this.appointmentService = appointmentService;
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/user")
    public String showAppointmentForm(@AuthenticationPrincipal UserDetails userDetails,
                                      Model model) {

        User owner = userRepository.findByEmail(userDetails.getUsername());
        List<Appointment> appointments = appointmentRepository.findByOwnerOrderByAppointmentDate(owner);
        List<Pet> pets = petRepository.findByOwner(owner);
        List<User> doctors = userRepository.findAllVets();
        model.addAttribute("now", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        model.addAttribute("appointments", appointments);
        model.addAttribute("pets", pets);
        model.addAttribute("doctors", doctors);

        return "appointment/user";
    }

    @PostMapping("/user/add")
    public String addAppointment(@RequestParam Long petId,
                                 @RequestParam Long doctorId,
                                 @RequestParam String dateTimeStr,
                                 @RequestParam String reason,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model) {

        User owner = userRepository.findByEmail(userDetails.getUsername());
        Pet pet = petRepository.findById(petId).orElse(null);
        User doctor = userRepository.findById(doctorId).orElse(null);
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr);
        List<User> doctors = userRepository.findAllVets();
        AppointmentService.AppointmentResult result = appointmentService.createAppointment(pet, doctor, dateTime, reason);

        if (result != AppointmentService.AppointmentResult.SUCCESS) {

            String errorMessage = switch (result) {
                case PAST_TIME -> "Нельзя записаться в прошлое время";
                case OUTSIDE_WORKING_HOURS -> "Врач работает с 09:00 до 18:00";
                case BUSY -> "Это время уже занято";
                default -> "Ошибка записи";
            };
            List<Appointment> appointments = appointmentRepository.findByOwnerOrderByAppointmentDate(owner);
            model.addAttribute("error", errorMessage);
            model.addAttribute("pets", petRepository.findByOwner(owner));
            model.addAttribute("doctors", doctors);
            model.addAttribute("appointments", appointments);
            return "appointment/user";
        }


        return "redirect:/profile";
    }

    @GetMapping("/vet")
    public String vetAppointments(@AuthenticationPrincipal UserDetails userDetails,
                                  Model model) {

        User vet = userRepository.findByEmail(userDetails.getUsername());
        List<Appointment> appointments = appointmentRepository.findByVetOrderByAppointmentDate(vet);
        model.addAttribute("appointments", appointments);

        return "appointment/vet";
    }

    @PostMapping("/vet/delete/{id}")
    public String deleteByVet(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails) {

        User vet = userRepository.findByEmail(userDetails.getUsername());
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        appointmentService.deleteByVet(appointment, vet);
        return "redirect:/appointment/vet";
    }

    @PostMapping("/user/delete/{id}")
    public String deleteByUser(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails) {

        User owner = userRepository.findByEmail(userDetails.getUsername());
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        appointmentService.deleteByOwner(appointment, owner);
        return "redirect:/profile";
    }
}
