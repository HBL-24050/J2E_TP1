package com.j2e.tp1.dto;

import com.j2e.tp1.entity.Student;

public class StudentDTO {

    private Long id;
    private String name;
    private String email;
    private int courseCount;

    public StudentDTO() {}

    public StudentDTO(Long id, String name, String email, int courseCount) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.courseCount = courseCount;
    }

    /**
     * Factory method to convert a Student entity into a StudentDTO.
     */
    public static StudentDTO from(Student student) {
        return new StudentDTO(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getCourses() != null ? student.getCourses().size() : 0
        );
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getCourseCount() { return courseCount; }
    public void setCourseCount(int courseCount) { this.courseCount = courseCount; }
}
