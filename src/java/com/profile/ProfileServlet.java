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

    // =====================================================
    // GET: view all, search, filter, open edit form
    // =====================================================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("edit".equals(action)) {
            showEditForm(request, response);
        } else {
            listProfiles(request, response);
        }
    }

    // =====================================================
    // POST: create, update, delete
    // =====================================================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("search".equals(action) || "view".equals(action) || "filter".equals(action)) {
            listProfiles(request, response);
            return;
        }
        if ("delete".equals(action)) {
            deleteProfile(request, response);
            return;
        }
        if ("update".equals(action)) {
            updateProfile(request, response);
            return;
        }

        createProfile(request, response);
    }

    // =====================================================
    // CREATE
    // =====================================================
    private void createProfile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String studentID    = param(request, "studentID", "studentId", "studentid", "student_id", "id");
        String name         = param(request, "name", "fullName", "fullname", "studentName");
        String programme    = param(request, "programme", "program", "course");
        String email        = param(request, "email", "emailAddress");
        String hobbies      = param(request, "hobbies", "hobby");
        String introduction = param(request, "introduction", "intro", "about");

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

        forwardToProfile(request, response, studentID, name, programme,
                email, hobbies, introduction);
    }

    // =====================================================
    // UPDATE (Option B)
    // =====================================================
    private void updateProfile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String studentID    = request.getParameter("studentID");
        String name         = request.getParameter("name");
        String programme    = request.getParameter("programme");
        String email        = request.getParameter("email");
        String hobbies      = request.getParameter("hobbies");
        String introduction = request.getParameter("introduction");

        if (studentID == null || studentID.trim().isEmpty()) {
            response.sendRedirect("ProfileServlet?action=view");
            return;
        }

        String sql = "UPDATE APP.PROFILE SET name = ?, programme = ?, email = ?, "
                + "hobbies = ?, introduction = ? WHERE studentID = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, programme);
            ps.setString(3, email);
            ps.setString(4, hobbies);
            ps.setString(5, introduction);
            ps.setString(6, studentID.trim());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                request.setAttribute("message", "Profile successfully updated!");
            } else {
                request.setAttribute("error", "Profile not found.");
            }

        } catch (SQLException e) {
            throw new ServletException("Error updating student profile", e);
        }

        forwardToProfile(request, response, studentID.trim(), name, programme,
                email, hobbies, introduction);
    }

    // =====================================================
    // DELETE (Option C)
    // =====================================================
    private void deleteProfile(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String studentID = request.getParameter("studentID");

        if (studentID != null && !studentID.trim().isEmpty()) {
            String sql = "DELETE FROM APP.PROFILE WHERE studentID = ?";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, studentID.trim());
                ps.executeUpdate();

            } catch (SQLException e) {
                throw new ServletException("Error deleting student profile", e);
            }
        }

        // Redirect so refreshing the page does not repeat the delete
        response.sendRedirect("ProfileServlet?action=view&msg=deleted");
    }

    // =====================================================
    // SHOW EDIT FORM (Option B)
    // =====================================================
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String studentID = request.getParameter("studentID");

        if (studentID == null || studentID.trim().isEmpty()) {
            response.sendRedirect("ProfileServlet?action=view");
            return;
        }

        ProfileBean profile = null;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM APP.PROFILE WHERE studentID = ?")) {

            ps.setString(1, studentID.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    profile = mapRow(rs);
                }
            }

        } catch (SQLException e) {
            throw new ServletException("Error loading student profile", e);
        }

        if (profile == null) {
            response.sendRedirect("ProfileServlet?action=view");
            return;
        }

        request.setAttribute("profile", profile);
        request.getRequestDispatcher("editProfile.jsp").forward(request, response);
    }

    // =====================================================
    // LIST: view all / search (Option A) / filter (Option D)
    // =====================================================
    private void listProfiles(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<ProfileBean> profiles = new ArrayList<>();
        List<String> programmes = new ArrayList<>();
        List<String> params = new ArrayList<>();

        String action = request.getParameter("action");
        String keyword = request.getParameter("keyword");
        String programmeFilter = request.getParameter("programme");
        String hobbiesFilter = request.getParameter("hobbies");

        StringBuilder sql = new StringBuilder("SELECT * FROM APP.PROFILE");

        if ("search".equals(action) && keyword != null && !keyword.trim().isEmpty()) {

            // Option A: search by Student ID or Name
            sql.append(" WHERE UPPER(studentID) LIKE ? OR UPPER(name) LIKE ?");
            String k = "%" + keyword.trim().toUpperCase() + "%";
            params.add(k);
            params.add(k);

        } else if ("filter".equals(action)) {

            // Option D: filter by Programme and/or Hobbies
            List<String> conditions = new ArrayList<>();

            if (programmeFilter != null && !programmeFilter.trim().isEmpty()) {
                conditions.add("UPPER(programme) = ?");
                params.add(programmeFilter.trim().toUpperCase());
            }
            if (hobbiesFilter != null && !hobbiesFilter.trim().isEmpty()) {
                conditions.add("UPPER(hobbies) LIKE ?");
                params.add("%" + hobbiesFilter.trim().toUpperCase() + "%");
            }
            if (!conditions.isEmpty()) {
                sql.append(" WHERE ").append(String.join(" AND ", conditions));
            }
        }

        sql.append(" ORDER BY studentID");

        try (Connection conn = dataSource.getConnection()) {

            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setString(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        profiles.add(mapRow(rs));
                    }
                }
            }

            // Programme list for the filter dropdown
            try (PreparedStatement ps2 = conn.prepareStatement(
                    "SELECT DISTINCT programme FROM APP.PROFILE "
                    + "WHERE programme IS NOT NULL ORDER BY programme");
                 ResultSet rs2 = ps2.executeQuery()) {
                while (rs2.next()) {
                    programmes.add(rs2.getString(1));
                }
            }

        } catch (SQLException e) {
            throw new ServletException("Error retrieving student profiles", e);
        }

        if ("deleted".equals(request.getParameter("msg"))) {
            request.setAttribute("message", "Profile successfully deleted!");
        }

        request.setAttribute("profiles", profiles);
        request.setAttribute("programmes", programmes);
        request.setAttribute("keyword", keyword);
        request.setAttribute("programmeFilter", programmeFilter);
        request.setAttribute("hobbiesFilter", hobbiesFilter);
        request.getRequestDispatcher("viewProfiles.jsp").forward(request, response);
    }

    // =====================================================
    // HELPERS
    // =====================================================
    private ProfileBean mapRow(ResultSet rs) throws SQLException {
        ProfileBean p = new ProfileBean();
        p.setStudentID(rs.getString("studentID"));
        p.setName(rs.getString("name"));
        p.setProgramme(rs.getString("programme"));
        p.setEmail(rs.getString("email"));
        p.setHobbies(rs.getString("hobbies"));
        p.setIntroduction(rs.getString("introduction"));
        return p;
    }

    private void forwardToProfile(HttpServletRequest request, HttpServletResponse response,
            String studentID, String name, String programme, String email,
            String hobbies, String introduction)
            throws ServletException, IOException {

        request.setAttribute("studentID", studentID);
        request.setAttribute("name", name);
        request.setAttribute("programme", programme);
        request.setAttribute("email", email);
        request.setAttribute("hobbies", hobbies);
        request.setAttribute("introduction", introduction);
        request.getRequestDispatcher("profile.jsp").forward(request, response);
    }

    private String param(HttpServletRequest request, String... names) {
        for (String n : names) {
            String v = request.getParameter(n);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    private String fieldNames(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        Enumeration<String> en = request.getParameterNames();
        while (en.hasMoreElements()) {
            sb.append(en.nextElement()).append(' ');
        }
        return sb.toString();
    }
}