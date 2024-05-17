package ar.edu.itba.paw.models.utils;

import java.util.function.Function;

public enum QueryCondition {

    EQUALS("%s = %s", (s) -> s),
    LESS("%s < %s", (s) -> s),
    LESS_EQUALS("%s <= %s", (s) -> s),
    GREATER("%s > %s", (s) -> s),
    GREATER_EQUALS("%s >= %s", (s) -> s),
    LIKE("%s LIKE '%%%s%%'", (s) -> s.replaceAll("%", "\\\\%")
            .replaceAll("_", "\\\\_")
            .replaceAll("\\(", "\\\\(")
            .replaceAll("\\)", "\\\\)")
            .replaceAll("'", "''")
            .replaceAll(";", "\\\\;")
            .replaceAll("--", "\\\\-\\\\-")
    ),
    ILIKE("LOWER(%s) LIKE LOWER('%%%s%%')", (s) -> s.replaceAll("%", "\\\\%")
            .replaceAll("_", "\\\\_")
            .replaceAll("\\(", "\\\\(")
            .replaceAll("\\)", "\\\\)")
            .replaceAll("'", "''")
            .replaceAll(";", "\\\\;")
            .replaceAll("--", "\\\\-\\\\-")
    );

    private final String condition;
    private final Function<String, String> function;

    QueryCondition(String condition, Function<String, String> function) {
        this.condition = condition;
        this.function = function;
    }

    public String build(String column, String value) {
        return String.format(condition, column, function.apply(value));
    }

}
