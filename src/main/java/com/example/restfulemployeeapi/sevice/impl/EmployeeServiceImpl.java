package com.example.restfulemployeeapi.sevice.impl;

import com.example.restfulemployeeapi.domain.Department;
import com.example.restfulemployeeapi.domain.Employee;
import com.example.restfulemployeeapi.dto.employee.CreateEmployeeRequest;
import com.example.restfulemployeeapi.dto.employee.EmployeeResponse;
import com.example.restfulemployeeapi.dto.employee.TransferEmployeeRequest;
import com.example.restfulemployeeapi.dto.employee.UpdateEmployeeRequest;
import com.example.restfulemployeeapi.mapper.EmployeeMapper;
import com.example.restfulemployeeapi.repository.DepartmentRepository;
import com.example.restfulemployeeapi.repository.EmployeeRepository;
import com.example.restfulemployeeapi.sevice.EmployeeService;
import com.example.restfulemployeeapi.utils.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service        // tells Spring that this class is a service component.
@RequiredArgsConstructor    // automatically generates a constructor for all final fields
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> getAllWithPage(int page, int size) {  // Retrieve employees from the database with pagination.

        // Before retrieving data, we validate the pagination parameters.
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 0 or greater and size must be between 1 and 100."
            );
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Employee> employeePage = employeeRepository.findAll(pageable);

        return PageResponse.<EmployeeResponse>builder()
                .content(employeePage.getContent().stream().map(employeeMapper::toResponse).toList())
                .pageNumber((long) employeePage.getNumber())
                .size((long) employeePage.getSize())
                .totalElements(employeePage.getTotalElements())
                .totalPages((long) employeePage.getTotalPages())
                .build();
    }


    @Override
    @Transactional(readOnly = true)     // searches for an employee using the ID.
    public EmployeeResponse getEmployeeById(String id) {
        return employeeMapper.toResponse(getById(id));
    }


    // advanced search by keyword or email containing ignore case
    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findEmployeesByKeyword(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Keyword cannot be null and must not be blank."
            );
        }

        String trimmed = keyword.trim();

        return employeeRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(trimmed, trimmed)
                .stream()
                .map(employeeMapper::toResponse)
                .toList();
    }


    @Override
    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest employeeRequest) {

        Department existDepartment = departmentRepository
                .findById(employeeRequest.departmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department has not been found."
                ));

        if (employeeRepository.existsByEmailIgnoreCase(employeeRequest.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists."
            );
        }

        Employee emp = employeeMapper.fromCreateEmployeeRequest(employeeRequest);
        emp.setIsActive(Boolean.TRUE);
        emp.setDepartment(existDepartment);

        return employeeMapper.toResponse(employeeRepository.save(emp));
    }

    @Override
    @Transactional
    public List<EmployeeResponse> bulkCreate(List<CreateEmployeeRequest> createRequest) {

        if (createRequest == null || createRequest.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request list must not be empty."
            );
        }

        Set<String> emailsInRequest = new HashSet<>();
        List<Employee> employees = new ArrayList<>();

        for (CreateEmployeeRequest request : createRequest) {

            // same email twice inside the same request
            if (!emailsInRequest.add(request.email().toLowerCase())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Duplicate email in request: " + request.email()
                );
            }

            Department existDepartment = departmentRepository
                    .findById(request.departmentId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Department has not been found."
                    ));

            if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already exists: " + request.email()
                );
            }

            Employee emp = employeeMapper.fromCreateEmployeeRequest(request);
            emp.setIsActive(Boolean.TRUE);
            emp.setDepartment(existDepartment);

            employees.add(emp);
        }

        // save once, after every item passed the checks all or noting
        return employeeRepository.saveAll(employees)
                .stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployeeId(String id, UpdateEmployeeRequest updateRequest) {

        Employee employee = getById(id);

        // check the email only when the client sent one (PATCH = partial update)
        if (updateRequest.email() != null && employeeRepository.existsByEmailIgnoreCaseAndIdNot(
                updateRequest.email(),
                employee.getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists."
            );
        }

        employeeMapper.updateEntity(employee, updateRequest);

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }


    @Override
    @Transactional
    public void deleteEmployeeById(String id) {
        checkIdExists(id);
        employeeRepository.deleteById(id);
    }


    @Override
    @Transactional
    public void updateEmployeeStatus(String id, Boolean status) {

        Employee employee = getById(id);
        employee.setIsActive(status);

        employeeRepository.save(employee);
    }

    // Employee transfer
    @Override
    @Transactional
    public EmployeeResponse transferEmployee(String employeeId, TransferEmployeeRequest request) {

        Employee employee = getById(employeeId);

        // destination must exist ...
        Department destination = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Destination department has not been found."
                ));

        // ... and be active
        if (!Boolean.TRUE.equals(destination.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot transfer employee to an inactive department."
            );
        }

        // already in that department
        if (employee.getDepartment() != null && destination.getId().equals(employee.getDepartment().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Employee already belongs to this department."
            );
        }

        employee.setDepartment(destination);

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    // =============== Helper Methods ===============

    private Employee getById(String id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee has not been found."
                ));
    }

    private void checkIdExists(String id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Employee has not been found."
            );
        }
    }
}


// Pageable pageable = PageRequest.of(page, size);
// Pageable : An interface that describes pagination information.
// PageRequest : A class that implements Pageable.
// PageRequest.of(page, size) : Creates a pagination request.

// Page<Employee> employeePage = employeeRepository.findAll(pageable);
// findAll(pageable) retrieves employees according to pagination.
// Page<Employee> contains employee data and pagination information.

// getContent() retrieves the employee list from the current page.
// stream() allows us to process each employee.
// map() transforms each Employee entity into EmployeeResponse.
// toList() collects the transformed objects into a list.