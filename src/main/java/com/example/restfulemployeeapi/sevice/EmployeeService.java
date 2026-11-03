package com.example.restfulemployeeapi.sevice;

import com.example.restfulemployeeapi.dto.CreateEmployeeRequest;
import com.example.restfulemployeeapi.dto.EmployeeResponse;
import com.example.restfulemployeeapi.dto.UpdateEmployeeRequest;

import java.util.List;

public interface EmployeeService {

    // CRUD : Create , Read , Update , Delete

    List<EmployeeResponse> getAll();

    List<EmployeeResponse> searchEmployeesByName(String name);

    EmployeeResponse getEmployeeById(Integer id);

    EmployeeResponse createEmployee(CreateEmployeeRequest employeeRequest);

    EmployeeResponse updateEmployeeId(Integer id, UpdateEmployeeRequest employeeRequest);

    void deleteEmployeeById(Integer id);

}
