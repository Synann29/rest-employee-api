package com.example.restfulemployeeapi.dto.employee;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateEmployeeRequest(

        // data must submit(json) to create employee

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @Positive(message = "Salary must be greater than 0")
        @NotNull(message = "Salary is required")
        String salary,

        @NotNull(message = "Hired date is required")
        @PastOrPresent
        LocalDate hireDate,

        @NotBlank(message = "Department is required")
        String departmentId

) {
}

// all data can submit must follow the constraint that was set
