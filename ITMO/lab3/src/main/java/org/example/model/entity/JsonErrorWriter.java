package org.example.model.entity;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public class JsonErrorWriter {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonErrorWriter() {}

    public static boolean send(HttpServletResponse response, int status, String code, String message) {
        if (response.isCommitted()) {
            return false;
        }
        try {
            response.resetBuffer();
            response.setStatus(status);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            MAPPER.writeValue(response.getWriter(), Map.of(
                    "status", status, "code", code, "message", message
            ));
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
