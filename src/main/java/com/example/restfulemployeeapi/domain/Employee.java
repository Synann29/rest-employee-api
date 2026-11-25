package com.example.restfulemployeeapi.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter     // get data from each fields
@Setter     // set data to each fields
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(
            nullable = false
    )
    private String name;

    @Column(
            nullable = false,
            unique = true
    )
    private String email;

    @Column(
            nullable = false,
            check = @CheckConstraint(
                    constraint = "salary > 0"
            ),
            precision = 10,
            scale = 2
    )
    private BigDecimal salary;

    private LocalDate hireDate;

    private Boolean isActive;

    private Boolean status;

    @ManyToOne
    @JoinColumn(
            name = "department_id",
            referencedColumnName = "id"
    )
    private Department department;

}

// domain = java object = used to defined fields of employee


// @JoinColumn (name = "...")   ->      put in @ManyToOne
//



