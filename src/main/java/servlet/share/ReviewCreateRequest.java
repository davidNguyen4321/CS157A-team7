package servlet.share;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;
import servlet.security.ServletParamException;

public class ReviewCreateRequest {

    private static final ObjectMapper mapper =
        new ObjectMapper();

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

        if (b == null) {
            bad("body");
        }

        this.recipeId = b.recipeId;
        this.name = b.name == null ? "" : b.name.strip();
        this.description =
            b.description == null ? "" : b.description.strip();
        this.rating = b.rating;

        validate();
    }

    private void validate() {
        if (recipeId == null || recipeId < 1) {
            bad("recipeId");
        }

        if (name.isEmpty() || name.length() > 100) {
            bad("name");
        }

        if (description.isEmpty() || description.length() > 2000) {
            bad("description");
        }

        if (rating == null || rating < 1 || rating > 5) {
            bad("rating");
        }
    }

    private static void bad(String field) {
        throw new ServletParamException(
            HttpServletResponse.SC_BAD_REQUEST,
            "Invalid " + field + " in review create request"
        );
    }

    public Integer getRecipeId() {
        return recipeId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Integer getRating() {
        return rating;
    }
}