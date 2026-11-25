package com.example.restfulemployeeapi.controller;

import com.example.restfulemployeeapi.dto.employee.CreateEmployeeRequest;
import com.example.restfulemployeeapi.dto.employee.EmployeeResponse;
import com.example.restfulemployeeapi.dto.employee.TransferEmployeeRequest;
import com.example.restfulemployeeapi.dto.employee.UpdateEmployeeRequest;
import com.example.restfulemployeeapi.sevice.EmployeeService;
import com.example.restfulemployeeapi.utils.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController     // Makes this class a REST API controller. It returns data, usually JSON.
@RequestMapping("/api/v1/employees")    // Defines the base URL for all employee endpoints in this controller.
@RequiredArgsConstructor    // Lombok generates a constructor for final fields.
public class EmployeeController {

    private final EmployeeService employeeService;  // Injects the service layer into the controller.

    // GET /api/v1/employees
    @GetMapping
    public PageResponse<EmployeeResponse> getAllEmployees(  // Get all employees with pagination
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size
    ) {
        return employeeService.getAllWithPage(page, size);
    }


    // GET /api/v1/employees/{id}
    @GetMapping("/{id}")
    public EmployeeResponse getEmployeeById(    // Get employee by ID
            @PathVariable String id)
    {
        return employeeService.getEmployeeById(id);
    }

    // GET /api/v1/employees/search?keyword={keyword}
    @GetMapping("/search")
    public List<EmployeeResponse> findEmployeeByKeyword(    // Search employees by name or email
            @RequestParam String keyword
    ) {
        return employeeService.findEmployeesByKeyword(keyword);
    }


    // POST /api/v1/employees
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(     // Create one employee
            @Valid @RequestBody CreateEmployeeRequest createRequest
    ) {
        return employeeService.createEmployee(createRequest);
    }


    // POST /api/v1/employees/bulkCreate
    @PostMapping("/bulkCreate")
    @ResponseStatus(HttpStatus.CREATED)
    public List<EmployeeResponse> bulkCreate(     // Create multiple employees (List)
            @Valid @RequestBody List<CreateEmployeeRequest> createRequest
    ) {
        return employeeService.bulkCreate(createRequest);
    }


    // PATCH /api/v1/employees/{id}
    @PatchMapping("/{id}")
    public EmployeeResponse updateEmployee(     // Update employee information
            @PathVariable String id,
            @Valid @RequestBody UpdateEmployeeRequest updateRequest
    ) {
        return employeeService.updateEmployeeId(id, updateRequest);
    }

    // PUT /api/v1/employees/{id}?isActive=true
    @PutMapping("/{id}")
    public void updateEmployeeStatus(       // Update employee status
            @PathVariable String id,
            @RequestParam Boolean isActive)
    {
        employeeService.updateEmployeeStatus(id, isActive);
    }


    // DELETE /api/v1/employees/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployeeById(     // Delete employee
            @PathVariable String id)
    {
        employeeService.deleteEmployeeById(id);
    }


    // PATCH /api/v1/employees/{employeeId}/transfer
    @PatchMapping("{id}/transfer")
    public EmployeeResponse transferEmployee(       // Transfer employee to another department
            @PathVariable String id,
            @Valid @RequestBody TransferEmployeeRequest request
    ) {
        return employeeService.transferEmployee(id, request);
    }

}


// @PathVariable : gets the ID from the URL path. ( /employees/{1} )
// @RequestParam : gets filter parameters from the URL. ( /employees?page=0&size=8 )
// @RequestBody : gets JSON request from URL , converts JSON into a Java DTO.
// @Valid : triggers validation.
