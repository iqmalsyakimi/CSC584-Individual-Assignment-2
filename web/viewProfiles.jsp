<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.net.URLEncoder"%>
<%@page import="com.profile.ProfileBean"%>
<%!
    private String esc(Object o) {
        if (o == null) return "";
        return o.toString().replace("&", "&amp;").replace("<", "&lt;")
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
                     max-width: 1200px; margin: auto; }
        h2 { text-align: center; color: #333; }
        h3 { margin: 20px 0 8px; color: #234e70; }
        .form-row { display: flex; gap: 10px; flex-wrap: wrap; }
        .form-row input, .form-row select { flex: 1; min-width: 160px; padding: 10px;
                     border: 1px solid #ccc; border-radius: 5px; }
        button { padding: 10px 15px; background-color: #007bff; color: white;
                 border: none; border-radius: 5px; cursor: pointer; }
        button:hover { background-color: #0056b3; }
        .view-all { display: inline-block; margin-top: 15px; padding: 10px 15px;
                    background-color: #28a745; color: white; text-decoration: none;
                    border-radius: 5px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; vertical-align: top; }
        th { background-color: #007bff; color: white; }
        tr:nth-child(even) { background-color: #f2f2f2; }
        .actions { white-space: nowrap; }
        .actions form { display: inline; }
        .btn-edit { display: inline-block; padding: 8px 12px; background: #ffc107;
                    color: #222; text-decoration: none; border-radius: 5px; font-size: 14px; }
        .btn-delete { background: #dc3545; padding: 8px 12px; font-size: 14px; }
        .btn-delete:hover { background: #b02a37; }
        .back-button { display: inline-block; margin-top: 20px; padding: 10px 15px;
                       background-color: #007bff; color: white; text-decoration: none;
                       border-radius: 5px; }
        .no-result { text-align: center; margin-top: 25px; color: #777; }
        .message { text-align: center; font-weight: bold; color: #28a745; margin-top: 15px; }
    </style>
</head>

<body>
<div class="container">

    <h2>All Student Profiles</h2>

    <% if (request.getAttribute("message") != null) { %>
        <p class="message"><%= esc(request.getAttribute("message")) %></p>
    <% } %>

    <!-- OPTION A: SEARCH (Student ID / Name) -->
    <h3>Search</h3>
    <form action="ProfileServlet" method="get" class="form-row">
        <input type="hidden" name="action" value="search">
        <input type="text" name="keyword"
               placeholder="Search by Student ID or Name"
               value="<%= esc(request.getAttribute("keyword")) %>" required>
        <button type="submit">Search</button>
    </form>

    <!-- OPTION D: FILTER (Programme / Hobbies) -->
    <h3>Filter</h3>
    <form action="ProfileServlet" method="get" class="form-row">
        <input type="hidden" name="action" value="filter">
        <select name="programme">
            <option value="">All Programmes</option>
            <%
                List<String> programmes = (List<String>) request.getAttribute("programmes");
                String selectedProg = (String) request.getAttribute("programmeFilter");
                if (programmes != null) {
                    for (String prog : programmes) {
                        boolean sel = selectedProg != null && selectedProg.equalsIgnoreCase(prog);
            %>
            <option value="<%= esc(prog) %>" <%= sel ? "selected" : "" %>><%= esc(prog) %></option>
            <%
                    }
                }
            %>
        </select>
        <input type="text" name="hobbies" placeholder="Hobbies (e.g. football)"
               value="<%= esc(request.getAttribute("hobbiesFilter")) %>">
        <button type="submit">Filter</button>
    </form>

    <a href="ProfileServlet?action=view" class="view-all">View All Profiles</a>

    <%
        List<ProfileBean> profiles = (List<ProfileBean>) request.getAttribute("profiles");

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
            <th>Actions</th>
        </tr>

        <% for (ProfileBean p : profiles) { %>
        <tr>
            <td><%= esc(p.getStudentID()) %></td>
            <td><%= esc(p.getName()) %></td>
            <td><%= esc(p.getProgramme()) %></td>
            <td><%= esc(p.getEmail()) %></td>
            <td><%= esc(p.getHobbies()) %></td>
            <td><%= esc(p.getIntroduction()) %></td>
            <td class="actions">
                <!-- OPTION B: EDIT -->
                <a class="btn-edit"
                   href="ProfileServlet?action=edit&studentID=<%= URLEncoder.encode(p.getStudentID(), "UTF-8") %>">Edit</a>

                <!-- OPTION C: DELETE -->
                <form action="ProfileServlet" method="post"
                      onsubmit="return confirm('Delete profile <%= esc(p.getStudentID()) %>?');">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="studentID" value="<%= esc(p.getStudentID()) %>">
                    <button type="submit" class="btn-delete">Delete</button>
                </form>
            </td>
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