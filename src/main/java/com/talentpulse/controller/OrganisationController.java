package com.talentpulse.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.talentpulse.entity.Department;
import com.talentpulse.entity.GradeStructure;
import com.talentpulse.service.EmployeeService;

import lombok.RequiredArgsConstructor;

/**
 * Departments and grade structures (organisation configuration).
 */
@RestController
@RequestMapping("/api/org")
@RequiredArgsConstructor
public class OrganisationController {

    private final EmployeeService service;

    // ===== Departments =====
    @GetMapping("/departments")
    public List<Department> departments() {
        return service.findAllDepartments();
    }

    @GetMapping("/departments/{id}")
    public Department department(@PathVariable Long id) {
        return service.getDepartment(id);
    }

    @PostMapping("/departments")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP')")
    public Department createDepartment(@RequestBody Department d) {
        return service.saveDepartment(d);
    }

    @PutMapping("/departments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HRBP')")
    public Department updateDepartment(@PathVariable Long id, @RequestBody Department d) {
        return service.updateDepartment(id, d);
    }

    // ===== Grade structures =====
    @GetMapping("/grades")
    public List<GradeStructure> grades() {
        return service.findAllGrades();
    }

    @GetMapping("/grades/{id}")
    public GradeStructure grade(@PathVariable Long id) {
        return service.getGrade(id);
    }

    @PostMapping("/grades")
    @PreAuthorize("hasRole('ADMIN')")
    public GradeStructure createGrade(@RequestBody GradeStructure g) {
        return service.saveGrade(g);
    }

    @PutMapping("/grades/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public GradeStructure updateGrade(@PathVariable Long id, @RequestBody GradeStructure g) {
        return service.updateGrade(id, g);
    }
}
