package com.talentpulse.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.talentpulse.entity.Employee;
import com.talentpulse.service.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HRBP','MANAGER','PAYROLL')")
    public List<Employee> all() {
        return service.findAllEmployees();
    }

    @GetMapping("/{id}")
    public Employee byId(@PathVariable Long id) {
        return service.getEmployee(id);
    }

    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP','MANAGER')")
    public List<Employee> byDepartment(@PathVariable Long departmentId) {
        return service.findByDepartment(departmentId);
    }

    @GetMapping("/team/{managerId}")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP','MANAGER')")
    public List<Employee> team(@PathVariable Long managerId) {
        return service.findTeam(managerId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HRBP')")
    public Employee create(@RequestBody Employee e) {
        return service.createEmployee(e);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP')")
    public Employee update(@PathVariable Long id, @RequestBody Employee e) {
        return service.updateEmployee(id, e);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.deleteEmployee(id);
    }
}
