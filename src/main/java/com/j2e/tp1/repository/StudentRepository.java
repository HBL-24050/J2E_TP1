package com.j2e.tp1.repository;

import com.j2e.tp1.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    List<Student> findByName(String name);

    Page<Student> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
