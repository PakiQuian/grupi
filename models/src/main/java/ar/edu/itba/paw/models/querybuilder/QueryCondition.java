package ar.edu.itba.paw.models.querybuilder;

public enum QueryCondition {

    EQUALS("%s = %s"),
    LESS("%s < %s"),
    LESS_EQUALS("%s <= %s"),
    GREATER("%s > %s"),
    GREATER_EQUALS("%s >= %s"),
    ILIKE("LOWER(%s) LIKE LOWER(%s) ESCAPE '\\'");

    private final String condition;

    QueryCondition(String condition) {
        this.condition = condition;
    }

    public String build(String column) {
        return String.format(condition, column, ":" + column.replaceAll("\\.", "_") + name());
    }

}
