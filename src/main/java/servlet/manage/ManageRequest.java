package servlet.manage;

import java.io.IOException;
import java.util.List;
import servlet.security.ParamSecurity;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ManageRequest {
    private static final ObjectMapper mapper = new ObjectMapper();
    
    // Shape of the JSON body, only used for parsing
    private static class Body {
        public String name, description;
        public List<Integer> ids;
    }

    private final String name, description;
    private final List<Integer> ids;

    public ManageRequest(String body) throws IOException {
        Body b = mapper.readValue(body, Body.class);
        ParamSecurity.requireNotNull("body", b);

        this.name = b.name;
        this.description = b.description;
        this.ids = b.ids;
    }

    // Only /Add calls these two
    public String requireName() {
        return ParamSecurity.requireText("name", name, 100);
    }

    public String getDescription() {
        return ParamSecurity.optionalText("description", description, 2000);
    }

    // Only /Delete calls this
    public List<Integer> requireIds() {
        return ParamSecurity.idList("ids", ids, 1, 100);
    }
}