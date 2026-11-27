package com.example.enrollment.controller;

import com.example.enrollment.model.Course;
import com.example.enrollment.model.User;
import com.example.enrollment.service.EnrollmentService;
import com.example.enrollment.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminCourseController {

    private final EnrollmentService enrollmentService;
    private final UserService userService;

    public AdminCourseController(EnrollmentService enrollmentService, UserService userService) {
        this.enrollmentService = enrollmentService;
        this.userService = userService;
    }

    @GetMapping("/courses")
    public String manageCourses(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("courses", enrollmentService.getCourseSummaries(currentUser));
        if (!model.containsAttribute("newCourse")) {
            model.addAttribute("newCourse", new Course());
        }
        return "admin-courses";
    }

    @PostMapping("/courses")
    public String createCourse(@Valid @ModelAttribute("newCourse") Course newCourse,
                               BindingResult bindingResult,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("courses", enrollmentService.getCourseSummaries(currentUser));
            return "admin-courses";
        }
        try {
            enrollmentService.createCourse(newCourse);
            redirectAttributes.addFlashAttribute("successMessage", "Course added successfully.");
            return "redirect:/admin/courses";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("courses", enrollmentService.getCourseSummaries(currentUser));
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin-courses";
        }
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            enrollmentService.deleteCourse(id);
            redirectAttributes.addFlashAttribute("successMessage", "Course deleted.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/courses";
    }

    @GetMapping("/enrollments")
    public String allEnrollments(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("enrollments", enrollmentService.getAllEnrollments());
        return "admin-enrollments";
    }

    @PostMapping("/enrollments/{id}/drop")
    public String adminDropEnrollment(@PathVariable Long id,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        try {
            enrollmentService.dropEnrollment(currentUser, id);
            redirectAttributes.addFlashAttribute("successMessage", "Enrollment removed.");
        } catch (IllegalArgumentException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/enrollments";
    }
}
