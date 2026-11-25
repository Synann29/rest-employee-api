package com.example.restfulemployeeapi.dto.employee;

import jakarta.validation.constraints.NotBlank;

public record TransferEmployeeRequest(

        @NotBlank(message = "Destination department ID is required")
        String departmentId
) {
}
