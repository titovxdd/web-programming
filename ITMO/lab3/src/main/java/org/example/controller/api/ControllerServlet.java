package org.example.controller.api;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.model.entity.JsonErrorWriter;

import java.io.IOException;

public class ControllerServlet extends HttpServlet {

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if ("/check".equals(pathInfo)){
            try {
                request.getRequestDispatcher("/internal/area-check").forward(request, response);
            } catch (ServletException | IOException e){
                JsonErrorWriter.send(response, 500, "INTERNAL_SERVER_ERROR", "Internal server error");
            }
        } else {
            JsonErrorWriter.send(response, 404, "NOT_FOUND", "Unknown API path");
        }
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if ("/history/export".equals(pathInfo)){
            try {
                request.getRequestDispatcher("/internal/history-export").forward(request, response);
            } catch (ServletException | IOException e){
                JsonErrorWriter.send(response, 500, "INTERNAL_SERVER_ERROR", "Send error");
            }
        } else {
            JsonErrorWriter.send(response, 404, "NOT_FOUND", "Unknown API path");
        }
    }
}
