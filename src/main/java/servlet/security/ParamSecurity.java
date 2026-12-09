package servlet.security;

import java.io.BufferedReader;
import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ParamSecurity {
	public static final Set<String> COURSES = Set.of("Main Course", "Appetizer / Side", "Dessert");
    public static final Set<String> FIELDS = Set.of("description", "totalMinutes", "course", "ingredients", "appliances", "cuisines", "dishTypes");

	
    public static void requireNotNull(String field, Object value) {
    	if (value == null) {
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, "missing or null " + field);
        }
    }
    
    public static void requireMax(String field, int val, int maxVal) {
    	if (val > maxVal) {
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, field + " exceeds max " + maxVal);
        }
    }
    
    public static void requireMin(String field, int val, int minVal) {
    	if (val < minVal) {
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, field + " less than min " + minVal);
        }
    }
    
    private static void requireMax(String field, double val, double maxVal) {
        if (val > maxVal) {
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, field + " exceeds max " + maxVal);
        }
    }

    private static void requireMin(String field, double val, double minVal) {
        if (val < minVal) {
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, field + " less than min " + minVal);
        }
    }
    
    public static void requireNotEmpty(String field, String value) {
    	if (value.isBlank()) {
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, "empty or whitespace " + field);
        }
    }
	
    public static String readRequestBody(HttpServletRequest request, int maxChar) throws IOException {
    	char[] buffer = new char[maxChar];
    	StringBuilder sb = new StringBuilder();
    	int totalCharsRead = 0;
    	int charsRead;
    	
    	try (BufferedReader br = request.getReader()) {
            while ((charsRead = br.read(buffer)) != -1) {
                totalCharsRead += charsRead;
                requireMax("Request body", totalCharsRead, maxChar);
                sb.append(buffer, 0, charsRead);
            }
        }
    	
        return sb.toString();
    }
    
    public static String requireText(String field, String value, int maxLen) {
    	requireNotNull(field, value);
    	requireNotEmpty(field, value);
    	requireMax(field, value.length(), maxLen);
        return value.strip();
    }
    
    public static String optionalText(String field, String value, int maxLen) {
    	if (value == null || value.isBlank()) return null;
    	requireMax(field, value.length(), maxLen);
        return value.strip();
    }
    
    public static Integer requireInt(String field, Integer value, int min, int max) {
    	requireNotNull(field, value);
    	requireMax(field, value, max);
    	requireMin(field, value, min);
        return value;
    }

    public static Integer optionalInt(String field, Integer value, int min, int max) {
        if (value == null) {
            return null;
        }
        requireMax(field, value, max);
    	requireMin(field, value, min);
        return value;
    }
    
    public static Double optionalDouble(String field, Double value, double min, double max) {
        if (value == null) {
            return null;
        }
        requireMax(field, value, max);
    	requireMin(field, value, min);
        return value;
    }

    public static <T> List<T> idList(String field, List<T> items, int minSize, int maxSize) {
    	if (items == null) items = new ArrayList<>();
        requireMax(field, items.size(), maxSize);
        requireMin(field, items.size(), minSize);

        Set<T> seen = new HashSet<>();
        for (T item : items) {
            requireNotNull(field + " item", item);
            if (!seen.add(item)) {
                throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, field + " contains duplicates");
            }
        }
        return items;
    }
    
    public static Map<String, String> getParams(HttpServletRequest request, String[] parameters) {
        Map<String, String> parameterMap = new HashMap<>();
        for (String parameter : parameters) {
        	String value = request.getParameter(parameter);
        	requireNotNull(parameter, value);
        	requireMax(parameter, value.length(), 1000);
            parameterMap.put(parameter, value);
        }
        return parameterMap;
    }
	
    public static <V> void validateParams(String name, Map<String, V> map, String[] requiredKeys) {
    	for (String key : requiredKeys) requireNotNull(key + " in " + name, map.get(key));
    }

    public static String getCleanSearch(String rawString) {
    	requireMax("searchTerm", rawString.length(), 100);
    	return rawString.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
    
    public static boolean isCourse(String s) { return COURSES.contains(s); }
    
    public static boolean isField(String s) { return FIELDS.contains(s); }
    
    public static void sanitizeRange(Map<String, Double> range) {
    	Double min = range.get("min");
    	Double max = range.get("max");
    	        
        min = (min == null || !Double.isFinite(min)) ? Integer.MIN_VALUE : min;
        max = (max == null || !Double.isFinite(max)) ? Integer.MAX_VALUE : max;
        
        range.put("min", min);
        range.put("max", max);
    }
}