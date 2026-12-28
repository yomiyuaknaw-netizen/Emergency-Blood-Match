package app;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/message")
public class MessageServlet extends HttpServlet {
    protected void service(HttpServletRequest q, HttpServletResponse r) throws ServletException, IOException {
        Object m = q.getAttribute("msg");
        String text = m == null ? "Sorry, something went wrong or the page was not found." : m.toString();
        Web.page(q, r, "<section><p>" + Web.esc(text) + "</p><a href='javascript:history.back()'>Go back</a></section>");
    }
}
