package com.example.restfulemployeeapi.mapper;


import com.example.restfulemployeeapi.domain.Employee;
import com.example.restfulemployeeapi.dto.CreateEmployeeRequest;
import com.example.restfulemployeeapi.dto.EmployeeResponse;
import com.example.restfulemployeeapi.dto.UpdateEmployeeRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")  // registers as Mapper bean
public interface EmployeeMapper {

    // Map from Domain to DTO   ( submit as Domain )  ( return type as DTO )
    EmployeeResponse toResponse(Employee employee);

    // Map from DTO to Domain   (submit as DTO )  ( return type as Domain )
    Employee fromCreateEmployeeRequest(CreateEmployeeRequest createEmployeeRequest);
    // data that request to create employee -> map to domain -> store database

    @BeanMapping(
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
    )
    void updateEntity(
            @MappingTarget Employee employee,
            UpdateEmployeeRequest updateRequest);

}

// mapstruct = convert from ( entity(domain) -> dto ) and ( dto -> entity(domain) )
// dto = public & entity = private
