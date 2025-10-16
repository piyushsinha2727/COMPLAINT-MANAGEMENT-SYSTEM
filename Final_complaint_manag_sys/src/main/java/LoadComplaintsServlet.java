import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/loadComplaints")
public class LoadComplaintsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        System.out.println("LoadComplaintsServlet hit!");

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        JSONArray arr = new JSONArray();
        try (
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT complaint_id, title, email FROM cms.complaints WHERE status = 'Pending'"
            );
            ResultSet rs = ps.executeQuery();
        ) {
            while (rs.next()) {
                JSONObject o = new JSONObject();
                o.put("id", rs.getInt("complaint_id"));
                o.put("title", rs.getString("title"));
                o.put("user", rs.getString("email"));
                arr.put(o);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Returning complaints: " + arr.toString());
        resp.getWriter().print(arr.toString());
    }
}
