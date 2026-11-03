package com.example.restfulemployeeapi.sevice.impl;

import com.example.restfulemployeeapi.domain.Employee;
import com.example.restfulemployeeapi.dto.CreateEmployeeRequest;
import com.example.restfulemployeeapi.dto.EmployeeResponse;
import com.example.restfulemployeeapi.dto.UpdateEmployeeRequest;
import com.example.restfulemployeeapi.mapper.EmployeeMapper;
import com.example.restfulemployeeapi.repository.EmployeeRepository;
import com.example.restfulemployeeapi.sevice.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper employeeMapper;

    private static int nextId = 3;

    @Override
    public List<EmployeeResponse> getAll() {
        return repository.getEmployees()
                .stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    public List<EmployeeResponse> searchEmployeesByName(String name) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name search value is required");
        }

        String searchTerm = name.trim();
        return repository.getEmployees()
                .stream()
                .filter(employee -> employee.getName().toLowerCase().contains(searchTerm.toLowerCase()))
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Override
    public EmployeeResponse getEmployeeById(Integer id) {
        return repository.getEmployees()
                .stream()
                .filter(emp -> emp.getId().equals(id))
                .findFirst()
                .map(employeeMapper::toResponse)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employee with id: %d not found".formatted(id)
                        )
                );
    }

    @Override
    public EmployeeResponse createEmployee(CreateEmployeeRequest employeeRequest) {

        if (checkIfEmailExists(employeeRequest.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        Employee employee = employeeMapper.fromCreateEmployeeRequest(employeeRequest);
        employee.setId(nextId++);
        employee.setIsActive(Boolean.TRUE);

        repository.getEmployees().add(employee);

        return employeeMapper.toResponse(employee);
    }

    @Override
    public EmployeeResponse updateEmployeeId(Integer id, UpdateEmployeeRequest employeeRequest) {
        Employee existingEmployee = repository.getEmployees()
                .stream()
                .filter(emp -> emp.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee with id: %d not found".formatted(id)
                ));

        if (employeeRequest.email() != null && !employeeRequest.email().equals(existingEmployee.getEmail())
                && checkIfEmailExists(employeeRequest.email(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        if (employeeRequest.name() != null) {
            existingEmployee.setName(employeeRequest.name());
        }
        if (employeeRequest.email() != null) {
            existingEmployee.setEmail(employeeRequest.email());
        }
        if (employeeRequest.salary() != null) {
            existingEmployee.setSalary(new BigDecimal(employeeRequest.salary()));
        }
        if (employeeRequest.hireDate() != null) {
            existingEmployee.setHireDate(employeeRequest.hireDate());
        }

        return employeeMapper.toResponse(existingEmployee);
    }

    @Override
    public void deleteEmployeeById(Integer id) {
        Employee employee = repository.getEmployees()
                .stream()
                .filter(emp -> emp.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Employee with id: %d not found".formatted(id)
                ));

        repository.getEmployees().remove(employee);
    }

    private boolean checkIfEmailExists(String email) {
        return repository.getEmployees()
                .stream()
                .anyMatch(emp -> emp.getEmail().equalsIgnoreCase(email));
    }

    private boolean checkIfEmailExists(String email, Integer excludedEmployeeId) {
        return repository.getEmployees()
                .stream()
                .anyMatch(emp -> !emp.getId().equals(excludedEmployeeId)
                        && emp.getEmail().equalsIgnoreCase(email));
    }
}
