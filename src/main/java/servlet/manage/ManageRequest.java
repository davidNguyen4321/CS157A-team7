package servlet.manage;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import servlet.security.ServletParamException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

public class ManageRequest {
    private static final ObjectMapper mapper = new ObjectMapper();
    private final String name, description;
    private final List<Integer> ids;

    public ManageRequest(String body) throws IOException {
        JsonNode n = mapper.readTree(body);
        this.name = n.hasNonNull("name") ? n.get("name").asText().trim() : null;
        this.description = n.hasNonNull("description") ? n.get("description").asText().trim() : "";
        this.ids = n.hasNonNull("ids") ? mapper.convertValue(n.get("ids"), new com.fasterxml.jackson.core.type.TypeReference<List<Integer>>() {}) : List.of();
    }

    public String requireName() {
        if (name == null || name.isEmpty() || name.length() > 100)
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, "Name must be 1-100 characters");
        if (description.length() > 2000)
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, "Description too long");
        return name;
    }
    public List<Integer> requireIds() {
        if (ids.isEmpty() || ids.size() > 100)
            throw new ServletParamException(HttpServletResponse.SC_BAD_REQUEST, "Select 1-100 items");
        return ids;
    }
    public String getDescription() { return description; }
}