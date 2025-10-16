import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/loadAssignedComplaints")
public class LoadAssignedComplaintsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Not logged in");
            return;
        }

        // Get current resolver ID
        User user = (User) session.getAttribute("user");
        int resolverId = user.getId();

        JSONArray complaintArray = new JSONArray();

        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
   "SELECT complaint_id, title, description, email, phone, submission_date FROM cms.complaints WHERE assigned_to_resolver_id = ? AND status = 'In Progress'"
            )
        ) {
            stmt.setInt(1, resolverId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                JSONObject obj = new JSONObject();
                obj.put("id", rs.getInt("complaint_id"));
                obj.put("title", rs.getString("title"));
                obj.put("description", rs.getString("description"));
                obj.put("email", rs.getString("email"));
                obj.put("phone", rs.getString("phone"));
                obj.put("submission_date", rs.getString("submission_date"));
                complaintArray.put(obj);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        try (PrintWriter out = resp.getWriter()) {
            out.print(complaintArray.toString());
        }
    }
}
