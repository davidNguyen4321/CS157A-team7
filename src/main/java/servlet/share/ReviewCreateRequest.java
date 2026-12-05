package servlet.share;

import com.fasterxml.jackson.databind.ObjectMapper;

import servlet.security.ParamSecurity;

public class ReviewCreateRequest {

    private static final ObjectMapper mapper = new ObjectMapper();

    // Shape of the JSON body, only used for parsing
    private static class Body {
        public Integer recipeId;
        public String name;
        public String description;
        public Integer rating;
    }

    private final Integer recipeId;
    private final String name;
    private final String description;
    private final Integer rating;

    public ReviewCreateRequest(String body) throws java.io.IOException {
        Body b = mapper.readValue(body, Body.class);
        ParamSecurity.requireNotNull("body", b);

        this.recipeId    = ParamSecurity.requireInt("recipeId", b.recipeId, 1, Integer.MAX_VALUE);
        this.name        = ParamSecurity.requireText("name", b.name, 100);
        this.description = ParamSecurity.requireText("description", b.description, 2000);
        this.rating      = ParamSecurity.requireInt("rating", b.rating, 1, 5);
    }

    public Integer getRecipeId() { return recipeId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Integer getRating() { return rating; }
}