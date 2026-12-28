package app;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.time.LocalDate;

@WebServlet({"/profile", "/search"})
public class DonorServlet extends HttpServlet {
    // Ask your local blood bank for the correct waiting period
    static final int WAIT_DAYS = 90;

    protected void doGet(HttpServletRequest q, HttpServletResponse r) throws ServletException, IOException {
        if (q.getServletPath().equals("/profile")) {
            String[] u = Db.query("SELECT blood,city,phone,last_donation FROM users WHERE id=?", Web.userId(q)).get(0);
            Web.page(q, r, "<h3>My donor profile</h3><form method='post'>" + Web.bloodSelect(u[0])
                + Web.input("City", "city", "text", u[1]) + Web.input("Phone", "phone", "text", u[2])
                + Web.input("Last donation date", "last", "date", u[3]) + "<button>Save profile</button></form>");
            return;
        }
        String blood = Web.param(q, "blood"), city = Web.param(q, "city");
        if (city.isEmpty() && q.getCookies() != null)
            for (Cookie c : q.getCookies())
                if (c.getName().equals("city")) city = URLDecoder.decode(c.getValue(), "UTF-8");
        StringBuilder html = new StringBuilder("<h3>Find donors</h3><form method='get'>"
            + Web.bloodSelect(blood).replace("Blood group", "Patient's blood group")
            + Web.input("City", "city", "text", city) + "<button>Search</button></form>");
        if (Web.GROUPS.contains(blood) && !city.isEmpty()) {
            Cookie cookie = new Cookie("city", URLEncoder.encode(city, "UTF-8"));   // cookie
            cookie.setMaxAge(60 * 60 * 24 * 30);
            r.addCookie(cookie);
            int found = 0;
            for (String[] d : Db.query("SELECT id,name,blood FROM users WHERE LOWER(city)=LOWER(?) AND id<>? "
                    + "AND (last_donation IS NULL OR last_donation<=?)", city, Web.userId(q), LocalDate.now().minusDays(WAIT_DAYS))) {
                if (!Web.canGive(d[2], blood)) continue;
                found++;
                html.append("<section><b>" + Web.esc(d[1]) + "</b> (" + d[2] + ")<form method='post' action='requests'>"
                    + "<input type='hidden' name='action' value='add'><input type='hidden' name='donor' value='" + d[0] + "'>"
                    + Web.input("Hospital (the donor will see your name and phone)", "hospital", "text", "")
                    + "<button>Send request</button></form></section>");
            }
            if (found == 0) html.append("<p>No available donors found. Try a nearby city or contact the blood bank.</p>");
        }
        Web.page(q, r, html.toString());
    }

    protected void doPost(HttpServletRequest q, HttpServletResponse r) throws ServletException, IOException {
        q.setCharacterEncoding("UTF-8");
        String error = Web.checkDonor(q);
        if (error != null) { Web.fail(q, r, error); return; }
        Db.update("UPDATE users SET blood=?,city=?,phone=?,last_donation=? WHERE id=?", Web.param(q, "blood"),
            Web.param(q, "city"), Web.param(q, "phone"), Web.date(Web.param(q, "last")), Web.userId(q));
        r.sendRedirect("profile");
    }
}
