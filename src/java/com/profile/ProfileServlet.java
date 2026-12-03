package com.profile;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import javax.annotation.Resource;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;

@WebServlet(name = "ProfileServlet", urlPatterns = {"/ProfileServlet"})
public class ProfileServlet extends HttpServlet {

    @Resource(lookup = "jdbc/ProfileDB")
    private DataSource dataSource;

    // VIEW ALL + SEARCH
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        listProfiles(request, response);
    }

    // CREATE NEW PROFILE
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // A search or view request sent by POST: show the list
        String action = request.getParameter("action");
        if ("search".equals(action) || "view".equals(action)) {
            listProfiles(request, response);
            return;
        }

        // Read each field, accepting common alternative spellings
        String studentID    = param(request, "studentID", "studentId", "studentid", "student_id", "id");
        String name         = param(request, "name", "fullName", "fullname", "studentName");
        String programme    = param(request, "programme", "program", "course");
        String email        = param(request, "email", "emailAddress");
        String hobbies      = param(request, "hobbies", "hobby");
        String introduction = param(request, "introduction", "intro", "about");

        // Add-profile form with no ID: go back to the form
        if (studentID == null || studentID.trim().isEmpty()) {
            log("doPost received no student ID. Fields sent: " + fieldNames(request));
            response.sendRedirect("index.html");
            return;
        }

        studentID = studentID.trim();

        String sql = "INSERT INTO APP.PROFILE "
                + "(studentID, name, programme, email, hobbies, introduction) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentID);
            ps.setString(2, name);
            ps.setString(3, programme);
            ps.setString(4, email);
            ps.setString(5, hobbies);
            ps.setString(6, introduction);

            ps.executeUpdate();

            request.setAttribute("message", "Profile successfully saved!");

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {   // Derby duplicate key
                request.setAttribute("error",
                        "Student ID " + studentID + " already exists.");
            } else {
                throw new ServletException("Error saving student profile", e);
            }
        }

        request.setAttribute("studentID", studentID);
        request.setAttribute("name", name);
        request.setAttribute("programme", programme);
        request.setAttribute("email", email);
        request.setAttribute("hobbies", hobbies);
        request.setAttribute("introduction", introduction);

        // Go to profile.jsp after submit
        request.getRequestDispatcher("profile.jsp").forward(request, response);
    }

    // SHARED: load all profiles or search, then show viewProfiles.jsp
    private void listProfiles(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<ProfileBean> profiles = new ArrayList<>();

        String action = request.getParameter("action");
        String keyword = request.getParameter("keyword");

        boolean isSearch = "search".equals(action)
                && keyword != null && !keyword.trim().isEmpty();

        String sql;
        if (isSearch) {
            sql = "SELECT * FROM APP.PROFILE "
                    + "WHERE UPPER(studentID) LIKE ? "
                    + "OR UPPER(name) LIKE ? "
                    + "OR UPPER(programme) LIKE ?";
        } else {
            sql = "SELECT * FROM APP.PROFILE";
        }

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (isSearch) {
                String k = "%" + keyword.trim().toUpperCase() + "%";
                ps.setString(1, k);
                ps.setString(2, k);
                ps.setString(3, k);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProfileBean p = new ProfileBean();
                    p.setStudentID(rs.getString("studentID"));
                    p.setName(rs.getString("name"));
                    p.setProgramme(rs.getString("programme"));
                    p.setEmail(rs.getString("email"));
                    p.setHobbies(rs.getString("hobbies"));
                    p.setIntroduction(rs.getString("introduction"));
                    profiles.add(p);
                }
            }

        } catch (SQLException e) {
            throw new ServletException("Error retrieving student profiles", e);
        }

        request.setAttribute("profiles", profiles);
        request.setAttribute("keyword", keyword);
        request.getRequestDispatcher("viewProfiles.jsp").forward(request, response);
    }

    // Returns the first non-null parameter among the given names
    private String param(HttpServletRequest request, String... names) {
        for (String n : names) {
            String v = request.getParameter(n);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    // Lists the field names the form actually sent (for the server log)
    private String fieldNames(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        Enumeration<String> en = request.getParameterNames();
        while (en.hasMoreElements()) {
            sb.append(en.nextElement()).append(' ');
        }
        return sb.toString();
    }
}