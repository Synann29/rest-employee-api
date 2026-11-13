package com.example.restfulemployeeapi.controller;

import com.example.restfulemployeeapi.dto.CreateEmployeeRequest;
import com.example.restfulemployeeapi.dto.EmployeeResponse;
import com.example.restfulemployeeapi.dto.UpdateEmployeeRequest;
import com.example.restfulemployeeapi.sevice.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService service;

    @GetMapping
    public List<EmployeeResponse> getAllEmployees() {
        return service.

                getAll();
    }

    @GetMapping("/search")
    public List<EmployeeResponse> searchEmployeesByName(
            @RequestParam String name
    ) {
        return service.findEmployeesByName(name);
    }


    @GetMapping("/{id}")
    public EmployeeResponse getEmployeeById(
            @PathVariable Integer id)
    {
        return service.getEmployeeById(id);
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(
            @Valid @RequestBody CreateEmployeeRequest createRequest
    ) {
        return service.createEmployee(createRequest);
    }


    @PatchMapping("/{id}")
    public EmployeeResponse updateEmployee(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateEmployeeRequest updateRequest
    ) {
        return service.updateEmployeeId(id, updateRequest);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployeeById(
            @PathVariable Integer id)
    {
        service.deleteEmployeeById(id);
    }

}

