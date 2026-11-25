package com.example.restfulemployeeapi.repository;

public interface EmployeeStatisticsView {

    Long getTotalEmployees();

    Long getActiveEmployees();

    Double getAverageSalary();
}

