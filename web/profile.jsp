<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%!
    // Escapes HTML special characters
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
    <title>Profile Details</title>
    <style>
        body { font-family: Arial, sans-serif; background:#eef2f7; padding:30px; }
        .container { background:white; max-width:700px; margin:auto;
                     padding:35px; border-radius:18px;
                     box-shadow:0 4px 15px rgba(0,0,0,0.08); }
        h1 { text-align:center; color:#234e70; font-size:42px; margin-bottom:25px; }
        .message { text-align:center; font-weight:bold; margin-bottom:15px; }
        .success { color:#28a745; }
        .error { color:#dc3545; }
        .row { padding:14px 0; border-bottom:1px solid #eee; }
        .label { font-weight:bold; color:#444; display:block; margin-bottom:4px; }
        .value { color:#222; }
        .buttons { display:flex; gap:15px; margin-top:25px; }
        .buttons a { flex:1; text-align:center; padding:16px; color:white;
                     text-decoration:none; font-weight:bold; font-size:20px;
                     border-radius:8px; }
        .btn-create { background:#234e70; }
        .btn-view { background:#28a745; }
    </style>
</head>
<body>
<div class="container">

    <h1>Profile Details</h1>

    <% if (request.getAttribute("message") != null) { %>
        <p class="message success"><%= esc(request.getAttribute("message")) %></p>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <p class="message error"><%= esc(request.getAttribute("error")) %></p>
    <% } %>

    <div class="row">
        <span class="label">Name</span>
        <span class="value"><%= esc(request.getAttribute("name")) %></span>
    </div>
    <div class="row">
        <span class="label">Student ID</span>
        <span class="value"><%= esc(request.getAttribute("studentID")) %></span>
    </div>
    <div class="row">
        <span class="label">Programme</span>
        <span class="value"><%= esc(request.getAttribute("programme")) %></span>
    </div>
    <div class="row">
        <span class="label">Email</span>
        <span class="value"><%= esc(request.getAttribute("email")) %></span>
    </div>
    <div class="row">
        <span class="label">Hobbies</span>
        <span class="value"><%= esc(request.getAttribute("hobbies")) %></span>
    </div>
    <div class="row">
        <span class="label">Short Self-Introduction</span>
        <span class="value"><%= esc(request.getAttribute("introduction")) %></span>
    </div>

    <div class="buttons">
        <a href="index.html" class="btn-create">Create Another</a>
        <a href="ProfileServlet?action=view" class="btn-view">View All Profiles</a>
    </div>

</div>
</body>
</html>