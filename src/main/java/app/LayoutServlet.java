package app;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/header")
public class LayoutServlet extends HttpServlet {
    protected void service(HttpServletRequest q, HttpServletResponse r) throws IOException {
        HttpSession s = q.getSession(false);
        String nav = s != null && s.getAttribute("uid") != null
            ? "<a href='search'>Find donors</a><a href='requests'>Requests</a><a href='profile'>My profile</a><a href='logout'>Log out</a>"
            : "<a href='login'>Log in</a><a href='register'>Register</a>";
        r.getWriter().print("""
            <!DOCTYPE html><html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Emergency Blood Match</title><style>
            body{font-family:Segoe UI,sans-serif;margin:0;background:#fbf7f7;color:#2b1114}
            header{background:#8f1022;color:#fff;padding:16px 24px}
            header a{color:#fff;margin-right:16px}
            main{max-width:640px;margin:auto;padding:16px}
            label{display:block;margin:8px 0}
            input,select{display:block;width:100%;padding:8px;box-sizing:border-box}
            button{background:#8f1022;color:#fff;border:0;padding:9px 16px;margin:4px 4px 4px 0;border-radius:4px}
            section{border-left:5px solid #8f1022;background:#fff;padding:12px;margin:12px 0}
            </style></head><body><header><h2>Emergency Blood Match</h2>""" + nav + "</header><main>");
    }
}
