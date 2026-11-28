package com.example.crm.controller;

import com.example.crm.model.User;
import com.example.crm.service.CrmService;
import com.example.crm.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCrmController {

    private final CrmService crmService;
    private final UserService userService;

    public AdminCrmController(CrmService crmService, UserService userService) {
        this.crmService = crmService;
        this.userService = userService;
    }

    @GetMapping("/customers")
    public String manageCustomers(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("customers", crmService.getAllCustomers());
        return "admin-customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            crmService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer and associated interactions deleted.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/customers";
    }

    @GetMapping("/interactions")
    public String allInteractions(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("interactions", crmService.getAllInteractions());
        return "admin-interactions";
    }
}
