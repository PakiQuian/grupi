package ar.edu.itba.paw.persistence.utils;

import ar.edu.itba.paw.models.utils.QueryArguments;
import ar.edu.itba.paw.models.utils.QueryObject;

public abstract class QueryBuilder {

    public static String buildWhereQuery(QueryArguments conditions, boolean concat) {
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
