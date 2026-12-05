package servlet.engagement;

import java.io.IOException;

import servlet.security.ParamSecurity;

import com.fasterxml.jackson.databind.ObjectMapper;

public class ToggleRequest {
    private static final ObjectMapper mapper = new ObjectMapper();

    // Shape of the JSON body, only used for parsing
    private static class Body {
        public Integer targetId;
    }
    
	private final Integer targetId;
    private final Integer sessionUserId;

    public ToggleRequest(String body, int sessionUserId) throws IOException {
    	Body b = mapper.readValue(body, Body.class);
        ParamSecurity.requireNotNull("body", b);
         
        this.targetId = ParamSecurity.requireInt("targetId", b.targetId, 1, Integer.MAX_VALUE);
        this.sessionUserId = sessionUserId;
    }

    public int getTargetId() {return targetId; }
    public int getUserId() {return sessionUserId; }
}