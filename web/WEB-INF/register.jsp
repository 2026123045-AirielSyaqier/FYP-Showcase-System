<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Register | FYP-Showcase</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main style="max-width: 420px;">
  <a class="back" href="${pageContext.request.contextPath}/login">&larr; Back to login</a><br>
  <span class="role student">Student</span>
  <h1>Create account</h1>
  <c:if test="${not empty error}">
    <p class="note" role="alert"><c:out value="${error}"/></p>
  </c:if>
  <form class="card" action="${pageContext.request.contextPath}/register" method="post">
    <label for="fullName">Full name</label>
    <input type="text" id="fullName" name="fullName" maxlength="100" required value="<c:out value='${param.fullName}'/>">
    <label for="matricNo">Matric number</label>
    <input type="text" id="matricNo" name="matricNo" maxlength="20" required value="<c:out value='${param.matricNo}'/>">
    <label for="email">Email</label>
    <input type="email" id="email" name="email" maxlength="100" required value="<c:out value='${param.email}'/>">
    <label for="password">Password (at least 8 characters)</label>
    <input type="password" id="password" name="password" minlength="8" required>
    <label for="confirm">Confirm password</label>
    <input type="password" id="confirm" name="confirm" minlength="8" required>
    <label><input type="checkbox" style="width:auto"onchange="var on=this.checked; this.form.querySelectorAll('[name=password],[name=confirm]').forEach(function(f){f.type=on?'text':'password';});"> Show password</label>
    <button type="submit">Register</button>
  </form>
</main>
</body>
</html>