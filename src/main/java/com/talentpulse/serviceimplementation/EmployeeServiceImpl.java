package com.talentpulse.serviceimplementation;

import com.talentpulse.common.ResourceNotFoundException;
import com.talentpulse.entity.Department;
import com.talentpulse.entity.Employee;
import com.talentpulse.entity.GradeStructure;
import com.talentpulse.repository.DepartmentRepository;
import com.talentpulse.repository.EmployeeRepository;
import com.talentpulse.repository.GradeStructureRepository;
import com.talentpulse.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final GradeStructureRepository gradeRepository;

    // ===== Employee =====
    @Override
    public List<Employee> findAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    @Override
    public Employee createEmployee(Employee e) {
        e.setEmployeeId(null);
        return employeeRepository.save(e);
    }

    @Override
    public Employee updateEmployee(Long id, Employee e) {
        Employee existing = getEmployee(id);
        existing.setName(e.getName());
        existing.setDateOfBirth(e.getDateOfBirth());
        existing.setGender(e.getGender());
        existing.setDesignation(e.getDesignation());
        existing.setGradeId(e.getGradeId());
        existing.setDepartmentId(e.getDepartmentId());
        existing.setReportingManagerId(e.getReportingManagerId());
        existing.setJoiningDate(e.getJoiningDate());
        existing.setEmploymentType(e.getEmploymentType());
        if (e.getStatus() != null) existing.setStatus(e.getStatus());
        return employeeRepository.save(existing);
    }

    @Override
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee", id);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    public List<Employee> findByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId);
    }

    @Override
    public List<Employee> findTeam(Long managerId) {
        return employeeRepository.findByReportingManagerId(managerId);
    }

    // ===== Department =====
    @Override
    public List<Department> findAllDepartments() {
        return departmentRepository.findAll();
    }

    @Override
    public Department getDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
    }

    @Override
    public Department saveDepartment(Department d) {
        return departmentRepository.save(d);
    }

    @Override
    public Department updateDepartment(Long id, Department d) {
        Department existing = getDepartment(id);
        existing.setDepartmentName(d.getDepartmentName());
        existing.setCostCentreCode(d.getCostCentreCode());
        existing.setHrbpUserId(d.getHrbpUserId());
        if (d.getStatus() != null) existing.setStatus(d.getStatus());
        return departmentRepository.save(existing);
    }

    // ===== GradeStructure =====
    @Override
    public List<GradeStructure> findAllGrades() {
        return gradeRepository.findAll();
    }

    @Override
    public GradeStructure getGrade(Long id) {
        return gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GradeStructure", id));
    }

    @Override
    public GradeStructure saveGrade(GradeStructure g) {
        return gradeRepository.save(g);
    }

    @Override
    public GradeStructure updateGrade(Long id, GradeStructure g) {
        GradeStructure existing = getGrade(id);
        existing.setGradeName(g.getGradeName());
        existing.setBand(g.getBand());
        existing.setMinSalary(g.getMinSalary());
        existing.setMaxSalary(g.getMaxSalary());
        existing.setLeaveEntitlement(g.getLeaveEntitlement());
        return gradeRepository.save(existing);
    }
}
