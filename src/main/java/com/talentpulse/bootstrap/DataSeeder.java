package com.talentpulse.bootstrap;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.talentpulse.entity.AppraisalCycle;
import com.talentpulse.entity.Department;
import com.talentpulse.entity.Employee;
import com.talentpulse.entity.GradeStructure;
import com.talentpulse.entity.LeaveType;
import com.talentpulse.entity.Role;
import com.talentpulse.entity.SalaryStructure;
import com.talentpulse.entity.User;
import com.talentpulse.entity.UserStatus;
import com.talentpulse.repository.AppraisalCycleRepository;
import com.talentpulse.repository.DepartmentRepository;
import com.talentpulse.repository.EmployeeRepository;
import com.talentpulse.repository.GradeStructureRepository;
import com.talentpulse.repository.LeaveTypeRepository;
import com.talentpulse.repository.SalaryStructureRepository;
import com.talentpulse.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Seeds demo reference data and one login per role on first startup.
 * Default password for every demo account: Password@123
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final EmployeeRepository employeeRepo;
    private final DepartmentRepository departmentRepo;
    private final GradeStructureRepository gradeRepo;
    private final LeaveTypeRepository leaveTypeRepo;
    private final SalaryStructureRepository salaryStructureRepo;
    private final AppraisalCycleRepository cycleRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${talentpulse.seed.enabled:true}")
    private boolean seedEnabled;

    private static final String DEMO_PASSWORD = "Password@123";

    @Override
    public void run(String... args) {
        if (!seedEnabled || userRepo.count() > 0) {
            return;
        }
        log.info("Seeding TalentPulse demo data...");

        // ===== Grades =====
        GradeStructure g1 = gradeRepo.save(grade("G1 - Associate", "Junior", 30000, 50000, 18));
        GradeStructure g2 = gradeRepo.save(grade("G2 - Senior Associate", "Mid", 50000, 80000, 20));
        GradeStructure g3 = gradeRepo.save(grade("G3 - Manager", "Senior", 80000, 130000, 22));
        GradeStructure g4 = gradeRepo.save(grade("G4 - Director", "Leadership", 130000, 220000, 25));

        // ===== Departments =====
        Department eng = departmentRepo.save(dept("Engineering", "CC-ENG"));
        Department hr = departmentRepo.save(dept("Human Resources", "CC-HR"));
        Department fin = departmentRepo.save(dept("Finance", "CC-FIN"));
        Department sales = departmentRepo.save(dept("Sales", "CC-SAL"));

        // ===== Leave types =====
        leaveTypeRepo.save(leaveType("Casual Leave", 12, true, true));
        leaveTypeRepo.save(leaveType("Sick Leave", 10, false, true));
        leaveTypeRepo.save(leaveType("Earned Leave", 15, true, true));
        leaveTypeRepo.save(leaveType("Maternity Leave", 180, false, true));
        leaveTypeRepo.save(leaveType("Loss of Pay", 0, false, true));

        // ===== Salary structures per grade =====
        salaryStructureRepo.save(salary(g1.getGradeId(), 40, 50, 3000, "PF:12%;PT:200"));
        salaryStructureRepo.save(salary(g2.getGradeId(), 40, 50, 5000, "PF:12%;PT:200"));
        salaryStructureRepo.save(salary(g3.getGradeId(), 45, 50, 8000, "PF:12%;PT:200"));
        salaryStructureRepo.save(salary(g4.getGradeId(), 50, 50, 15000, "PF:12%;PT:200"));

        // ===== Employees =====
        Employee director = employeeRepo.save(emp("Asha Director", "Director", g4, eng, null, "Female"));
        Employee engMgr = employeeRepo.save(emp("Ravi Manager", "Engineering Manager", g3, eng, director.getEmployeeId(), "Male"));
        Employee dev1 = employeeRepo.save(emp("Neha Sharma", "Software Engineer", g2, eng, engMgr.getEmployeeId(), "Female"));
        Employee dev2 = employeeRepo.save(emp("Arjun Mehta", "Software Engineer", g1, eng, engMgr.getEmployeeId(), "Male"));
        Employee hrbpEmp = employeeRepo.save(emp("Priya HRBP", "HR Business Partner", g3, hr, director.getEmployeeId(), "Female"));
        Employee payrollEmp = employeeRepo.save(emp("Karan Payroll", "Payroll Executive", g2, fin, director.getEmployeeId(), "Male"));
        Employee recruiterEmp = employeeRepo.save(emp("Sara Recruiter", "Talent Acquisition", g2, hr, hrbpEmp.getEmployeeId(), "Female"));

        // ===== Users (one per role) =====
        createUser("System Admin", "admin@talentpulse.com", Role.ADMIN, null);
        createUser(engMgr.getName(), "manager@talentpulse.com", Role.MANAGER, engMgr.getEmployeeId());
        createUser(hrbpEmp.getName(), "hrbp@talentpulse.com", Role.HRBP, hrbpEmp.getEmployeeId());
        createUser(payrollEmp.getName(), "payroll@talentpulse.com", Role.PAYROLL, payrollEmp.getEmployeeId());
        createUser(recruiterEmp.getName(), "recruiter@talentpulse.com", Role.RECRUITER, recruiterEmp.getEmployeeId());
        createUser(dev1.getName(), "employee@talentpulse.com", Role.EMPLOYEE, dev1.getEmployeeId());
        createUser(dev2.getName(), "arjun@talentpulse.com", Role.EMPLOYEE, dev2.getEmployeeId());

        // ===== Active appraisal cycle =====
        cycleRepo.save(AppraisalCycle.builder()
                .name("Annual Appraisal " + LocalDate.now().getYear())
                .year(LocalDate.now().getYear())
                .type(AppraisalCycle.Type.ANNUAL)
                .goalSettingStart(LocalDate.now().minusMonths(2))
                .goalSettingEnd(LocalDate.now().minusMonths(1))
                .reviewStart(LocalDate.now())
                .reviewEnd(LocalDate.now().plusMonths(1))
                .status(AppraisalCycle.Status.ACTIVE)
                .build());

        log.info("Seed complete. Demo logins (password '{}'): admin@, manager@, hrbp@, payroll@, recruiter@, employee@ talentpulse.com", DEMO_PASSWORD);
    }

    private GradeStructure grade(String name, String band, double min, double max, int leave) {
        return GradeStructure.builder().gradeName(name).band(band)
                .minSalary(BigDecimal.valueOf(min)).maxSalary(BigDecimal.valueOf(max))
                .leaveEntitlement(leave).build();
    }

    private Department dept(String name, String cc) {
        return Department.builder().departmentName(name).costCentreCode(cc)
                .status(Department.Status.ACTIVE).build();
    }

    private LeaveType leaveType(String name, int quota, boolean carry, boolean approval) {
        return LeaveType.builder().name(name).annualQuota(quota)
                .carryForwardAllowed(carry).requiresApproval(approval).build();
    }

    private SalaryStructure salary(Long gradeId, double basicPct, double hraPct, double allowances, String rules) {
        return SalaryStructure.builder().gradeId(gradeId)
                .basicPercent(BigDecimal.valueOf(basicPct)).hraPercent(BigDecimal.valueOf(hraPct))
                .allowances(BigDecimal.valueOf(allowances)).deductionRules(rules)
                .effectiveDate(LocalDate.now().minusMonths(6)).build();
    }

    private Employee emp(String name, String designation, GradeStructure grade, Department dept, Long managerId, String gender) {
        return Employee.builder()
                .name(name).designation(designation).gender(gender)
                .gradeId(grade.getGradeId()).departmentId(dept.getDepartmentId())
                .reportingManagerId(managerId)
                .joiningDate(LocalDate.now().minusMonths((long) (Math.random() * 36) + 6))
                .employmentType(Employee.EmploymentType.PERMANENT)
                .status(Employee.EmployeeStatus.ACTIVE)
                .build();
    }

    private void createUser(String name, String email, Role role, Long employeeId) {
        userRepo.save(User.builder()
                .name(name).email(email).role(role).employeeId(employeeId)
                .passwordHash(passwordEncoder.encode(DEMO_PASSWORD))
                .status(UserStatus.ACTIVE)
                .build());
    }
}
