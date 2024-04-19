package ar.edu.itba.paw.persistence.utils;

import java.util.HashMap;

public class QueryBuilderMain {

    public static void main(String[] args) {
        HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("id", 1);
        conditions.put("name", "John");
        System.out.println(QueryBuilder.buildWhereQuery(conditions));
    }

}
