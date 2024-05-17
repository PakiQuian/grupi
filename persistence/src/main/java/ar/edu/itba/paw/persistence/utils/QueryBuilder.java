package ar.edu.itba.paw.persistence.utils;

import ar.edu.itba.paw.models.utils.QueryArguments;
import ar.edu.itba.paw.models.utils.QueryObject;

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

    public static String buildWhereQuery2(QueryArguments conditions, boolean concat) {
        if (conditions == null || conditions.isEmpty())
            return "";

        StringBuilder sb = new StringBuilder(concat ? " AND  " : " WHERE ");
        for (QueryObject condition : conditions) {
            if (condition.value == null || (condition.value instanceof String s && s.isEmpty()))
                continue;
            sb.append(condition.condition.build(condition.column, condition.value.toString()))
                    .append(condition.or ? " OR   " : " AND  ");
        }
        sb.delete(sb.length() - 6, sb.length());
        return sb.append(" ").toString();
    }

}
