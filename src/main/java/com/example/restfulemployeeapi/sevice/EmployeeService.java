package com.example.restfulemployeeapi.sevice;

import com.example.restfulemployeeapi.dto.CreateEmployeeRequest;
import com.example.restfulemployeeapi.dto.EmployeeResponse;
import com.example.restfulemployeeapi.dto.UpdateEmployeeRequest;

import java.util.List;

public interface EmployeeService {

    // CRUD : Create , Read , Update , Delete

    // when call getAll() -> return List of EmployeeResponse (dto)
    List<EmployeeResponse> getAll();

    List<EmployeeResponse> findEmployeesByName(String name);

    EmployeeResponse getEmployeeById(Integer id);

    // to create employee -> client submit json data -> create dto(CreateEmployeeRequest) to handle data
    EmployeeResponse createEmployee(CreateEmployeeRequest employeeRequest);

    EmployeeResponse updateEmployeeId(Integer id, UpdateEmployeeRequest employeeRequest);

    void deleteEmployeeById(Integer id);


}

// service = write business logic
// EmployeeService = declare abstract method focus on CRUD operation
// we do not put @Service because we don't write business logic in this interface
