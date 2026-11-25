package com.example.restfulemployeeapi.repository;

import com.example.restfulemployeeapi.domain.Employee;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository
    extends JpaRepository<Employee, String> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, String id);

    List<Employee> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String nameKeyword, String emailKeyword);

    List<Employee> id(String id);

    // Department employees with pagination + sorting
    Page<Employee> findAllByDepartment_Id(String departmentId, Pageable pageable);

    // Department statistics, calculated in the database
    @Query("""
            select count(e)                                         as totalEmployees,
                   count(case when e.isActive = true then e.id end) as activeEmployees,
                   avg(e.salary)                                    as averageSalary
            from Employee e
            where e.department.id = :departmentId
            """)
    EmployeeStatisticsView getStatisticsByDepartmentId(@Param("departmentId") String departmentId);

}



// repository used to interact with database