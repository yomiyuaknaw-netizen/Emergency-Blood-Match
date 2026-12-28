package app;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class Web {
    static final List<String> GROUPS = List.of("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+");

    static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    static String param(HttpServletRequest q, String name) {
        String v = q.getParameter(name);
        return v == null ? "" : v.trim();
    }

    static int userId(HttpServletRequest q) { return (Integer) q.getSession().getAttribute("uid"); }

    static void page(HttpServletRequest q, HttpServletResponse r, String body) throws ServletException, IOException {
        r.setContentType("text/html;charset=UTF-8");
        q.getRequestDispatcher("/header").include(q, r);          // include()
        r.getWriter().print(body + "</main></body></html>");
    }

    static void fail(HttpServletRequest q, HttpServletResponse r, String message) throws ServletException, IOException {
        q.setAttribute("msg", message);
        q.getRequestDispatcher("/message").forward(q, r);         // forward()
    }

    static String input(String label, String name, String type, String value) {
        return "<label>" + label + "<input name='" + name + "' type='" + type + "' value=\"" + esc(value) + "\""
            + (name.equals("last") ? "" : " required") + "></label>";
    }

    static String bloodSelect(String selected) {
        StringBuilder s = new StringBuilder("<label>Blood group<select name='blood'>");
        for (String g : GROUPS) s.append("<option").append(g.equals(selected) ? " selected>" : ">").append(g).append("</option>");
        return s.append("</select></label>").toString();
    }

    // Returns an error message, or null if the donor details are valid
    static String checkDonor(HttpServletRequest q) {
        if (!GROUPS.contains(param(q, "blood"))) return "Choose a valid blood group.";
        if (param(q, "city").isEmpty() || param(q, "city").length() > 60) return "Enter your city.";
        if (!param(q, "phone").matches("(\\+251|0)[79]\\d{8}")) return "Enter a phone like 0912345678 or +251912345678.";
        String last = param(q, "last");
        try {
            if (!last.isEmpty() && LocalDate.parse(last).isAfter(LocalDate.now())) return "Donation date cannot be in the future.";
        } catch (Exception e) { return "Enter a valid donation date."; }
        return null;
    }

    static LocalDate date(String s) { return s.isEmpty() ? null : LocalDate.parse(s); }

    // Red blood cell compatibility
    static boolean canGive(String donor, String patient) {
        String d = donor.substring(0, donor.length() - 1), p = patient.substring(0, patient.length() - 1);
        return (d.equals("O") || d.equals(p) || p.equals("AB")) && (donor.endsWith("-") || patient.endsWith("+"));
    }
}
