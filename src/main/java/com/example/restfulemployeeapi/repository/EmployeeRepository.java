package com.example.restfulemployeeapi.repository;

import com.example.restfulemployeeapi.domain.Employee;
import lombok.Getter;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
@Getter
public class EmployeeRepository {

    private final List<Employee> employees;

    public EmployeeRepository() {
        employees = new ArrayList<>();

        Employee emp1 = new Employee();
        emp1.setId(1);
        emp1.setName("Hope");
        emp1.setEmail("Hope@gmail.com");
        emp1.setSalary(BigDecimal.valueOf(1500.00));
        emp1.setHireDate(
                LocalDate.of(2025, 10, 30)
        );
        emp1.setIsActive(true);

        Employee emp2 = new Employee();
        emp2.setId(2);
        emp2.setName("Jack");
        emp2.setEmail("jack@gmail.com");
        emp2.setSalary(BigDecimal.valueOf(1200.00));
        emp2.setHireDate(
                LocalDate.of(2025, 10, 30)
        );
        emp2.setIsActive(true);

        employees.add(emp1);
        employees.add(emp2);
    }


}


// EmployeeRepository = use to mock up data
