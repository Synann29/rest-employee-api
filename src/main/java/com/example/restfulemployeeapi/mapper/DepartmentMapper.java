package com.example.restfulemployeeapi.mapper;

import com.example.restfulemployeeapi.domain.Department;
import com.example.restfulemployeeapi.dto.department.CreateDepartmentRequest;
import com.example.restfulemployeeapi.dto.department.DepartmentResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    // map from Domain -> departmentResponse
    DepartmentResponse toResponse(Department department);

    // map from departmentResponse -> Domain
    Department fromCreateRequest(CreateDepartmentRequest departmentRequest);


}
