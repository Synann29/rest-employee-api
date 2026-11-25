package com.example.restfulemployeeapi.sevice;

import com.example.restfulemployeeapi.domain.Department;
import com.example.restfulemployeeapi.dto.department.CreateDepartmentRequest;
import com.example.restfulemployeeapi.dto.department.DepartmentResponse;
import com.example.restfulemployeeapi.dto.department.DepartmentStatisticsResponse;
import com.example.restfulemployeeapi.dto.employee.EmployeeResponse;
import com.example.restfulemployeeapi.utils.PageResponse;

import java.util.List;

public interface DepartmentService {

    // get all department from repo -> client as domain
    List<DepartmentResponse> getAllDepartment();

    // create department from client request , save to repo , sent back to client
    DepartmentResponse createDepartment(CreateDepartmentRequest departmentRequest);

    void updateStatusById(String id, Boolean isActive);

    PageResponse<EmployeeResponse> getDepartmentEmployees(String departmentId, int page, int size, String sortBy, String direction);

    DepartmentStatisticsResponse getDepartmentStatistics(String departmentId);
}

