<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Login | FYP-Showcase</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main style="max-width: 420px;">
  <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a><br>
  <h1>Log in</h1>
  <c:if test="${not empty error}">
    <p class="note" role="alert"><c:out value="${error}"/></p>
  </c:if>
  <form class="card" action="${pageContext.request.contextPath}/login" method="post">
    <label for="role">Log in as</label>
    <select id="role" name="role" required>
      <option value="">Choose your role</option>
      <option value="STUDENT" ${role == 'STUDENT' ? 'selected' : ''}>Student</option>
      <option value="LECTURER" ${role == 'LECTURER' ? 'selected' : ''}>Lecturer</option>
      <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>Admin</option>
    </select>
    <label for="email">Email</label>
    <input type="email" id="email" name="email" value="<c:out value='${email}'/>" required autofocus>
    <label for="password">Password</label>
    <input type="password" id="password" name="password" required>
    <label><input type="checkbox" style="width:auto"onchange="var on=this.checked; this.form.querySelectorAll('[name=password],[name=confirm]').forEach(function(f){f.type=on?'text':'password';});"> Show password</label>
    <button type="submit">Log in</button>
  </form>
    <p>New student? <a href="${pageContext.request.contextPath}/register">Create an account</a></p>
  <c:if test="${param.registered == '1'}">
    <p class="note" role="status">Account created. You can log in now.</p>
  </c:if>
  <p>Just browsing? <a href="${pageContext.request.contextPath}/gallery">View the gallery</a>. No account needed.</p>
</main>
</body>
</html>