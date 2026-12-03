package util;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.SerializableString;
import com.fasterxml.jackson.core.io.CharacterEscapes;
import com.fasterxml.jackson.databind.ObjectMapper;

public class WebUtils {
    private static final ObjectMapper JS_MAPPER = createJsMapper();

    private static ObjectMapper createJsMapper() {
        JsonFactory factory = new JsonFactory();
        factory.setCharacterEscapes(new HtmlCharacterEscapes());
        return new ObjectMapper(factory);
    }

    private static class HtmlCharacterEscapes extends CharacterEscapes {
        private final int[] asciiEscapes;

        public HtmlCharacterEscapes() {
            int[] esc = CharacterEscapes.standardAsciiEscapesForJSON();
            esc['<'] = CharacterEscapes.ESCAPE_STANDARD;
            esc['>'] = CharacterEscapes.ESCAPE_STANDARD;
            esc['&'] = CharacterEscapes.ESCAPE_STANDARD;
            esc['\''] = CharacterEscapes.ESCAPE_STANDARD;
            asciiEscapes = esc;
        }

        @Override
        public int[] getEscapeCodesForAscii() {
            return asciiEscapes;
        }

        @Override
        public SerializableString getEscapeSequence(int ch) {
            return null;
        }
    }

    private WebUtils() {}

    // Converts user input into harmless text rather than executable code
    public static String esc(String s) {
        if (s == null) return "";
        
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String escJS(String input) {
        try {
            return JS_MAPPER.writeValueAsString(input);
        } catch (JsonProcessingException e) {
            return "\"\"";
        }
    }

    // Fallback for anonymous user or no profile image
    public static String or(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }
}