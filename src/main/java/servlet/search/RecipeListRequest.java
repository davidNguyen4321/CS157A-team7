package servlet.search; 

import java.util.Map;
import java.util.LinkedHashMap;

import java.io.IOException;

import servlet.security.ParamSecurity;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class RecipeListRequest {
    private Integer sessionUserId;
    private String sessionUserTimezone;
	private String searchTerm;
    private Map<String, String> sortOptions;
    private Map<String, Integer[]> filterIdMap;
    private Map<String, Integer> tolerances;
    private Map<String, Map<String, Double>> ranges;
    private Map<String, Boolean> options;
    private Map<Integer, Integer[]> ingredientMatches = new LinkedHashMap<>(); // wanted id -> ids that satisfy it
	
    private static final ObjectMapper mapper = new ObjectMapper();

    public RecipeListRequest(Map<String, String> parameterMap, Integer sessionUserId, String sessionTimezone) throws IOException {                        
        this.sessionUserId = sessionUserId;
        this.sessionUserTimezone = sessionTimezone;
        this.searchTerm = ParamSecurity.getCleanSearch(parameterMap.get("searchTerm"));
        this.sortOptions = mapper.readValue(parameterMap.get("sortOptions"), new TypeReference<Map<String, String>>() {});
        this.filterIdMap = mapper.readValue(parameterMap.get("filterIds"), new TypeReference<Map<String, Integer[]>>() {});
        this.tolerances = mapper.readValue(parameterMap.get("tolerances"), new TypeReference<Map<String, Integer>>() {});
        this.ranges = mapper.readValue(parameterMap.get("ranges"), new TypeReference<Map<String, Map<String, Double>>>() {});
        this.options = mapper.readValue(parameterMap.get("options"), new TypeReference<Map<String, Boolean>>() {});
        
        ParamSecurity.requireNotNull("sortOptions", sortOptions);
        ParamSecurity.requireNotNull("filterIds", filterIdMap);
        ParamSecurity.requireNotNull("tolerances", tolerances);
        ParamSecurity.requireNotNull("ranges", ranges);
        ParamSecurity.requireNotNull("options", options);
        
        ParamSecurity.requireInt("Ingredient tolerance", tolerances.get("Ingredient"), 0, Integer.MAX_VALUE);
        
        ParamSecurity.validateParams("filterIds", this.filterIdMap, new String[] {
	        "Ingredient", "Appliance", "Author", "Cuisine", "Dish Type", "Dietary Restriction", "Course"
	    });
                        
        ParamSecurity.validateParams("ranges", this.ranges, new String[] {
            "Bookmarks", "Cooking Time", "Ratings", "Reviews"
        });
            
        ParamSecurity.validateParams("options", this.options, new String[] {
            "Ai Generated Description", "Ai Generated Ingredients", "Ai Generated Appliances", "Ai Generated Cuisines", "Ai Generated Dish Types", "Ai Generated Cooking Minutes", "Ai Generated Courses"
        });
        
        for (Map.Entry<String, Integer[]> entry : filterIdMap.entrySet()) {
        	ParamSecurity.requireNotNull(entry.getKey(), entry.getValue());
            for (Integer id : entry.getValue()) {
                ParamSecurity.requireNotNull(entry.getKey() + " id", id);
            }
        }
        
        ParamSecurity.sanitizeRange(this.ranges.get("Ratings"));
        ParamSecurity.sanitizeRange(this.ranges.get("Reviews"));
        ParamSecurity.sanitizeRange(this.ranges.get("Bookmarks"));
        ParamSecurity.sanitizeRange(this.ranges.get("Cooking Time"));
    }

    protected Integer getUserId() { return sessionUserId; }
    protected String getUserTimezone() {return sessionUserTimezone; }
    protected String getSearchTerm() { return searchTerm; }
    protected Map<String, String> getSortOptions() { return sortOptions; }
    protected Map<String, Integer[]> getFilterIdMap() { return filterIdMap; }
    protected Map<String, Integer> getTolerances() { return tolerances; }
    protected Map<String, Map<String, Double>> getRanges() { return ranges; }
    protected Map<String, Boolean> getOptions() { return options; }
    protected Map<Integer, Integer[]> getIngredientMatches() { return ingredientMatches; }
}