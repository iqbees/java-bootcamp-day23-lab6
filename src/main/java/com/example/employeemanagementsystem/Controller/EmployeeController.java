package com.example.employeemanagementsystem.Controller;

import com.example.employeemanagementsystem.Api.ApiResponse;
import com.example.employeemanagementsystem.Model.Employee;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    private final List<Employee> employees = new ArrayList<>();

    @GetMapping("/get")
    public ResponseEntity<List<Employee>> getEmployees() {
        return ResponseEntity.status(200).body(employees);
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addEmployee(@RequestBody @Valid Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();

            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        if (employee.isOnLeave()) {
            return ResponseEntity.status(400).body(new ApiResponse("On leave should be false initially"));
        }

        for (Employee emp : employees) {
            if (emp.getId().equals(employee.getId())) {
                return ResponseEntity.status(400).body(new ApiResponse("An employee with that id already exists"));
            }
        }

        employees.add(employee);
        return ResponseEntity.status(200).body(new ApiResponse("Employee added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse> updateEmployee(@PathVariable String id, @RequestBody @Valid Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();

            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId().equals(id)) {
                employee.setId(id);
                employees.set(i, employee);
                return ResponseEntity.status(200).body(new ApiResponse("Employee updated successfully"));
            }
        }

        return ResponseEntity.status(400).body(new ApiResponse("No employee found with that id"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteEmployee(@PathVariable String id) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getId().equals(id)) {
                employees.remove(i);
                return ResponseEntity.status(200).body(new ApiResponse("Employee deleted successfully"));
            }
        }

        return ResponseEntity.status(400).body(new ApiResponse("No employee found with that id"));
    }

    @GetMapping("/get-by-position/{position}")
    public ResponseEntity<?> getEmployeesByPosition(@PathVariable String position) {
        if (!position.equalsIgnoreCase("supervisor") && !position.equalsIgnoreCase("coordinator")) {
            return ResponseEntity.status(400).body(new ApiResponse("Position should be either supervisor or coordinator"));
        }

        List<Employee> list = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.getPosition().equalsIgnoreCase(position)) {
                list.add(employee);
            }
        }

        return ResponseEntity.status(200).body(list);
    }

    @GetMapping("/get-by-age-range/{minAge}/{maxAge}")
    public ResponseEntity<?> getEmployeesByAgeRange(@PathVariable int minAge, @PathVariable int maxAge) {
        if (minAge > maxAge) {
            return ResponseEntity.status(400).body(new ApiResponse("Min age should be smaller than max age"));
        }

        if (minAge < 26) {
            return ResponseEntity.status(400).body(new ApiResponse("Min age should be more than 25"));
        }

        List<Employee> list = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.getAge() >= minAge && employee.getAge() <= maxAge) {
                list.add(employee);
            }
        }

        return ResponseEntity.status(200).body(list);
    }

    @PutMapping("/apply-for-annual-leave/{id}")
    public ResponseEntity<ApiResponse> applyForAnnualLeave(@PathVariable String id) {
        for (Employee employee : employees) {
            if (employee.getId().equals(id)) {
                if (employee.isOnLeave()) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee is currently on leave"));
                }

                if (employee.getAnnualLeave() <= 0) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee must have at least one day of annual leave remaining"));
                }

                employee.setOnLeave(true);
                employee.setAnnualLeave(employee.getAnnualLeave() - 1);
                return ResponseEntity.status(200).body(new ApiResponse("Employee annual leave updated successfully"));
            }
        }

        return ResponseEntity.status(400).body(new ApiResponse("No employee found with that id"));
    }

    @GetMapping("/get-with-no-annual-leave")
    public ResponseEntity<List<Employee>> getEmployeesWithNoAnnualLeave() {
        List<Employee> list = new ArrayList<>();
        for (Employee employee : employees) {
            if (employee.getAnnualLeave() <= 0) {
                list.add(employee);
            }
        }

        return ResponseEntity.status(200).body(list);
    }

    @PutMapping("/promote/{requesterId}/{targetId}")
    public ResponseEntity<ApiResponse> promoteEmployee(@PathVariable String requesterId, @PathVariable String targetId) {
        // check if the requester is a supervisor
        boolean requesterExists = false;
        for (Employee emp : employees) {
            if (emp.getId().equals(requesterId)) {
                if (!emp.getPosition().equalsIgnoreCase("supervisor")) {
                    return ResponseEntity.status(400).body(new ApiResponse("The requester is not a supervisor"));
                }
                requesterExists = true;
                break;
            }
        }

        if (!requesterExists) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee not found with requesterId=" + requesterId));
        }

        // validate the employee and then promote
        for (Employee employee : employees) {
            if (employee.getId().equals(targetId)) {
                if (employee.getAge() < 30) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee must be at least 30 years old"));
                }

                if (employee.isOnLeave()) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee is currently on leave"));
                }

                employee.setPosition("supervisor");

                return ResponseEntity.status(200).body(new ApiResponse("Employee promoted to supervisor successfully"));
            }
        }

        return ResponseEntity.status(400).body(new ApiResponse("No employee found with that id"));
    }
}