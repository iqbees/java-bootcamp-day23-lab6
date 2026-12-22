package com.example.employeemanagementsystem.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class Employee {

    @NotEmpty(message = "ID should be not empty")
    @Size(min = 3, message = "ID size must be more than 2 characters")
    private String id;

    @NotEmpty(message = "Name should be not empty")
    @Size(min = 5, message = "Name size must be more than 4 characters")
    @Pattern(regexp = "^[a-zA-Z]+$", message = "Name must contain only characters (no numbers)")
    private String name;

    @Email
    private String email;

    @Pattern(regexp = "^05\\d{8}$", message = "Phone number must start with '05' and exactly 10 digits")
    private String phoneNumber;

    // we don't need to add @Positive here, because the minimum value is 25, so it will be positive all the time
    @NotNull(message = "Age should be not null")
    @Min(value = 26, message = "Age should be more than 25")
    private Integer age;

    @NotEmpty(message = "Position should be not empty")
    @Pattern(regexp = "(?i)^(supervisor|coordinator)$", message = "Position must be either supervisor or coordinator")
    private String position;

    // since it's a primitive type the default value is false, however for some reason this throws an Exception if we omit this field,
    // so I fixed it by putting spring.jackson.deserialization.fail-on-null-for-primitives=false in application.properties
    private boolean onLeave;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Hire date should be not null")
    @PastOrPresent(message = "Hire date must be in the present or past")
    private LocalDate hireDate;

    @NotNull(message = "Annual leave should be not null")
    @Positive(message = "Annual leave must be a positive number")
    private Integer annualLeave;
}