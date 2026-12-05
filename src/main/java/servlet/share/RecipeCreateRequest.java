package servlet.share;

import java.io.IOException;
import servlet.security.ParamSecurity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.http.HttpServletResponse;

import servlet.security.ServletParamException;

import com.fasterxml.jackson.databind.ObjectMapper;

public class RecipeCreateRequest {
    private static final ObjectMapper mapper = new ObjectMapper();

    // Shape of the JSON body, only used for parsing
    private static class Body {
        public String name, description, instructions, course;
        public Integer totalMinutes;
        public List<IngredientLine> ingredients;
        public List<Integer> applianceIds, cuisineIds, dishTypeIds;
        public Set<String> aiFill;
    }
    
    public static class IngredientLine {
        public Integer id;
        public Double amount;
        public String unit;
    }

    private final String name, description, instructions, course;
    private final Integer totalMinutes;
    private final List<IngredientLine> ingredients;
    private final List<Integer> applianceIds, cuisineIds, dishTypeIds;
    private final Set<String> aiFill;

    public RecipeCreateRequest(String body) throws IOException {
        Body b = mapper.readValue(body, Body.class);
        ParamSecurity.requireNotNull("body", b);

        this.name         = ParamSecurity.requireText("name", b.name, 100);
        this.instructions = ParamSecurity.requireText("instructions", b.instructions, 10000);
        this.description  = ParamSecurity.optionalText("description", b.description, 2000);
        this.course       = ParamSecurity.optionalText("course", b.course, 50);
        this.totalMinutes = ParamSecurity.optionalInt("totalMinutes", b.totalMinutes, 1, 10000);
        this.applianceIds = ParamSecurity.idList("applianceIds", b.applianceIds, 0, 50);
        this.cuisineIds   = ParamSecurity.idList("cuisineIds", b.cuisineIds, 0, 50);
        this.dishTypeIds  = ParamSecurity.idList("dishTypeIds", b.dishTypeIds, 0, 50);
        this.ingredients  = b.ingredients == null ? new ArrayList<>() : b.ingredients;
        this.aiFill       = b.aiFill == null ? new HashSet<>() : b.aiFill;

        validate();
    }

    private void validate() {
        if (course != null && !ParamSecurity.isCourse(course)) {
        	throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, "invalid course " + course);
        }
        
        List<Integer> ids = new ArrayList<>();
        for (IngredientLine line : ingredients) {
        	ParamSecurity.requireNotNull("ingredient line", line);
            line.amount = ParamSecurity.optionalDouble("ingredient amount", line.amount, 0.01, 999.99);
        	line.unit = ParamSecurity.optionalText("ingredient unit", line.unit, 25);
        	ids.add(line.id);
        }
        ParamSecurity.idList("ingredients", ids, 1, 100);
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getInstructions() { return instructions; }
    public String getCourse() { return course; }
    public Integer getTotalMinutes() { return totalMinutes; }
    public List<IngredientLine> getIngredients() { return ingredients; }
    public List<Integer> getApplianceIds() { return applianceIds; }
    public List<Integer> getCuisineIds() { return cuisineIds; }
    public List<Integer> getDishTypeIds() { return dishTypeIds; }
    public Set<String> getAiFill() { return aiFill; }
}