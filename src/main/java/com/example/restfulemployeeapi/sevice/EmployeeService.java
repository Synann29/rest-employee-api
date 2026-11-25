package com.example.restfulemployeeapi.sevice;

import com.example.restfulemployeeapi.dto.employee.CreateEmployeeRequest;
import com.example.restfulemployeeapi.dto.employee.EmployeeResponse;
import com.example.restfulemployeeapi.dto.employee.TransferEmployeeRequest;
import com.example.restfulemployeeapi.dto.employee.UpdateEmployeeRequest;
import com.example.restfulemployeeapi.utils.PageResponse;

import java.util.List;

public interface EmployeeService {

    PageResponse<EmployeeResponse> getAllWithPage(int page, int size);

    EmployeeResponse getEmployeeById(String id);

    List<EmployeeResponse> findEmployeesByKeyword(String keyword);

    EmployeeResponse createEmployee(CreateEmployeeRequest employeeRequest);

    List<EmployeeResponse> bulkCreate(List<CreateEmployeeRequest> createRequest);

    EmployeeResponse updateEmployeeId(String id, UpdateEmployeeRequest updateRequest);

    void deleteEmployeeById(String id);

    void updateEmployeeStatus(String id, Boolean status);

    EmployeeResponse transferEmployee(String employeeId, TransferEmployeeRequest request);
}