package com.example.enrollment;

import com.example.enrollment.model.Course;
import com.example.enrollment.model.User;
import com.example.enrollment.repository.CourseRepository;
import com.example.enrollment.repository.EnrollmentRepository;
import com.example.enrollment.repository.UserRepository;
import com.example.enrollment.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentEnrollmentApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private EnrollmentService enrollmentService;

    @Test
    void seededDataExists() {
        assertThat(userRepository.existsByUsername("admin")).isTrue();
        assertThat(userRepository.existsByUsername("student")).isTrue();
        assertThat(courseRepository.count()).isGreaterThanOrEqualTo(4);
    }

    @Test
    void unauthenticatedUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/admin/courses"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "student", roles = "STUDENT")
    void studentCanAccessCoursesButForbiddenFromAdmin() throws Exception {
        mockMvc.perform(get("/courses"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/admin/courses"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanAccessAdminCoursesAndCreateCourse() throws Exception {
        mockMvc.perform(get("/admin/courses"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/admin/courses")
                        .with(csrf())
                        .param("code", "NET401")
                        .param("title", "Computer Networks")
                        .param("instructor", "Dr. Vint Cerf")
                        .param("credits", "3")
                        .param("capacity", "20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/courses"));

        assertThat(courseRepository.existsByCode("NET401")).isTrue();
    }

    @Test
    void studentCanEnrollAndDropCourse() {
        User student = userRepository.findByUsername("student").orElseThrow();
        Course course = courseRepository.findByCode("CS101").orElseThrow();

        var enrollment = enrollmentService.enrollStudent(student, course.getId());
        assertThat(enrollmentRepository.existsByStudentAndCourse(student, course)).isTrue();

        assertThatThrownBy(() -> enrollmentService.enrollStudent(student, course.getId()))
                .isInstanceOf(IllegalStateException.class);

        enrollmentService.dropEnrollment(student, enrollment.getId());
        assertThat(enrollmentRepository.existsByStudentAndCourse(student, course)).isFalse();
    }
}
