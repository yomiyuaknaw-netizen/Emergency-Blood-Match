package app;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@WebServlet({"", "/register", "/login", "/logout"})
public class AuthServlet extends HttpServlet {
    static String hash(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(), 100000, 256);
            return Base64.getEncoder().encodeToString(
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    protected void doGet(HttpServletRequest q, HttpServletResponse r) throws ServletException, IOException {
        String path = q.getServletPath();
        if (path.equals("/logout")) {
            if (q.getSession(false) != null) q.getSession().invalidate();
            r.sendRedirect("login");
        } else if (path.equals("/register")) {
            Web.page(q, r, "<h3>Register as a donor</h3><form method='post'>"
                + Web.input("Full name", "name", "text", "") + Web.input("Email", "email", "email", "")
                + Web.input("Password (6 or more characters)", "password", "password", "")
                + Web.bloodSelect("") + Web.input("City", "city", "text", "") + Web.input("Phone", "phone", "text", "")
                + Web.input("Last donation date (optional)", "last", "date", "") + "<button>Register</button></form>");
        } else {
            Web.page(q, r, "<h3>Log in</h3><form method='post' action='login'>" + Web.input("Email", "email", "email", "")
                + Web.input("Password", "password", "password", "") + "<button>Log in</button></form>");
        }
    }

    protected void doPost(HttpServletRequest q, HttpServletResponse r) throws ServletException, IOException {
        q.setCharacterEncoding("UTF-8");
        String email = Web.param(q, "email").toLowerCase(), password = Web.param(q, "password");
        if (q.getServletPath().equals("/register")) {
            String name = Web.param(q, "name"), error = Web.checkDonor(q);
            if (name.isEmpty() || name.length() > 80) error = "Enter your name.";
            else if (!email.contains("@") || email.length() > 120) error = "Enter a valid email.";
            else if (password.length() < 6) error = "Password needs at least 6 characters.";
            else if (!Db.query("SELECT id FROM users WHERE email=?", email).isEmpty()) error = "That email is already registered.";
            if (error != null) { Web.fail(q, r, error); return; }
            byte[] bytes = new byte[16];
            new SecureRandom().nextBytes(bytes);
            String salt = Base64.getEncoder().encodeToString(bytes);
            Db.update("INSERT INTO users(name,email,salt,hash,blood,city,phone,last_donation) VALUES(?,?,?,?,?,?,?,?)",
                name, email, salt, hash(password, salt), Web.param(q, "blood"), Web.param(q, "city"),
                Web.param(q, "phone"), Web.date(Web.param(q, "last")));
            r.sendRedirect("login");                               // sendRedirect()
        } else {
            List<String[]> u = Db.query("SELECT id,salt,hash FROM users WHERE email=?", email);
            if (u.isEmpty() || !hash(password, u.get(0)[1]).equals(u.get(0)[2])) {
                Web.fail(q, r, "Wrong email or password.");
                return;
            }
            if (q.getSession(false) != null) q.getSession().invalidate();
            q.getSession().setAttribute("uid", Integer.valueOf(u.get(0)[0]));
            r.sendRedirect("search");
        }
    }
}
