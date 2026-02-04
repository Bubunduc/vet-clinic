package org.example.vetclinic.controller;

import org.example.vetclinic.model.Role;
import org.example.vetclinic.model.User;
import org.example.vetclinic.repository.RoleRepository;
import org.example.vetclinic.repository.UserRepository;
import org.example.vetclinic.service.AdminService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;
    private final AdminService adminService;

    public AdminController(UserRepository userRepository,
                          RoleRepository roleRepository,
                           AdminService adminService) {

        this.userRepository = userRepository;

        this.roleRepository = roleRepository;
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public String adminPanel(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("roles", roleRepository.findAll());
        return "admin/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/add")
    public String addUser(@RequestParam String email,
                          @RequestParam String password,
                          @RequestParam Long roleId,
                          @RequestParam String firstName,
                          @RequestParam String lastName,
                          @RequestParam String middleName) {

        if (adminService.register(email, password, roleId, firstName, lastName, middleName)){

            return "redirect:/admin/users";
        }
        else {

            return "redirect:/admin/users";
        }
    }

}

