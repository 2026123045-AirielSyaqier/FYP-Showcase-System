<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>My Account</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main style="max-width: 420px;">
  <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a>
  <h1>My Account</h1>
  <form class="card" action="${pageContext.request.contextPath}/account" method="post">
    <p><strong>Role:</strong> ${role}<br><strong>ID number:</strong> <c:out value="${empty number ? '-' : number}"/></p>
    <p><strong>Member since:</strong> <fmt:formatDate value="${since}" pattern="d MMM yyyy"/></p>
    <label>Full name</label><input type="text" name="fullName" maxlength="100" required value="<c:out value='${name}'/>">
    <label>Email</label><input type="email" name="email" maxlength="100" required value="<c:out value='${email}'/>">
    <label>New password (leave blank to keep it)</label><input type="password" name="password">
    <label>Confirm new password</label><input type="password" name="confirm">
    <label>Current password (required to save)</label><input type="password" name="current" required>
    <button type="submit">Save changes</button>
  </form>
</main>
</body>
</html>