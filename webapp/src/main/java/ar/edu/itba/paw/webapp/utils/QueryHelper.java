package ar.edu.itba.paw.webapp.utils;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class QueryHelper{

    private HashMap<String, Object> conditions = new HashMap<>();

    public Object put(String condition, Object object) {
        if (object != null && !object.toString().equals("")) {
            conditions.put(condition, object);
            System.out.println("PRINTING " + object);
        }
        return object;
    }
    public HashMap<String, Object> getConditions(){
        return conditions;
    }
}
