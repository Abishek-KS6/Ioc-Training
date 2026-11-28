package com.example.crm.controller;

import com.example.crm.model.*;
import com.example.crm.service.CrmService;
import com.example.crm.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasAnyRole('ADMIN', 'AGENT')")
public class CrmController {

    private final CrmService crmService;
    private final UserService userService;

    public CrmController(CrmService crmService, UserService userService) {
        this.crmService = crmService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("totalCustomers", crmService.getAllCustomers().size());
        model.addAttribute("activeCount", crmService.countByStatus(CustomerStatus.ACTIVE));
        model.addAttribute("leadCount", crmService.countByStatus(CustomerStatus.LEAD));
        model.addAttribute("prospectCount", crmService.countByStatus(CustomerStatus.PROSPECT));
        model.addAttribute("recentInteractions", crmService.getAllInteractions().stream().limit(5).toList());
        return "dashboard";
    }

    @GetMapping("/customers")
    public String listCustomers(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("customers", crmService.getAllCustomers());
        model.addAttribute("statuses", CustomerStatus.values());
        if (!model.containsAttribute("newCustomer")) {
            model.addAttribute("newCustomer", new Customer());
        }
        return "customers";
    }

    @PostMapping("/customers")
    public String createCustomer(@Valid @ModelAttribute("newCustomer") Customer newCustomer,
                                 BindingResult bindingResult,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("customers", crmService.getAllCustomers());
            model.addAttribute("statuses", CustomerStatus.values());
            return "customers";
        }
        try {
            crmService.createCustomer(newCustomer, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Customer added successfully.");
            return "redirect:/customers";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("customers", crmService.getAllCustomers());
            model.addAttribute("statuses", CustomerStatus.values());
            model.addAttribute("errorMessage", ex.getMessage());
            return "customers";
        }
    }

    @GetMapping("/customers/{id}")
    public String customerDetail(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        Customer customer = crmService.getCustomerById(id);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("customer", customer);
        model.addAttribute("statuses", CustomerStatus.values());
        model.addAttribute("interactions", crmService.getInteractionsForCustomer(customer));
        model.addAttribute("interactionTypes", InteractionType.values());
        if (!model.containsAttribute("interactionForm")) {
            model.addAttribute("interactionForm", new InteractionForm());
        }
        return "customer-detail";
    }

    @PostMapping("/customers/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam CustomerStatus status,
                               RedirectAttributes redirectAttributes) {
        crmService.updateCustomerStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Customer status updated to " + status + ".");
        return "redirect:/customers/" + id;
    }

    @PostMapping("/customers/{id}/interactions")
    public String logInteraction(@PathVariable Long id,
                                 @Valid @ModelAttribute("interactionForm") InteractionForm form,
                                 BindingResult bindingResult,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter valid interaction notes.");
            return "redirect:/customers/" + id;
        }
        User currentUser = userService.findByUsername(userDetails.getUsername());
        crmService.logInteraction(id, currentUser, form.getType(), form.getNotes());
        redirectAttributes.addFlashAttribute("successMessage", "Interaction logged.");
        return "redirect:/customers/" + id;
    }

    public static class InteractionForm {
        private InteractionType type = InteractionType.NOTE;

        @NotBlank(message = "Notes are required")
        @Size(max = 1000)
        private String notes;

        public InteractionType getType() {
            return type;
        }

        public void setType(InteractionType type) {
            this.type = type;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
}
