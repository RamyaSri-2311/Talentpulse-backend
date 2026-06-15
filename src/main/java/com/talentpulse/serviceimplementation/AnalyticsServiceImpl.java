package com.talentpulse.serviceimplementation;

import com.talentpulse.entity.Department;
import com.talentpulse.entity.Employee;
import com.talentpulse.entity.GoalSheet;
import com.talentpulse.entity.LeaveBalance;
import com.talentpulse.entity.PayrollRun;
import com.talentpulse.repository.DepartmentRepository;
import com.talentpulse.repository.EmployeeRepository;
import com.talentpulse.repository.GoalSheetRepository;
import com.talentpulse.repository.LeaveBalanceRepository;
import com.talentpulse.repository.PayrollRunRepository;
import com.talentpulse.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final EmployeeRepository employeeRepo;
    private final DepartmentRepository departmentRepo;
    private final PayrollRunRepository payrollRunRepo;
    private final LeaveBalanceRepository leaveBalanceRepo;
    private final GoalSheetRepository goalSheetRepo;

    @Override
    public Map<String, Object> dashboard() {
        List<Employee> employees = employeeRepo.findAll();
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("headcount", headcount(employees));
        result.put("headcountByDepartment", headcountByDepartment(employees));
        result.put("headcountByStatus", headcountByStatus(employees));
        result.put("attritionRate", attritionRate(employees));
        result.put("avgTenureYears", avgTenureYears(employees));
        result.put("payrollCost", payrollCost());
        result.put("leaveUtilisation", leaveUtilisation());
        result.put("performanceDistribution", performanceDistribution());
        return result;
    }

    private long headcount(List<Employee> employees) {
        return employees.stream()
                .filter(e -> e.getStatus() != Employee.EmployeeStatus.EXITED)
                .count();
    }

    private Map<String, Long> headcountByDepartment(List<Employee> employees) {
        Map<Long, String> deptNames = departmentRepo.findAll().stream()
                .collect(Collectors.toMap(Department::getDepartmentId, Department::getDepartmentName));
        Map<String, Long> map = new LinkedHashMap<>();
        for (Employee e : employees) {
            if (e.getStatus() == Employee.EmployeeStatus.EXITED) continue;
            String name = e.getDepartmentId() != null
                    ? deptNames.getOrDefault(e.getDepartmentId(), "Dept " + e.getDepartmentId())
                    : "Unassigned";
            map.merge(name, 1L, Long::sum);
        }
        return map;
    }

    private Map<String, Long> headcountByStatus(List<Employee> employees) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Employee.EmployeeStatus s : Employee.EmployeeStatus.values()) {
            map.put(s.name(), employees.stream().filter(e -> e.getStatus() == s).count());
        }
        return map;
    }

    private double attritionRate(List<Employee> employees) {
        long exited = employees.stream()
                .filter(e -> e.getStatus() == Employee.EmployeeStatus.EXITED
                        || e.getStatus() == Employee.EmployeeStatus.RESIGNED)
                .count();
        long total = employees.size();
        return total == 0 ? 0 : Math.round((double) exited / total * 1000) / 10.0;
    }

    private double avgTenureYears(List<Employee> employees) {
        var today = java.time.LocalDate.now();
        var tenures = employees.stream()
                .filter(e -> e.getJoiningDate() != null && e.getStatus() != Employee.EmployeeStatus.EXITED)
                .mapToLong(e -> java.time.temporal.ChronoUnit.DAYS.between(e.getJoiningDate(), today))
                .toArray();
        if (tenures.length == 0) return 0;
        double avgDays = Arrays.stream(tenures).average().orElse(0);
        return Math.round(avgDays / 365.0 * 10) / 10.0;
    }

    private Map<String, Object> payrollCost() {
        Map<String, Object> map = new LinkedHashMap<>();
        List<PayrollRun> runs = payrollRunRepo.findAll();
        BigDecimal latestNet = runs.stream()
                .max(Comparator.comparing((PayrollRun r) -> r.getYear() == null ? 0 : r.getYear())
                        .thenComparing(r -> r.getMonth() == null ? 0 : r.getMonth()))
                .map(PayrollRun::getTotalNet)
                .orElse(BigDecimal.ZERO);
        map.put("latestMonthlyNet", latestNet);
        map.put("trend", runs.stream()
                .sorted(Comparator.comparing((PayrollRun r) -> r.getYear() == null ? 0 : r.getYear())
                        .thenComparing(r -> r.getMonth() == null ? 0 : r.getMonth()))
                .map(r -> Map.of(
                        "period", r.getMonth() + "/" + r.getYear(),
                        "net", r.getTotalNet(),
                        "gross", r.getTotalGross()))
                .toList());
        return map;
    }

    private double leaveUtilisation() {
        List<LeaveBalance> balances = leaveBalanceRepo.findAll();
        double entitled = balances.stream().mapToDouble(b -> b.getEntitled() == null ? 0 : b.getEntitled()).sum();
        double taken = balances.stream().mapToDouble(b -> b.getTaken() == null ? 0 : b.getTaken()).sum();
        return entitled == 0 ? 0 : Math.round(taken / entitled * 1000) / 10.0;
    }

    private Map<String, Long> performanceDistribution() {
        Map<String, Long> buckets = new LinkedHashMap<>();
        buckets.put("1-2 (Below)", 0L);
        buckets.put("2-3 (Meets)", 0L);
        buckets.put("3-4 (Exceeds)", 0L);
        buckets.put("4-5 (Outstanding)", 0L);
        for (GoalSheet g : goalSheetRepo.findAll()) {
            Double r = g.getFinalRating();
            if (r == null) continue;
            String key = r < 2 ? "1-2 (Below)" : r < 3 ? "2-3 (Meets)" : r < 4 ? "3-4 (Exceeds)" : "4-5 (Outstanding)";
            buckets.merge(key, 1L, Long::sum);
        }
        return buckets;
    }
}
