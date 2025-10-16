import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.sql.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        if (role != null) role = role.toLowerCase();

        String url = "jdbc:mysql://localhost:3306/cms?useSSL=false&serverTimezone=UTC";
        String dbUser = "root";
        String dbPass = "Ranchi1245";

        try (PrintWriter out = response.getWriter()) {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass)) {
                String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND userType = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, username);
                stmt.setString(2, password);
                stmt.setString(3, role);

                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    // Create User object and store in session
                    HttpSession session = request.getSession();
                    User user = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("userType")
                    );
                    session.setAttribute("user", user);

                    // Redirect user based on role
                    switch (role) {
                        case "complainant":
                            response.sendRedirect("dashboard_user1.html");
                            break;
                        case "admin":
                            response.sendRedirect("dashboard_admin.html");
                            break;
                        case "resolver":
                            response.sendRedirect("dashboard_resolver2.html");
                            break;
                        default:
                            out.println("<script>alert('Unknown role!'); window.location.href='login.html';</script>");
                            break;
                    }
                } else {
                    out.println("<script>alert('Invalid username, password, or role'); window.location.href='login.html';</script>");
                }
            }

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Server error occurred.'); window.location.href='login.html';</script>");
        }
    }
}
