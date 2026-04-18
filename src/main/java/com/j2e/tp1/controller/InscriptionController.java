package com.j2e.tp1.controller;

import com.j2e.tp1.entity.Course;
import com.j2e.tp1.entity.Student;
import com.j2e.tp1.exception.ResourceNotFoundException;
import com.j2e.tp1.repository.CourseRepository;
import com.j2e.tp1.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bonus — Many-to-Many Inscription endpoints.
 * Manages enrolment of students in courses.
 */
@RestController
@RequestMapping("/api/students/{studentId}/courses")
public class InscriptionController {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public InscriptionController(StudentRepository studentRepository,
                                 CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    /**
     * GET /api/students/{studentId}/courses
     * List all courses a student is enrolled in.
     */
    @GetMapping
    public ResponseEntity<List<Course>> getCourses(@PathVariable Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        return ResponseEntity.ok(student.getCourses());
    }

    /**
     * POST /api/students/{studentId}/courses/{courseId}
     * Enroll a student in a course.
     */
    @PostMapping("/{courseId}")
    public ResponseEntity<String> enroll(@PathVariable Long studentId,
                                         @PathVariable Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));

        if (!student.getCourses().contains(course)) {
            student.getCourses().add(course);
            studentRepository.save(student);
        }
        return ResponseEntity.ok("Student enrolled in course successfully.");
    }

    /**
     * DELETE /api/students/{studentId}/courses/{courseId}
     * Unenroll a student from a course.
     */
    @DeleteMapping("/{courseId}")
    public ResponseEntity<String> unenroll(@PathVariable Long studentId,
                                           @PathVariable Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));

        student.getCourses().remove(course);
        studentRepository.save(student);
        return ResponseEntity.ok("Student unenrolled from course successfully.");
    }
}
