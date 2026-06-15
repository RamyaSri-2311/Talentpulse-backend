package com.talentpulse.service;

import java.util.List;

import com.talentpulse.entity.Department;
import com.talentpulse.entity.Employee;
import com.talentpulse.entity.GradeStructure;

public interface EmployeeService {

    List<Employee> findAllEmployees();

    Employee getEmployee(Long id);

    Employee createEmployee(Employee e);

    Employee updateEmployee(Long id, Employee e);

    void deleteEmployee(Long id);

    List<Employee> findByDepartment(Long departmentId);

    List<Employee> findTeam(Long managerId);

    List<Department> findAllDepartments();

    Department getDepartment(Long id);

    Department saveDepartment(Department d);

    Department updateDepartment(Long id, Department d);

    List<GradeStructure> findAllGrades();

    GradeStructure getGrade(Long id);

    GradeStructure saveGrade(GradeStructure g);

    GradeStructure updateGrade(Long id, GradeStructure g);
}
