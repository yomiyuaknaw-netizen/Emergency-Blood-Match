package app;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

// Protected pages
@WebFilter({"/profile", "/search", "/requests"})
public class AuthFilter extends HttpFilter {
    protected void doFilter(HttpServletRequest q, HttpServletResponse r, FilterChain chain) throws IOException, ServletException {
        HttpSession s = q.getSession(false);
        if (s == null || s.getAttribute("uid") == null) r.sendRedirect("login");
        else chain.doFilter(q, r);
    }
}
