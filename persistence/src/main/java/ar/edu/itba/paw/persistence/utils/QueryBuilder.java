package ar.edu.itba.paw.persistence.utils;

import java.util.HashMap;
import java.util.Map;

public class QueryBuilder {

    public static String buildWhereQuery(HashMap<String, Object> conditions) {
        if (conditions == null || conditions.isEmpty())
            return "";

        StringBuilder sb = new StringBuilder("WHERE ");
        for (Map.Entry<String, Object> condition : conditions.entrySet()) {
            String key = condition.getKey();
            Object value = condition.getValue();

            if (value == null)
                continue;

            if (value instanceof String) {
                sb.append("LOWER(")
                        .append(key)
                        .append(") LIKE %LOWER('")
                        .append(value)
                        .append("')%");
            } else {
                sb.append(key)
                        .append(" = ")
                        .append(value);
            }
            sb.append(" AND ");
        }
        sb.delete(sb.length() - 5, sb.length());
        return sb.toString();
    }

}
