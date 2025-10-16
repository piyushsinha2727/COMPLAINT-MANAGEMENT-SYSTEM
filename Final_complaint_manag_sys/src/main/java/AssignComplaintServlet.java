import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/assignComplaint")
public class AssignComplaintServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String cid = req.getParameter("complaint_id");
        String rid = req.getParameter("resolver_id");

        if (cid == null || rid == null || cid.isEmpty() || rid.isEmpty()) {
            resp.sendError(400, "Missing or invalid data");
            return;
        }

        // Get current server date-time in 'yyyy-MM-dd HH:mm:ss' format
        String assignTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "UPDATE cms.complaints SET assigned_to_resolver_id=?, status='Forwarded', assigned_time=? WHERE complaint_id=?")) {

            ps.setInt(1, Integer.parseInt(rid));
            ps.setString(2, assignTime);
            ps.setInt(3, Integer.parseInt(cid));

            int updated = ps.executeUpdate();
            if (updated > 0) {
                resp.sendRedirect("dashboard_admin.html");
            } else {
                resp.sendError(404, "Complaint not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(500, "Assignment failed: " + e.getMessage());
        }
    }
}
