package ar.edu.itba.paw.persistence.utils;

import java.util.HashMap;
import java.util.Map;

public abstract class QueryBuilder {

    public static String buildWhereQuery(HashMap<String, Object> conditions, boolean concat) {
        if (conditions == null || conditions.isEmpty())
            return "";

        StringBuilder sb = new StringBuilder(concat ? " AND  " : " WHERE ");
        for (Map.Entry<String, Object> condition : conditions.entrySet()) {
            String key = condition.getKey();
            Object value = condition.getValue();

            if (value == null || (value instanceof String v && v.isEmpty()))
                continue;

            if (value instanceof String s) {
                sb.append("LOWER(").append(key).append(") LIKE LOWER('%")
                        .append(
                                s.replaceAll("%", "\\\\%")
                                        .replaceAll("_", "\\\\_")
                                        .replaceAll("\\(", "\\\\(")
                                        .replaceAll("\\)", "\\\\)")
                                        .replaceAll("'", "''")
                                        .replaceAll(";", "\\\\;")
                                        .replaceAll("--", "\\\\-\\\\-")
                        )
                        .append("%')");
            } else {
                sb.append(key).append(" = ").append(value);
            }
            sb.append(" AND  ");
        }
        sb.delete(sb.length() - 6, sb.length());
        return sb.append(" ").toString();
    }

}
