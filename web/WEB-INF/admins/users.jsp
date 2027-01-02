<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Add Lecturer</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main style="max-width: 420px;">
  <a class="back" href="${pageContext.request.contextPath}/admin/dashboard">&larr; Back to dashboard</a><br>
  <span class="role admin">Admin</span>
  <h1>Add Lecturer</h1>
  <form class="card" action="${pageContext.request.contextPath}/admin/users" method="post">
    <label for="fullName">Full name</label>
    <input type="text" id="fullName" name="fullName" required>
    <label for="staffNo">Staff number</label>
    <input type="text" id="staffNo" name="staffNo" required>
    <label for="email">Email</label>
    <input type="email" id="email" name="email" required>
    <label for="password">Temporary password (at least 8 characters)</label>
    <input type="password" id="password" name="password" required>
    <button type="submit">Create account</button>
  </form>
      <h2>Reset a Password</h2>
  <form class="card" action="${pageContext.request.contextPath}/admin/users" method="post"
        onsubmit="return confirm('Reset the password for this account?');">
    <input type="hidden" name="action" value="reset">
    <label for="resetEmail">Student or lecturer email</label>
    <input type="email" id="resetEmail" name="email" required>
    <label for="resetPassword">Temporary password (at least 8 characters)</label>
    <input type="password" id="resetPassword" name="password" minlength="8" required>
    <button type="submit">Reset password</button>
  </form>
</main>
<%@include file="/WEB-INF/jspf/footer.jspf"%>
</body>
</html>
