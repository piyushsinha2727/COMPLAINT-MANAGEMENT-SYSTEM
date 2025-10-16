import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/resolveComplaint")
public class ResolveComplaintServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String complaintId = req.getParameter("complaint_id");

        if (complaintId == null || complaintId.trim().isEmpty()) {
            resp.sendError(400, "Missing complaint ID");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE complaints SET status = 'Resolved', resolution_date = ? WHERE complaint_id = ?")) {

            // Get current timestamp in desired format
            String resolutionTime = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            stmt.setString(1, resolutionTime); // resolution_date
            stmt.setInt(2, Integer.parseInt(complaintId));

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                resp.setStatus(HttpServletResponse.SC_OK);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Complaint not found or already resolved");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error resolving complaint");
        }
    }
}
