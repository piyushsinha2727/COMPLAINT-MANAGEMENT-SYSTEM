import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.sql.*;

@WebServlet("/register")
public class Register extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // Get form data
        String name = request.getParameter("name");
        String username = request.getParameter("username");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");
        String state = request.getParameter("state");
        String city = request.getParameter("city");
        String userType = request.getParameter("userType");
        String password = request.getParameter("password");

        // JDBC connection
        String url = "jdbc:mysql://localhost:3306/cms";
        String dbUser = "root";
        String dbPass = "Ranchi1245";

        try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass)) {
            String sql = "INSERT INTO users (name, username, phone, email, state, city, userType, password) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, username);
            stmt.setString(3, phone);
            stmt.setString(4, email);
            stmt.setString(5, state);
            stmt.setString(6, city);
            stmt.setString(7, userType);
            stmt.setString(8, password);

            PrintWriter out = response.getWriter();
            if (stmt.executeUpdate() > 0) {
                out.println("<script>alert('Registration Successful!'); window.location.href='login.html';</script>");
            } else {
                out.println("<script>alert('Registration Failed!'); window.location.href='register.html';</script>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Database error: " + e.getMessage());
        }
    }
}
