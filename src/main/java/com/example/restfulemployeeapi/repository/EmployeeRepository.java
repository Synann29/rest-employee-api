package com.example.restfulemployeeapi.repository;

import com.example.restfulemployeeapi.domain.Employee;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository
    extends JpaRepository<Employee, Integer> {

    // for creating employee
    boolean existsByEmailIgnoreCase(String email);

    List<Employee> findAllByNameContainingIgnoreCase(String name);

    // for updating employee
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Integer id);
}

// repository used to interact with database