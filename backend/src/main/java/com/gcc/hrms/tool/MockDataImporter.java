package com.gcc.hrms.tool;

import com.gcc.hrms.HrmsApplication;
import com.gcc.hrms.service.SalaryRecordService;
import org.apache.ibatis.jdbc.ScriptRunner;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class MockDataImporter {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;
    private final SalaryRecordService salaryRecordService;

    public MockDataImporter(DataSource dataSource,
                            JdbcTemplate jdbcTemplate,
                            SalaryRecordService salaryRecordService) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
        this.salaryRecordService = salaryRecordService;
    }

    public ImportResult importFrom(Path sqlFile) throws Exception {
        if (!Files.exists(sqlFile)) {
            throw new IllegalArgumentException("Mock SQL not found: " + sqlFile.toAbsolutePath());
        }

        try (Connection connection = dataSource.getConnection();
             Reader reader = Files.newBufferedReader(sqlFile, StandardCharsets.UTF_8)) {
            connection.setAutoCommit(false);
            ScriptRunner runner = new ScriptRunner(connection);
            runner.setLogWriter(null);
            runner.setErrorLogWriter(null);
            runner.setAutoCommit(false);
            runner.setStopOnError(true);
            runner.runScript(reader);
            connection.commit();
        }

        YearMonth now = YearMonth.now();
        List<String> months = List.of(
                now.format(MONTH),
                now.minusMonths(1).format(MONTH),
                now.minusMonths(2).format(MONTH)
        );
        for (String month : months) {
            salaryRecordService.generate(month);
        }

        return new ImportResult(
                count("department"),
                count("employee"),
                count("sys_user"),
                count("performance"),
                count("salary_record"),
                months
        );
    }

    private long count(String table) {
        Long value = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return value == null ? 0 : value;
    }

    public static void main(String[] args) throws Exception {
        Path sqlFile = Path.of(System.getenv().getOrDefault("MOCK_SQL", "db/mock-data.sql"));
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(HrmsApplication.class)
                .run("--server.port=0")) {
            ImportResult result = context.getBean(MockDataImporter.class).importFrom(sqlFile);
            System.out.println(result);
        }
    }

    public record ImportResult(long departments,
                               long employees,
                               long users,
                               long performances,
                               long salaries,
                               List<String> months) {
    }
}
