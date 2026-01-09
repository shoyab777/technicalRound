package controller;
import model.Order;              
import util.DBConnection;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/Orders")
public class orderServlet extends HttpServlet {

    Gson gson = new Gson();

    // ================= CREATE =================
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        Order o = gson.fromJson(req.getReader(), Order.class);

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO orders(name, qty) VALUES(?,?)"
            );
            ps.setString(1, o.name);
            ps.setInt(2, o.qty);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }

        resp.getWriter().print("{\"message\":\"Inserted\"}");
    }

    // ================= READ =================
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        String id = req.getParameter("id");

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM orders WHERE id=?"
            );
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Order o = new Order();
                o.id = rs.getInt("id");
                o.name = rs.getString("name");
                o.qty = rs.getInt("qty");

                resp.getWriter().print(gson.toJson(o));
            } else {
                resp.getWriter().print("{\"error\":\"Not Found\"}");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ================= UPDATE =================
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        String id = req.getParameter("id");
        Order o = gson.fromJson(req.getReader(), Order.class);

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE orders SET name=?, qty=? WHERE id=?"
            );
            ps.setString(1, o.name);
            ps.setInt(2, o.qty);
            ps.setInt(3, Integer.parseInt(id));
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }

        resp.getWriter().print("{\"message\":\"Updated\"}");
    }

    // ================= DELETE =================
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");

        String id = req.getParameter("id");

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM orders WHERE id=?"
            );
            ps.setInt(1, Integer.parseInt(id));
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }

        resp.getWriter().print("{\"message\":\"Deleted\"}");
    }
}
