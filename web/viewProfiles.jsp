<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.profile.ProfileBean"%>
<%!
    // Escapes HTML special characters
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>View All Profiles</title>

    <style>
        body { font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 30px; }
        .container { background: white; padding: 25px; border-radius: 10px;
                     max-width: 1100px; margin: auto; }
        h2 { text-align: center; color: #333; }
        .search-form { margin-top: 20px; display: flex; gap: 10px; }
        .search-form input { flex: 1; padding: 10px; border: 1px solid #ccc;
                             border-radius: 5px; }
        button { padding: 10px 15px; background-color: #007bff; color: white;
                 border: none; border-radius: 5px; cursor: pointer; }
        button:hover { background-color: #0056b3; }
        .view-all { display: inline-block; margin-top: 15px; padding: 10px 15px;
                    background-color: #28a745; color: white; text-decoration: none;
                    border-radius: 5px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #007bff; color: white; }
        tr:nth-child(even) { background-color: #f2f2f2; }
        .back-button { display: inline-block; margin-top: 20px; padding: 10px 15px;
                       background-color: #007bff; color: white; text-decoration: none;
                       border-radius: 5px; }
        .no-result { text-align: center; margin-top: 25px; color: #777; }
    </style>
</head>

<body>
<div class="container">

    <h2>All Student Profiles</h2>

    <!-- SEARCH FORM: must be GET -->
    <form action="ProfileServlet" method="get" class="search-form">
        <input type="hidden" name="action" value="search">
        <input type="text"
               name="keyword"
               placeholder="Search by Student ID, Name or Programme"
               value="<%= esc((String) request.getAttribute("keyword")) %>"
               required>
        <button type="submit">Search</button>
    </form>

    <a href="ProfileServlet?action=view" class="view-all">View All Profiles</a>

    <%
        List<ProfileBean> profiles =
                (List<ProfileBean>) request.getAttribute("profiles");

        if (profiles != null && !profiles.isEmpty()) {
    %>

    <table>
        <tr>
            <th>Student ID</th>
            <th>Name</th>
            <th>Programme</th>
            <th>Email</th>
            <th>Hobbies</th>
            <th>Introduction</th>
        </tr>

        <% for (ProfileBean p : profiles) { %>
        <tr>
            <td><%= esc(p.getStudentID()) %></td>
            <td><%= esc(p.getName()) %></td>
            <td><%= esc(p.getProgramme()) %></td>
            <td><%= esc(p.getEmail()) %></td>
            <td><%= esc(p.getHobbies()) %></td>
            <td><%= esc(p.getIntroduction()) %></td>
        </tr>
        <% } %>
    </table>

    <% } else { %>

    <p class="no-result">No student profiles found.</p>

    <% } %>

    <a href="index.html" class="back-button">Back to Home</a>

</div>
</body>
</html>