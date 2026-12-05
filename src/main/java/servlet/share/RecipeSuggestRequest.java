package servlet.share;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import servlet.security.ServletParamException;
import servlet.security.ParamSecurity;

import com.fasterxml.jackson.databind.ObjectMapper;

public class RecipeSuggestRequest {
    private static final ObjectMapper mapper = new ObjectMapper();

    // Shape of the JSON body, only used for parsing
    private static class Body {
        public String name, instructions, field;
        public List<Integer> ingredientIds;
    }

    private final String name, instructions, field;
    private final List<Integer> ingredientIds;

    public RecipeSuggestRequest(String body) throws IOException {
        Body b = mapper.readValue(body, Body.class);
        ParamSecurity.requireNotNull("body", b);

        String cleanName = ParamSecurity.optionalText("name", b.name, 100);
        this.name = cleanName == null ? "" : cleanName;
        this.instructions = ParamSecurity.requireText("instructions", b.instructions, 10000);
        this.ingredientIds = ParamSecurity.idList("ingredientIds", b.ingredientIds, 0, 100);
        this.field = ParamSecurity.requireText("field", b.field, 20);

        if (field != null && !ParamSecurity.isField(field)) {
        	throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, "invalid field " + field);
        }
    }

    public String getName() { return name; }
    public String getInstructions() { return instructions; }
    public String getField() { return field; }
    public List<Integer> getIngredientIds() { return ingredientIds; }
}