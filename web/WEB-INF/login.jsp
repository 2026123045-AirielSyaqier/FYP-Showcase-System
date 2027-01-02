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
<main class="login-page">
  <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a>

  <c:if test="${not empty error}">
    <p class="note" role="alert"><c:out value="${error}"/></p>
  </c:if>
  <c:if test="${param.registered == '1'}">
    <p class="note" role="status">Account created. You can log in now.</p>
  </c:if>

  <div class="card login-card">
    <h1>Welcome back</h1>
    <p class="sub">Log in to FYP-Showcase</p>

    <form action="${pageContext.request.contextPath}/login" method="post">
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

      <div class="login-options">
        <label>
          <input type="checkbox" onchange="this.form.password.type = this.checked ? 'text' : 'password';">
          Show password
        </label>
        <a href="mailto:fypshowcase.support@example.com?subject=Password%20reset">Forgot password?</a>
      </div>

      <button type="submit">Log in</button>
    </form>

    <div class="login-links">
      <p>New student? <a href="${pageContext.request.contextPath}/register">Create an account</a></p>
      <p>Just browsing? <a href="${pageContext.request.contextPath}/gallery">View the gallery</a></p>
    </div>
  </div>
</main>
</body>
</html>