package com.talentpulse.serviceimplementation;

import com.talentpulse.common.BadRequestException;
import com.talentpulse.common.ResourceNotFoundException;
import com.talentpulse.entity.Employee;
import com.talentpulse.entity.GradeStructure;
import com.talentpulse.entity.Notification;
import com.talentpulse.entity.PayrollRun;
import com.talentpulse.entity.Payslip;
import com.talentpulse.entity.SalaryStructure;
import com.talentpulse.repository.EmployeeRepository;
import com.talentpulse.repository.GradeStructureRepository;
import com.talentpulse.repository.PayrollRunRepository;
import com.talentpulse.repository.PayslipRepository;
import com.talentpulse.repository.SalaryStructureRepository;
import com.talentpulse.repository.UserRepository;
import com.talentpulse.service.NotificationService;
import com.talentpulse.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PayrollServiceImpl implements PayrollService {

    private final SalaryStructureRepository structureRepo;
    private final PayrollRunRepository runRepo;
    private final PayslipRepository payslipRepo;
    private final EmployeeRepository employeeRepo;
    private final GradeStructureRepository gradeRepo;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    private static final BigDecimal DEFAULT_BASIC_PCT = new BigDecimal("40");

    // ===== Salary structures =====
    @Override
    public List<SalaryStructure> structures() { return structureRepo.findAll(); }

    @Override
    public SalaryStructure saveStructure(SalaryStructure s) { return structureRepo.save(s); }

    // ===== Runs =====
    @Override
    public List<PayrollRun> runs() { return runRepo.findAll(); }

    @Override
    public PayrollRun getRun(Long id) {
        return runRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("PayrollRun", id));
    }

    /** Core engine: generates payslips for every active employee for the given period. */
    @Override
    public PayrollRun processRun(int month, int year, Long processedBy) {
        if (month < 1 || month > 12) throw new BadRequestException("Month must be between 1 and 12");
        PayrollRun run = runRepo.findByMonthAndYear(month, year).orElseGet(() ->
                PayrollRun.builder().month(month).year(year).build());
        if (run.getStatus() == PayrollRun.Status.DISBURSED) {
            throw new BadRequestException("Payroll for this period is already disbursed");
        }
        // Regenerate: clear prior payslips for this run
        if (run.getPayrollRunId() != null) {
            payslipRepo.deleteAll(payslipRepo.findByPayrollRunId(run.getPayrollRunId()));
        }
        run.setProcessedBy(processedBy);
        run.setProcessedDate(LocalDate.now());
        run = runRepo.save(run);

        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalDeductions = BigDecimal.ZERO;
        BigDecimal totalNet = BigDecimal.ZERO;

        for (Employee emp : employeeRepo.findAll()) {
            if (emp.getStatus() == Employee.EmployeeStatus.EXITED || emp.getGradeId() == null) continue;
            GradeStructure grade = gradeRepo.findById(emp.getGradeId()).orElse(null);
            if (grade == null || grade.getMinSalary() == null) continue;

            BigDecimal gross = grade.getMinSalary().setScale(2, RoundingMode.HALF_UP);
            SalaryStructure structure = structureRepo
                    .findFirstByGradeIdOrderByEffectiveDateDesc(emp.getGradeId()).orElse(null);
            BigDecimal basicPct = structure != null && structure.getBasicPercent() != null
                    ? structure.getBasicPercent() : DEFAULT_BASIC_PCT;
            BigDecimal basic = gross.multiply(basicPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal deductions = computeDeductions(structure, basic);
            BigDecimal net = gross.subtract(deductions);

            Payslip slip = Payslip.builder()
                    .payrollRunId(run.getPayrollRunId())
                    .employeeId(emp.getEmployeeId())
                    .grossAmount(gross)
                    .totalDeductions(deductions)
                    .netAmount(net)
                    .payslipDate(LocalDate.of(year, month, 1))
                    .status(Payslip.Status.GENERATED)
                    .build();
            payslipRepo.save(slip);

            totalGross = totalGross.add(gross);
            totalDeductions = totalDeductions.add(deductions);
            totalNet = totalNet.add(net);
        }

        run.setTotalGross(totalGross);
        run.setTotalDeductions(totalDeductions);
        run.setTotalNet(totalNet);
        run.setStatus(PayrollRun.Status.PROCESSED);
        return runRepo.save(run);
    }

    /** Parses simple deduction rules like "PF:12%;PT:200" against the basic pay. */
    private BigDecimal computeDeductions(SalaryStructure structure, BigDecimal basic) {
        if (structure == null || structure.getDeductionRules() == null
                || structure.getDeductionRules().isBlank()) {
            // Default statutory PF = 12% of basic
            return basic.multiply(new BigDecimal("0.12")).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (String rule : structure.getDeductionRules().split(";")) {
            String[] parts = rule.split(":");
            if (parts.length != 2) continue;
            String value = parts[1].trim();
            try {
                if (value.endsWith("%")) {
                    BigDecimal pct = new BigDecimal(value.substring(0, value.length() - 1).trim());
                    total = total.add(basic.multiply(pct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
                } else {
                    total = total.add(new BigDecimal(value));
                }
            } catch (NumberFormatException ignored) {
                // skip malformed rule
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public PayrollRun updateRunStatus(Long runId, PayrollRun.Status status) {
        PayrollRun run = getRun(runId);
        run.setStatus(status);
        PayrollRun saved = runRepo.save(run);
        if (status == PayrollRun.Status.DISBURSED) {
            // Issue payslips and notify employees
            for (Payslip slip : payslipRepo.findByPayrollRunId(runId)) {
                slip.setStatus(Payslip.Status.ISSUED);
                payslipRepo.save(slip);
                userRepository.findByEmployeeId(slip.getEmployeeId()).ifPresent(u ->
                        notificationService.notify(u.getUserId(),
                                "Your payslip for " + run.getMonth() + "/" + run.getYear() + " is now available",
                                Notification.Category.PAYROLL));
            }
        }
        return saved;
    }

    // ===== Payslips =====
    @Override
    public List<Payslip> payslipsForEmployee(Long employeeId) {
        return payslipRepo.findByEmployeeIdOrderByPayslipDateDesc(employeeId);
    }

    @Override
    public List<Payslip> payslipsForRun(Long runId) {
        return payslipRepo.findByPayrollRunId(runId);
    }
}
