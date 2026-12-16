package org.example.security.filters;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.model.entity.JsonErrorWriter;

import java.io.IOException;

@WebFilter("/internal/*")
public class InternalAccessFilter implements Filter{

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        if (request.getDispatcherType() == DispatcherType.REQUEST) {
            ((HttpServletResponse) res).sendError(404);
            return;
        }
        chain.doFilter(req, res);
    }
}
