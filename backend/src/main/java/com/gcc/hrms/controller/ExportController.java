package com.gcc.hrms.controller;

import com.gcc.hrms.common.PageResult;
import com.gcc.hrms.dto.EmployeeView;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.service.EmployeeService;
import com.gcc.hrms.util.CsvExporter;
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
@RequestMapping("/api/employees")
public class ExportController {

    private final EmployeeService employeeService;

    public ExportController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) Long departmentId) {
        CurrentUser.requireRole("ADMIN", "HR");
        PageResult<EmployeeView> page = employeeService.page(
                1, 10000, null, departmentId, null, null, CurrentUser.get());
        List<List<String>> rows = new ArrayList<>();
        for (EmployeeView employee : page.items()) {
            rows.add(List.of(
                    employee.empNo(),
                    employee.name(),
                    employee.gender(),
                    employee.departmentName() == null ? "" : employee.departmentName(),
                    employee.positionLabel(),
                    employee.hireDate() == null ? "" : employee.hireDate().toString(),
                    employee.status(),
                    employee.baseSalary().toPlainString()
            ));
        }
        String csv = CsvExporter.toCsv(
                List.of("工号", "姓名", "性别", "部门", "岗位", "入职日期", "状态", "基本工资"),
                rows
        );
        String filename = "employees-" + LocalDate.now() + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(filename, StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
