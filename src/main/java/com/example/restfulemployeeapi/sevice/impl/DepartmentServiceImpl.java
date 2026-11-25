package com.example.restfulemployeeapi.sevice.impl;

import com.example.restfulemployeeapi.domain.Department;
import com.example.restfulemployeeapi.domain.Employee;
import com.example.restfulemployeeapi.dto.department.CreateDepartmentRequest;
import com.example.restfulemployeeapi.dto.department.DepartmentResponse;
import com.example.restfulemployeeapi.dto.department.DepartmentStatisticsResponse;
import com.example.restfulemployeeapi.dto.employee.EmployeeResponse;
import com.example.restfulemployeeapi.mapper.DepartmentMapper;
import com.example.restfulemployeeapi.mapper.EmployeeMapper;
import com.example.restfulemployeeapi.repository.DepartmentRepository;
import com.example.restfulemployeeapi.repository.EmployeeRepository;
import com.example.restfulemployeeapi.repository.EmployeeStatisticsView;
import com.example.restfulemployeeapi.sevice.DepartmentService;
import com.example.restfulemployeeapi.utils.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;
    private final EmployeeRepository  employeeRepository;

    @Override
    public List<DepartmentResponse> getAllDepartment() {
        return departmentRepository.findAll()
                .stream()
                .map(departmentMapper::toResponse)  //map from domain -> departmentResponse (DTO)
                .toList();
    }


    @Override
    public DepartmentResponse createDepartment(CreateDepartmentRequest departmentRequest) {

        // DTO (request) -> Domain
        Department department = departmentMapper.fromCreateRequest(departmentRequest);
        department.setIsActive(Boolean.TRUE);

        departmentRepository.save(department);  // save department to repo

        // Domain -> DTO (response)
        return departmentMapper.toResponse(department);
    }


    @Transactional
    @Override
    public void updateStatusById(String id, Boolean isActive) {

        // check in repo id of department exist or not
        Department department = departmentRepository.findById(id)
                .orElseThrow(   // findById() return as optional -> throw responseStatus
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department has not been found."
                        )
                );
        department.setIsActive(Boolean.FALSE);
        department.getEmployees()  // getEmployee to setIsActive to false as department
                .forEach(
                        employee -> employee.setIsActive(Boolean.FALSE)
        );

        departmentRepository.save(department);
    }


    @Override
    public PageResponse<EmployeeResponse> getDepartmentEmployees(String departmentId, int page, int size, String sortBy, String direction) {

        getDepartmentById(departmentId); // Return 404 for an unknown department.
        validatePage(page, size);

        Set<String> allowedSortFields = Set.of("id", "name", "email", "salary", "hireDate", "isActive");
        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sortBy field.");
        }
        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction == null ? "asc" : direction);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc.");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        Page<Employee> employeePage = employeeRepository.findAllByDepartment_Id(departmentId, pageable);

        return PageResponse.<EmployeeResponse>builder()
                .content(employeePage.getContent().stream().map(employeeMapper::toResponse).toList())
                .pageNumber((long) employeePage.getNumber())
                .size((long) employeePage.getSize())
                .totalElements(employeePage.getTotalElements())
                .totalPages((long) employeePage.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentStatisticsResponse getDepartmentStatistics(String departmentId) {

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Department has not been found.")
                );

        EmployeeStatisticsView stats = employeeRepository.getStatisticsByDepartmentId(departmentId);

        BigDecimal averageSalary = stats.getAverageSalary() == null
                ? BigDecimal.ZERO.setScale(2)
                : BigDecimal.valueOf(stats.getAverageSalary()).setScale(2, RoundingMode.HALF_UP);

        return new DepartmentStatisticsResponse(
                department.getId(),
                department.getName(),
                stats.getTotalEmployees(),
                stats.getActiveEmployees(),
                averageSalary
        );
    }


//    ========== Reusable Methods ===========

    private Department getDepartmentById(String id) {
        return departmentRepository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Department has not been found."));
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 0 or greater and size must be between 1 and 100.");
        }
    }


}


// domain -> database
// database -> departmentResponse