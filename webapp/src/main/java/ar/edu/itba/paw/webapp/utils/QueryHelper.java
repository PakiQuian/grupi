package ar.edu.itba.paw.webapp.utils;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class QueryHelper{

    public static Object put(HashMap<String,Object> conditions, String condition, Object object) {
        if (object != null && !object.toString().equals("")) {
            conditions.put(condition, object);
        }
        return object;
    }
}

