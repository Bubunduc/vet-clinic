package org.example.vetclinic.controller;
import org.example.vetclinic.service.PetService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@Controller
@RequestMapping("/pets")
public class PetController {


    private final PetService petService;
    public PetController(PetService petService) {

        this.petService = petService;
    }

    @GetMapping("/add")
    public String showAddForm() {
        return "pet_add";
    }

    @PostMapping("/add")
    public String addPet(@RequestParam("name") String name,
                         @RequestParam("file") MultipartFile file,
                         @AuthenticationPrincipal UserDetails userDetails) {
        petService.addPet(name, userDetails, file);
        return "redirect:/profile";
    }

    @PostMapping("/delete/{id}")
    public String deletePet(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        petService.deletePet(id, userDetails);
        return "redirect:/profile";
    }
}