package servlet.dropdown;

import java.util.Map;
import java.util.List;

import java.io.IOException;

import servlet.security.ParamSecurity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

public class DropdownRequest {
    private String searchTerm;
    private List<Integer> excludeList;
    
	private static final ObjectMapper mapper = new ObjectMapper();

    public DropdownRequest(Map<String, String> parameterMap) throws IOException {        
        this.searchTerm = ParamSecurity.getCleanSearch(parameterMap.get("searchTerm"));
        ParamSecurity.requireNotEmpty("searchTerm", this.searchTerm);
        List<Integer> raw = mapper.readValue(parameterMap.get("excludeArray"), new TypeReference<List<Integer>>() {});
        ParamSecurity.requireNotNull("excludeArray", raw);
        this.excludeList = ParamSecurity.idList("excludeArray", raw, 0, 1000);
    }

    public String getSearchTerm() { return searchTerm; }
    public List<Integer> getExcludeList() { return excludeList; }
}