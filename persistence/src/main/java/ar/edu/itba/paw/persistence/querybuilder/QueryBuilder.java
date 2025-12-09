package ar.edu.itba.paw.persistence.querybuilder;

import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.models.querybuilder.QueryObject;

import javax.persistence.Query;

public abstract class QueryBuilder {

    public static String buildWhereQuery(QueryArguments conditions, boolean concat) {
        if (conditions == null || conditions.isEmpty())
            return "";

        boolean or = false;

        StringBuilder sb = new StringBuilder(concat ? " AND  " : " WHERE ");
        for (QueryObject condition : conditions) {
            if (condition.or && !or) {
                or = true;
                sb.append("(");
            }

            sb.append(condition.condition.build(condition.column));

            if (condition.or) {
                sb.append(" OR   ");
            } else {
                if (or) {
                    or = false;
                    sb.append(") AND  ");
                } else {
                    sb.append(" AND  ");
                }
            }
        }
        sb.delete(sb.length() - 6, sb.length());
        return sb.append(" ").toString();
    }

    public static String buildOrderByQuery(String column, boolean desc) {
        if (column == null || column.isEmpty())
            return "";
        if (!column.matches("^[a-zA-Z0-9_.,]+$"))
            throw new IllegalArgumentException("Invalid order by column name: " + column);
        return " ORDER BY " + column + (desc ? " DESC" : " ASC");
    }

    public static void setParameters(Query query, QueryArguments conditions) {
        if (conditions == null || conditions.isEmpty())
            return;

        for (QueryObject condition : conditions) {
            query.setParameter(
                    condition.column.replaceAll("\\.", "_") + condition.condition.name(),
                    condition.condition.equals(QueryCondition.ILIKE) ?
                            "%" + escapeLikePattern(condition.value.toString().toLowerCase()) + "%" :
                            condition.value
            );
        }
    }

    private static String escapeLikePattern(String value) {
        return value.replace("\\", "\\\\")
                    .replace("%", "\\%")
                    .replace("_", "\\_");
    }

}
