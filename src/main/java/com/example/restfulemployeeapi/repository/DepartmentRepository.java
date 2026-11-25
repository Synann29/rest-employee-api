package com.example.restfulemployeeapi.repository;

import com.example.restfulemployeeapi.domain.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository
        extends JpaRepository <Department, String> {
}
