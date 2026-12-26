<%-- 
    Document   : publication
    Created on : Dec 25, 2026, 4:40:46 PM
    Author     : User
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Publication Page</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
        <style>
            /* Reset & Base Styles */
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: Arial, Helvetica, sans-serif;
        }

        body {
            background-color: #f4f6f9;
            color: #333;
        }

        /* Top Navigation Bar */
        .navbar {
            background-color: #1a365d;
            color: #ffffff;
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 14px 32px;
        }

        .navbar .brand {
            font-size: 18px;
            font-weight: bold;
            letter-spacing: 0.3px;
        }

        .navbar .nav-links a {
            color: #e2e8f0;
            text-decoration: none;
            margin-left: 22px;
            font-size: 14px;
            transition: color 0.2s;
        }

        .navbar .nav-links a:hover {
            color: #ffffff;
        }

        /* Main Page Container */
        .container {
            max-width: 1000px;
            margin: 40px auto;
            background-color: #ffffff;
            padding: 36px 40px;
            border-radius: 6px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
        }

        /* Admin Badge */
        .badge-admin {
            display: inline-block;
            background-color: #9b1c31;
            color: #ffffff;
            font-size: 12px;
            font-weight: bold;
            padding: 4px 12px;
            border-radius: 12px;
            margin-bottom: 14px;
        }

        /* Page Heading */
        h1 {
            color: #1a365d;
            font-size: 28px;
            margin-bottom: 24px;
        }

        /* Table Styles */
        table {
            width: 100%;
            border-collapse: collapse;
            border: 1px solid #e2e8f0;
        }

        thead th {
            background-color: #eef2f7;
            color: #1a202c;
            text-align: left;
            font-size: 14px;
            font-weight: bold;
            padding: 12px 14px;
            border: 1px solid #e2e8f0;
        }

        tbody td {
            padding: 14px;
            font-size: 14px;
            border: 1px solid #e2e8f0;
            vertical-align: middle;
        }

        /* Status Dropdown */
        .status-select {
            padding: 7px 10px;
            font-size: 13px;
            border: 1px solid #cbd5e0;
            border-radius: 4px;
            background-color: #ffffff;
            color: #1a202c;
            min-width: 130px;
            cursor: pointer;
        }

        /* Action Buttons */
        .action-group {
            display: flex;
            gap: 6px;
        }

        .btn {
            background-color: #1a365d;
            color: #ffffff;
            border: none;
            padding: 8px 16px;
            font-size: 13px;
            font-weight: bold;
            border-radius: 4px;
            cursor: pointer;
            transition: background-color 0.2s;
        }

        .btn:hover {
            background-color: #2c5282;
        }
            
        </style>
    </head>
    <body>

        <!-- Includes your existing WEB-INF/jspf/header.jspf -->
        <%@ include file="/WEB-INF/jspf/header.jspf" %>

        <!-- Main Content -->
        <div class="container">
            <span class="badge-admin">Admin</span>
            <h1>Update Publication Status</h1>

            <table>
                <thead>
                    <tr>
                        <th>Project</th>
                        <th>Student</th>
                        <th>Final Score</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <!-- Row 1 (Sample Data) -->
                    <tr>
                        <td>Smart Attendance System</td>
                        <td>Ahmad Faiz</td>
                        <td>80.0</td>
                        <td>
                            <form id="form-1" action="${pageContext.request.contextPath}/admin/publication" method="post">
                                <input type="hidden" name="projectId" value="1">
                                <select name="status" class="status-select">
                                    <option value="PENDING">PENDING</option>
                                    <option value="PUBLISHED" selected>PUBLISHED</option>
                                    <option value="HIDDEN">HIDDEN</option>
                                </select>
                            </form>
                        </td>
                        <td>
                            <div class="action-group">
                                <button type="submit" form="form-1" name="action" value="update" class="btn">Update</button>
                                <button type="submit" form="form-1" name="action" value="delete" class="btn" onclick="return confirm('Are you sure you want to delete this project?');">Delete</button>
                            </div>
                        </td>
                    </tr>

                    <!-- Row 2 (Sample Data) -->
                    <tr>
                        <td>Campus Chatbot</td>
                        <td>Nur Aisyah</td>
                        <td>85.5</td>
                        <td>
                            <form id="form-2" action="${pageContext.request.contextPath}/admin/publication" method="post">
                                <input type="hidden" name="projectId" value="2">
                                <select name="status" class="status-select">
                                    <option value="PENDING" selected>PENDING</option>
                                    <option value="PUBLISHED">PUBLISHED</option>
                                    <option value="HIDDEN">HIDDEN</option>
                                </select>
                            </form>
                        </td>
                        <td>
                            <div class="action-group">
                                <button type="submit" form="form-2" name="action" value="update" class="btn">Update</button>
                                <button type="submit" form="form-2" name="action" value="delete" class="btn" onclick="return confirm('Are you sure you want to delete this project?');">Delete</button>
                            </div>
                        </td>
                    </tr>

                    <!-- Row 3 (Sample Data) -->
                    <tr>
                        <td>Halal Food Finder</td>
                        <td>Wei Jie</td>
                        <td>72.0</td>
                        <td>
                            <form id="form-3" action="${pageContext.request.contextPath}/admin/publication" method="post">
                                <input type="hidden" name="projectId" value="3">
                                <select name="status" class="status-select">
                                    <option value="PENDING" selected>PENDING</option>
                                    <option value="PUBLISHED">PUBLISHED</option>
                                    <option value="HIDDEN">HIDDEN</option>
                                </select>
                            </form>
                        </td>
                        <td>
                            <div class="action-group">
                                <button type="submit" form="form-3" name="action" value="update" class="btn">Update</button>
                                <button type="submit" form="form-3" name="action" value="delete" class="btn" onclick="return confirm('Are you sure you want to delete this project?');">Delete</button>
                            </div>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>

    </body>
</html>
