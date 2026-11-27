package com.example.enrollment.repository;

import com.example.enrollment.model.Course;
import com.example.enrollment.model.Enrollment;
import com.example.enrollment.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudentOrderByEnrolledAtDesc(User student);
    List<Enrollment> findAllByOrderByEnrolledAtDesc();
    boolean existsByStudentAndCourse(User student, Course course);
    Optional<Enrollment> findByStudentAndCourse(User student, Course course);
    long countByCourse(Course course);
    void deleteByCourse(Course course);
}
