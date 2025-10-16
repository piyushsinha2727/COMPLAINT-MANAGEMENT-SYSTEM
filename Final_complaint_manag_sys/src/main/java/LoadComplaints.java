import java.io.*;
import java.sql.*;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/loadUserComplaint")
public class LoadComplaints extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        JSONArray complaints = new JSONArray();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT complaint_id, subject, username FROM cms.complaints WHERE status = 'Pending' OR status = 'Assigned'");
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                JSONObject obj = new JSONObject();
                obj.put("id", rs.getInt("complaint_id"));
                obj.put("title", rs.getString("subject"));
                obj.put("user", rs.getString("username"));
                complaints.put(obj);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        PrintWriter out = response.getWriter();
        out.print(complaints);
        out.flush();
    }
}
