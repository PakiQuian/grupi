package ar.edu.itba.paw.webapp.utils;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Enumeration;

public abstract class RequestUtils {

    public static String getBaseUrl(HttpServletRequest req) {
        return req.getScheme() + "://" +
                req.getServerName() + ":" +
                req.getServerPort() +
                req.getContextPath();
    }

    public static String excludeParam(HttpServletRequest req, String param) {
        return excludeParam(req, new String[]{param});
    }

    public static String excludeParam(HttpServletRequest req, String[] params) {
        StringBuilder ret = new StringBuilder(req.getRequestURI()).append("?");
        final Enumeration<String> paramNames = req.getParameterNames();

        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            if (Arrays.asList(params).contains(paramName))
                continue;
            String paramValue = req.getParameter(paramName);
            ret.append(paramName).append("=").append(paramValue);
            ret.append("&");
        }

        return ret.toString();
    }

}
