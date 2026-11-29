package com.example.crm.controller;

import com.example.crm.model.*;
import com.example.crm.service.CrmService;
import com.example.crm.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
        model.addAttribute("inactiveCount", crmService.countByStatus(CustomerStatus.INACTIVE));
        model.addAttribute("myCustomers", crmService.getCustomersForAgent(currentUser));
        model.addAttribute("recentInteractions", crmService.getAllInteractions().stream().limit(5).toList());
        return "dashboard";
    }

    @GetMapping("/customers")
    public String listCustomers(@RequestParam(required = false) String q,
                                @RequestParam(required = false) CustomerStatus status,
                                @AuthenticationPrincipal UserDetails userDetails,
                                Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("customers", crmService.searchCustomers(q, status));
        model.addAttribute("searchQuery", q == null ? "" : q);
        model.addAttribute("selectedStatus", status);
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
            model.addAttribute("searchQuery", "");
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
            model.addAttribute("searchQuery", "");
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

    @GetMapping("/customers/{id}/edit")
    public String editCustomerForm(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        Customer customer = crmService.getCustomerById(id);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("customer", customer);
        model.addAttribute("statuses", CustomerStatus.values());
        return "customer-edit";
    }

    @PostMapping("/customers/{id}/edit")
    public String editCustomerSubmit(@PathVariable Long id,
                                     @Valid @ModelAttribute("customer") Customer customerForm,
                                     BindingResult bindingResult,
                                     @AuthenticationPrincipal UserDetails userDetails,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        if (bindingResult.hasErrors()) {
            customerForm.setId(id);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("statuses", CustomerStatus.values());
            return "customer-edit";
        }
        try {
            crmService.updateCustomer(id, customerForm, currentUser.getUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Customer details updated.");
            return "redirect:/customers/" + id;
        } catch (IllegalArgumentException ex) {
            customerForm.setId(id);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("statuses", CustomerStatus.values());
            model.addAttribute("errorMessage", ex.getMessage());
            return "customer-edit";
        }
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

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        if (!model.containsAttribute("passwordForm")) {
            model.addAttribute("passwordForm", new PasswordChangeForm());
        }
        return "profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordChangeForm passwordForm,
                                 BindingResult bindingResult,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            return "profile";
        }
        try {
            userService.changePassword(currentUser, passwordForm.getCurrentPassword(), passwordForm.getNewPassword());
            redirectAttributes.addFlashAttribute("successMessage", "Password updated successfully.");
            return "redirect:/profile";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("errorMessage", ex.getMessage());
            return "profile";
        }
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

    public static class PasswordChangeForm {
        @NotBlank(message = "Current password is required")
        private String currentPassword;

        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 100, message = "Password must be at least 8 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^()_+=-]).+$",
                message = "Password must include uppercase, lowercase, a digit, and a special character"
        )
        private String newPassword;

        public String getCurrentPassword() {
            return currentPassword;
        }

        public void setCurrentPassword(String currentPassword) {
            this.currentPassword = currentPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}
