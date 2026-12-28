package app;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/requests")
public class RequestServlet extends HttpServlet {
    static String hidden(String id) { return "<input type='hidden' name='id' value='" + id + "'>"; }

    protected void doGet(HttpServletRequest q, HttpServletResponse r) throws ServletException, IOException {
        int me = Web.userId(q);
        StringBuilder html = new StringBuilder("<h3>Requests I sent</h3>");
        for (String[] x : Db.query("SELECT r.id,u.name,r.hospital,r.accepted,u.phone FROM requests r "
                + "JOIN users u ON u.id=r.donor_id WHERE r.requester_id=?", me)) {
            boolean ok = x[3].equalsIgnoreCase("true");
            html.append("<section>To <b>" + Web.esc(x[1]) + "</b>: " + (ok ? "accepted, call " + Web.esc(x[4]) : "waiting")
                + "<form method='post'>" + hidden(x[0]) + Web.input("Hospital", "hospital", "text", x[2])
                + "<button name='action' value='edit'>Update</button><button name='action' value='delete'>Delete</button></form></section>");
        }
        html.append("<h3>Requests I received</h3>");
        for (String[] x : Db.query("SELECT r.id,u.name,r.hospital,r.accepted,u.phone FROM requests r "
                + "JOIN users u ON u.id=r.requester_id WHERE r.donor_id=?", me)) {
            boolean ok = x[3].equalsIgnoreCase("true");
            html.append("<section><b>" + Web.esc(x[1]) + "</b> (" + Web.esc(x[4]) + ") at " + Web.esc(x[2])
                + "<form method='post'>" + hidden(x[0])
                + (ok ? "<p>You accepted.</p>" : "<button name='action' value='accept'>Accept and share my phone</button>")
                + "<button name='action' value='delete'>Remove</button></form></section>");
        }
        Web.page(q, r, html.toString());
    }

    protected void doPost(HttpServletRequest q, HttpServletResponse r) throws ServletException, IOException {
        q.setCharacterEncoding("UTF-8");
        int me = Web.userId(q);
        String action = Web.param(q, "action"), hospital = Web.param(q, "hospital");
        if ((action.equals("add") || action.equals("edit")) && (hospital.isEmpty() || hospital.length() > 120)) {
            Web.fail(q, r, "Enter the hospital name (up to 120 characters).");
            return;
        }
        if (action.equals("add")) {
            int donor = Integer.parseInt(Web.param(q, "donor"));
            if (donor != me) Db.update("INSERT INTO requests(requester_id,donor_id,hospital) VALUES(?,?,?)", me, donor, hospital);
        } else {
            int id = Integer.parseInt(Web.param(q, "id"));
            if (action.equals("edit")) Db.update("UPDATE requests SET hospital=? WHERE id=? AND requester_id=?", hospital, id, me);
            if (action.equals("accept")) Db.update("UPDATE requests SET accepted=TRUE WHERE id=? AND donor_id=?", id, me);
            if (action.equals("delete")) Db.update("DELETE FROM requests WHERE id=? AND (requester_id=? OR donor_id=?)", id, me, me);
        }
        r.sendRedirect("requests");
    }
}
