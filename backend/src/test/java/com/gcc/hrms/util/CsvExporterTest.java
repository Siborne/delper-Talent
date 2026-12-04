package com.gcc.hrms.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CsvExporterTest {

    @Test
    void addsBomAndEscapesCommasAndQuotes() {
        String csv = CsvExporter.toCsv(
                List.of("姓名", "备注"),
                List.of(List.of("陈默", "熟悉 Java, \"Spring\""))
        );

        assertThat(csv).startsWith("\uFEFF");
        assertThat(csv).contains("\"熟悉 Java, \"\"Spring\"\"\"");
        assertThat(csv).endsWith("\r\n");
    }

    @Test
    void nullBecomesEmptyField() {
        assertThat(CsvExporter.escape(null)).isEmpty();
    }
}
