package com.example.crm.controller;

import com.example.crm.model.User;
import com.example.crm.security.LoginAttemptService;
import com.example.crm.service.AuditService;
import com.example.crm.service.CrmService;
import com.example.crm.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCrmController {

    private final CrmService crmService;
    private final UserService userService;
    private final AuditService auditService;
    private final LoginAttemptService loginAttemptService;

    public AdminCrmController(CrmService crmService,
                              UserService userService,
                              AuditService auditService,
                              LoginAttemptService loginAttemptService) {
        this.crmService = crmService;
        this.userService = userService;
        this.auditService = auditService;
        this.loginAttemptService = loginAttemptService;
    }

    @GetMapping("/customers")
    public String manageCustomers(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("customers", crmService.getAllCustomers());
        model.addAttribute("users", userService.getAllUsers());
        return "admin-customers";
    }

    @PostMapping("/customers/{id}/assign")
    public String reassignCustomer(@PathVariable Long id,
                                   @RequestParam Long agentId,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes redirectAttributes) {
        try {
            User agent = userService.findById(agentId);
            crmService.reassignCustomer(id, agent, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Customer reassigned to " + agent.getFullName() + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/customers";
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

    @GetMapping("/users")
    public String manageUsers(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("loginAttemptService", loginAttemptService);
        return "admin-users";
    }

    @PostMapping("/users/{id}/toggle-enabled")
    public String toggleUserEnabled(@PathVariable Long id,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserEnabled(id, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "User account status updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/unlock")
    public String unlockUser(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.unlockUser(id, userDetails.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "User account unlocked.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/audit-logs")
    public String auditLogs(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("logs", auditService.getRecentLogs());
        return "admin-audit-logs";
    }
}
