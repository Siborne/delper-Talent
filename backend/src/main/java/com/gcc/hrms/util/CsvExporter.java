package com.gcc.hrms.util;

import java.util.List;

public final class CsvExporter {

    private CsvExporter() {
    }

    public static String toCsv(List<String> headers, List<List<String>> rows) {
        StringBuilder builder = new StringBuilder("\uFEFF");
        builder.append(headers.stream().map(CsvExporter::escape).reduce((a, b) -> a + "," + b).orElse(""))
                .append("\r\n");
        for (List<String> row : rows) {
            builder.append(row.stream().map(CsvExporter::escape).reduce((a, b) -> a + "," + b).orElse(""))
                    .append("\r\n");
        }
        return builder.toString();
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
