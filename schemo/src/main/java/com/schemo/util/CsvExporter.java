package com.schemo.util;

import com.schemo.entity.Recommendation;

import java.util.List;

/**
 * Converts the user's recommendation results to RFC 4180-compliant CSV.
 * Uses only the Java standard library — no extra dependency.
 */
public final class CsvExporter {

    private static final String HEADER =
            "\"Scheme Name\",\"Code\",\"Category\",\"Type\",\"Department\","
            + "\"Eligibility Status\",\"Benefits\",\"Official URL\"\n";

    private CsvExporter() { }

    public static String toCsv(List<Recommendation> recommendations) {
        StringBuilder sb = new StringBuilder(HEADER);
        for (Recommendation r : recommendations) {
            var s = r.getScheme();
            sb.append(q(s.getName())).append(',')
              .append(q(s.getCode())).append(',')
              .append(q(StatusLabels.label(r.getStatus().name()))).append(',')
              .append(q(s.getSchemeType())).append(',')
              .append(q(s.getDepartment())).append(',')
              .append(q(r.getStatus().name())).append(',')
              .append(q(s.getBenefits())).append(',')
              .append(q(s.getOfficialUrl()))
              .append('\n');
        }
        return sb.toString();
    }

    /** RFC 4180: wrap in double-quotes, escape embedded double-quotes by doubling. */
    private static String q(String s) {
        if (s == null) return "\"\"";
        return '"' + s.replace("\"", "\"\"") + '"';
    }
}
