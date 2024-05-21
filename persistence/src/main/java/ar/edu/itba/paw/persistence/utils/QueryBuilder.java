package ar.edu.itba.paw.persistence.utils;

import ar.edu.itba.paw.models.utils.QueryArguments;
import ar.edu.itba.paw.models.utils.QueryCondition;
import ar.edu.itba.paw.models.utils.QueryObject;

import javax.persistence.Query;

public abstract class QueryBuilder {

    public static String buildWhereQuery(QueryArguments conditions, boolean concat) {
        if (conditions == null || conditions.isEmpty())
            return "";

        StringBuilder sb = new StringBuilder(concat ? " AND  " : " WHERE ");
        for (QueryObject condition : conditions) {
            sb.append(condition.condition.build(condition.column))
                    .append(condition.or ? " OR   " : " AND  ");
        }
        sb.delete(sb.length() - 6, sb.length());
        return sb.append(" ").toString();
    }

    public static void setParameters(Query query, QueryArguments conditions) {
        if (conditions == null || conditions.isEmpty())
            return;

        for (QueryObject condition : conditions) {
            query.setParameter(
                    condition.column.replaceAll("\\.", "_"),
                    condition.condition.equals(QueryCondition.ILIKE) ?
                            "%" + condition.value.toString().toLowerCase() + "%" :
                            condition.value
            );
        }
    }

}
