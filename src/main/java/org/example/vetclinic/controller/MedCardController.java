package org.example.vetclinic.controller;

import org.example.vetclinic.model.MedicalCard;
import org.example.vetclinic.model.Pet;
import org.example.vetclinic.repository.MedicalCardRepository;
import org.example.vetclinic.repository.PetRepository;
import org.example.vetclinic.service.AppointmentService;
import org.example.vetclinic.service.MedCardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/medcard")
public class MedCardController {

    private final PetRepository petRepository;
    private final MedicalCardRepository medCardRepository;
    MedCardService medCardService;
    AppointmentService appointmentService;

    public MedCardController(PetRepository petRepository,
                             MedicalCardRepository medCardRepository,
                             MedCardService medCardService,
                             AppointmentService appointmentService) {
        this.petRepository = petRepository;
        this.medCardRepository = medCardRepository;
        this.medCardService = medCardService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/add/{petId}/{appointmentId}")
    public String showAddForm(@PathVariable Long petId,
                              @PathVariable Long appointmentId,
                              Model model) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Питомец не найден"));
        model.addAttribute("pet", pet);
        model.addAttribute("appointmentId", appointmentId); // передаем в форму
        return "medcard/add";
    }



    @PostMapping("/add")
    public String addMedicalCard(@RequestParam Long petId,
                                 @RequestParam String type,
                                 @RequestParam String breed,
                                 @RequestParam String vaccination,
                                 @RequestParam String notes,
                                 @RequestParam(required = false) String lastVisit,
                                 @RequestParam(required = false) Long appointmentId) {

        medCardService.addCard(
                petId,
                type,
                breed,
                vaccination,
                notes,
                lastVisit);
        if (appointmentId != null) {
            appointmentService.changeStatus(appointmentId); // помечаем запись завершённой
        }
        return "redirect:/profile";
    }
    @GetMapping("/edit/{petId}/{appointmentId}")
    public String showEditForm(@PathVariable Long petId,
                               @PathVariable Long appointmentId,
                               Model model) {
        MedicalCard card = medCardRepository.findByPetId(petId);
        model.addAttribute("card", card);
        model.addAttribute("appointmentId", appointmentId);
        return "medcard/edit";
    }

    @PostMapping("/edit")
    public String editMedicalCard(@RequestParam Long id,
                                  @RequestParam Long petId,
                                  @RequestParam String type,
                                  @RequestParam String breed,
                                  @RequestParam String vaccination,
                                  @RequestParam String notes,
                                  @RequestParam(required = false) String lastVisit,
                                  @RequestParam Long appointmentId) {

        medCardService.editCard(id, type, breed, vaccination, notes, lastVisit);
        // помечаем запись как завершённую
        appointmentService.changeStatus(appointmentId);

        return "redirect:/appointment/vet";
    }

    @GetMapping("/view/{petId}")
    public String viewMedicalCard(@PathVariable Long petId,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  Model model) {



        boolean isowner = medCardService.isOwnerOrVet(userDetails,petId);
        if (!isowner) {
            throw new RuntimeException("Доступ запрещен"); // пациент может видеть только свои карты
        }

        MedicalCard card = medCardRepository.findByPetId(petId);
        model.addAttribute("card", card);
        return "medcard/card";
    }


}
