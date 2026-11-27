package com.example.enrollment.service;

import com.example.enrollment.model.Course;
import com.example.enrollment.model.Enrollment;
import com.example.enrollment.model.Role;
import com.example.enrollment.model.User;
import com.example.enrollment.repository.CourseRepository;
import com.example.enrollment.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnrollmentService {

    public record CourseSummary(Course course, long enrolledCount, boolean enrolled) {
        public long availableSeats() {
            return Math.max(0, course.getCapacity() - enrolledCount);
        }
    }

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentService(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<CourseSummary> getCourseSummaries(User currentUser) {
        return courseRepository.findAll().stream()
                .map(course -> new CourseSummary(
                        course,
                        enrollmentRepository.countByCourse(course),
                        enrollmentRepository.existsByStudentAndCourse(currentUser, course)
                ))
                .toList();
    }

    public List<Enrollment> getStudentEnrollments(User student) {
        return enrollmentRepository.findByStudentOrderByEnrolledAtDesc(student);
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAllByOrderByEnrolledAtDesc();
    }

    @Transactional
    public Enrollment enrollStudent(User student, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found."));

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new IllegalStateException("You are already enrolled in " + course.getCode() + ".");
        }

        long currentCount = enrollmentRepository.countByCourse(course);
        if (currentCount >= course.getCapacity()) {
            throw new IllegalStateException("Course " + course.getCode() + " is already full.");
        }

        return enrollmentRepository.save(new Enrollment(student, course));
    }

    @Transactional
    public void dropEnrollment(User currentUser, Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found."));

        boolean isOwner = enrollment.getStudent().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isAdmin) {
            throw new SecurityException("You are not authorized to drop this enrollment.");
        }

        enrollmentRepository.delete(enrollment);
    }

    @Transactional
    public Course createCourse(Course course) {
        String normalizedCode = course.getCode().trim().toUpperCase();
        if (courseRepository.existsByCode(normalizedCode)) {
            throw new IllegalArgumentException("Course code '" + normalizedCode + "' already exists.");
        }
        course.setCode(normalizedCode);
        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found."));
        enrollmentRepository.deleteByCourse(course);
        courseRepository.delete(course);
    }
}
