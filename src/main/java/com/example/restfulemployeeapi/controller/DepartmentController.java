package com.example.restfulemployeeapi.controller;

import com.example.restfulemployeeapi.dto.department.CreateDepartmentRequest;
import com.example.restfulemployeeapi.dto.department.DepartmentResponse;
import com.example.restfulemployeeapi.dto.department.DepartmentStatisticsResponse;
import com.example.restfulemployeeapi.dto.employee.EmployeeResponse;
import com.example.restfulemployeeapi.sevice.DepartmentService;
import com.example.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping ("/api/v1/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    // GET /api/v1/departments
    @GetMapping
    public List<DepartmentResponse> getAll(){
        return departmentService.getAllDepartment();
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse createDepartment(
            @Valid @RequestBody CreateDepartmentRequest departmentRequest
    ){
        return departmentService.createDepartment(departmentRequest);
    }


    @PutMapping("/{id}/status")
    public void updateDepartmentStatus(
            @PathVariable String id,
            @RequestParam Boolean isActive
    ) {
        departmentService.updateStatusById(id, isActive);
    }

    // GET /api/v1/departments/{departmentId}/employees?page=0&size=10&sortBy=name&direction=asc
    @GetMapping("/{departmentId}/employees")
    public PageResponse<EmployeeResponse> getDepartmentEmployees(
            @PathVariable String departmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return departmentService.getDepartmentEmployees(departmentId, page, size, sortBy, direction);
    }


    // GET /api/v1/departments/{departmentId}/statistics
    @GetMapping("/{departmentId}/statistics")
    public DepartmentStatisticsResponse getDepartmentStatistics(
            @PathVariable String departmentId
    ) {
        return departmentService.getDepartmentStatistics(departmentId);
    }

}

// controller need to inject bean form Service

// handle http request from client -> repo
// handle http response from repo -> client