package ar.edu.itba.paw.models.querybuilder;

public class QueryObject {

    public final String column;
    public final Object value;
    public final QueryCondition condition;
    public final boolean or;

    public QueryObject(String column, Object value, QueryCondition condition, boolean or) {
        this.column = column;
        this.value = value;
        this.condition = condition;
        this.or = or;
    }

}
