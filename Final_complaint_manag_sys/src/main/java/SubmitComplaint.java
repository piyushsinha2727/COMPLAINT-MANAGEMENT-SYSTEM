import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.sql.*;

@WebServlet("/SubmitComplaint")
public class SubmitComplaint extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String subject = request.getParameter("subject");
        String category = request.getParameter("category");
        String priority = request.getParameter("priority");
        String description = request.getParameter("description");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");

        String url = "jdbc:mysql://localhost:3306/cms";
        String dbUser = "root";
        String dbPass = "Ranchi1245";

        try (
            Connection con = DriverManager.getConnection(url, dbUser, dbPass);
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO complaints (title, category, priority, description, phone, email, status) VALUES (?, ?, ?, ?, ?, ?, ?)");
            PrintWriter out = response.getWriter();
        ) {
            Class.forName("com.mysql.cj.jdbc.Driver");

            ps.setString(1, subject);
            ps.setString(2, category);
            ps.setString(3, priority);
            ps.setString(4, description);
            ps.setString(5, phone);
            ps.setString(6, email);
            ps.setString(7, "Pending"); // ✅ Set status for admin table filter

            int i = ps.executeUpdate();

            if (i > 0) {
                out.println("<script>alert('Complaint Submitted Successfully'); window.location='login.html';</script>");
            } else {
                out.println("<script>alert('Failed to Submit Complaint'); window.location='dashboard_user1.html';</script>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            PrintWriter out = response.getWriter();
            out.println("<script>alert('Error occurred. Please try again.'); window.location='dashboard_user1.html';</script>");
        }
    }
}
