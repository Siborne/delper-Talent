package com.gcc.hrms.controller;

import com.gcc.hrms.common.PageResult;
import com.gcc.hrms.dto.EmployeeView;
import com.gcc.hrms.dto.SalaryView;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.service.EmployeeService;
import com.gcc.hrms.service.SalaryRecordService;
import com.gcc.hrms.util.ExcelExporter;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/exports")
public class ExcelExportController {

    private static final MediaType XLSX = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final EmployeeService employeeService;
    private final SalaryRecordService salaryRecordService;

    public ExcelExportController(EmployeeService employeeService,
                                 SalaryRecordService salaryRecordService) {
        this.employeeService = employeeService;
        this.salaryRecordService = salaryRecordService;
    }

    @GetMapping("/employees")
    public ResponseEntity<byte[]> employees(@RequestParam(required = false) Long departmentId) {
        CurrentUser.requireRole("ADMIN", "HR");
        PageResult<EmployeeView> page = employeeService.page(
                1, 10000, null, departmentId, null, null, CurrentUser.get());
        List<List<Object>> rows = new ArrayList<>();
        for (EmployeeView employee : page.items()) {
            rows.add(List.of(
                    employee.empNo(),
                    employee.name(),
                    employee.gender(),
                    employee.departmentName() == null ? "" : employee.departmentName(),
                    employee.positionLabel(),
                    employee.hireDate() == null ? "" : employee.hireDate().toString(),
                    employee.status(),
                    employee.baseSalary()
            ));
        }
        byte[] body = ExcelExporter.toXlsx(
                "员工花名册",
                List.of("工号", "姓名", "性别", "部门", "岗位", "入职日期", "状态", "基本工资"),
                rows
        );
        return download(body, "employees-" + LocalDate.now() + ".xlsx");
    }

    @GetMapping("/salaries")
    public ResponseEntity<byte[]> salaries(@RequestParam String month) {
        CurrentUser.requireRole("ADMIN", "HR");
        List<SalaryView> records = salaryRecordService.list(month, null, CurrentUser.get());
        List<List<Object>> rows = new ArrayList<>();
        for (SalaryView record : records) {
            rows.add(List.of(
                    record.empNo(),
                    record.employeeName(),
                    record.departmentName() == null ? "" : record.departmentName(),
                    record.positionLabel(),
                    record.baseSalary(),
                    record.positionAllowance(),
                    record.performancePay(),
                    record.socialInsurance(),
                    record.tax(),
                    record.adjustment(),
                    record.netSalary()
            ));
        }
        byte[] body = ExcelExporter.toXlsx(
                "工资明细 " + month,
                List.of("工号", "姓名", "部门", "岗位", "基本工资", "岗位津贴", "绩效工资",
                        "社保扣款", "个税", "单月调整", "实发工资"),
                rows
        );
        return download(body, "salaries-" + month + ".xlsx");
    }

    private ResponseEntity<byte[]> download(byte[] body, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(filename, StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .contentType(XLSX)
                .body(body);
    }
}
