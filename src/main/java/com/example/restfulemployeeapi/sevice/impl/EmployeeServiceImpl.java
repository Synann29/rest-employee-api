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

@Service        // configure this class -> Service Bean
@RequiredArgsConstructor    // used to inject bean vai constructor-based
public class EmployeeServiceImpl implements EmployeeService {

    // inject vai constructor-based
    private final EmployeeRepository repository;    // EmployeeService can process unless inject EmployeeRepository
    private final EmployeeMapper mapper;    // inject EmployeeMapper bean


    @Override
    public List<EmployeeResponse> getAll() {
        List<Employee> employees = repository.findAll();
        return employees
                .stream()
                .map(mapper::toResponse)
                .toList();
    }


    @Override
    public List<EmployeeResponse> findEmployeesByName(String name) {

        List<Employee> employees = repository
                .findAllByNameContainingIgnoreCase(name);

        return employees.stream()
                .map(mapper::toResponse)
                .toList();
    }


    @Override
    public EmployeeResponse getEmployeeById(Integer id) {

        Employee foundEmployee = repository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employee has not been found"
                        )
                );

        return mapper.toResponse(foundEmployee);
    }

    @Override
    public EmployeeResponse createEmployee(CreateEmployeeRequest employeeRequest) {

        if(repository.existsByEmailIgnoreCase(employeeRequest.email())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already Exist"
            );
        }

        Employee employee = mapper.fromCreateEmployeeRequest(employeeRequest);
        employee.setIsActive(Boolean.TRUE);

        repository.save(employee);

        return mapper.toResponse(employee);
    }


    @Override
    public EmployeeResponse updateEmployeeId(Integer id, UpdateEmployeeRequest updateRequest) {

        Employee employee = repository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employee has not been found"
                        )
                );

        if (updateRequest.email() != null && repository.existsByEmailIgnoreCaseAndIdNot(updateRequest.email(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already exist"
            );
        }

        mapper.updateEntity(employee, updateRequest);

        Employee updatedEmployee = repository.save(employee);

        return mapper.toResponse(updatedEmployee);
    }


    @Override
    public void deleteEmployeeById(Integer id) {

        if(!repository.existsById(id)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Employee has not been found"
            );
        }

        repository.deleteById(id);
    }
}

// service can process unless inject repository bean
// service handle business-logic
// business logic can process unless have data that inject from repository

// employees in EmployeeRepository = field
// mark @Getter we can use getEmployees() in EmployeeService