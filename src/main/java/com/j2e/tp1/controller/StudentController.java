package com.j2e.tp1.controller;

import com.j2e.tp1.dto.StudentDTO;
import com.j2e.tp1.entity.Student;
import com.j2e.tp1.exception.ResourceNotFoundException;
import com.j2e.tp1.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /**
     * GET /api/students
     * Supports optional pagination (?page=0&size=10) and search by name (?name=xxx).
     */
    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        // Pagination requested
        if (page != null && size != null) {
            Pageable pageable = PageRequest.of(page, size);
            Page<StudentDTO> result;
            if (name != null && !name.isBlank()) {
                result = studentRepository
                        .findByNameContainingIgnoreCase(name, pageable)
                        .map(StudentDTO::from);
            } else {
                result = studentRepository.findAll(pageable).map(StudentDTO::from);
            }
            return ResponseEntity.ok(result);
        }

        // Simple list with optional name filter
        if (name != null && !name.isBlank()) {
            List<StudentDTO> result = studentRepository.findByName(name)
                    .stream().map(StudentDTO::from).toList();
            return ResponseEntity.ok(result);
        }

        List<StudentDTO> result = studentRepository.findAll()
                .stream().map(StudentDTO::from).toList();
        return ResponseEntity.ok(result);
    }

    /**
     * POST /api/students
     * Creates a new student after validating the request body.
     */
    @PostMapping
    public ResponseEntity<StudentDTO> create(@Valid @RequestBody Student student) {
        Student saved = studentRepository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(StudentDTO.from(saved));
    }

    /**
     * GET /api/students/{id}
     * Returns a student by ID or 404 if not found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getById(@PathVariable Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        return ResponseEntity.ok(StudentDTO.from(student));
    }

    /**
     * PUT /api/students/{id}
     * Updates an existing student's name and email.
     */
    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> update(@PathVariable Long id,
                                             @Valid @RequestBody Student updated) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        student.setName(updated.getName());
        student.setEmail(updated.getEmail());
        Student saved = studentRepository.save(student);
        return ResponseEntity.ok(StudentDTO.from(saved));
    }

    /**
     * DELETE /api/students/{id}
     * Deletes a student by ID or 404 if not found.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        studentRepository.delete(student);
        return ResponseEntity.noContent().build();
    }
}
