package com.schemo.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.schemo.entity.Recommendation;

import java.util.List;

/**
 * Converts recommendations to a clean, human-readable JSON document.
 * Jackson is already on the classpath via spring-boot-starter-web.
 */
public final class JsonExporter {

    private JsonExporter() { }

    public static String toJson(List<Recommendation> recommendations) {
        ObjectMapper mapper = new ObjectMapper();
        ArrayNode arr = mapper.createArrayNode();
        for (Recommendation r : recommendations) {
            var s = r.getScheme();
            ObjectNode node = mapper.createObjectNode();
            node.put("schemeName",        s.getName());
            node.put("code",              s.getCode());
            node.put("category",          s.getCategory());
            node.put("schemeType",        s.getSchemeType());
            node.put("department",        s.getDepartment() != null ? s.getDepartment() : "");
            node.put("eligibilityStatus", r.getStatus().name());
            node.put("statusLabel",       StatusLabels.label(r.getStatus().name()));
            node.put("benefits",          s.getBenefits() != null ? s.getBenefits() : "");
            node.put("officialUrl",       s.getOfficialUrl() != null ? s.getOfficialUrl() : "");
            node.put("evaluatedAt",       r.getCreatedAt().toString());
            arr.add(node);
        }
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(arr);
        } catch (Exception e) {
            return "[]";
        }
    }
}
