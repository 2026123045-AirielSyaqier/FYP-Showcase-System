<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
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
<main class="account-page">
  <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a>
  <div class="card profile">
    <div class="avatar"><c:out value="${fn:toUpperCase(fn:substring(name, 0, 1))}"/></div>
    <div>
      <h1><c:out value="${name}"/></h1>
      <p>${role} &middot; ID <c:out value="${empty number ? '-' : number}"/> &middot; Member since <fmt:formatDate value="${since}" pattern="d MMM yyyy"/></p>
    </div>
  </div>
  <form action="${pageContext.request.contextPath}/account" method="post">
    <div class="account-grid">
      <div class="card">
        <h2>Profile</h2>
        <label for="fullName">Full name</label>
        <input type="text" id="fullName" name="fullName" maxlength="100" required value="<c:out value='${name}'/>">
        <label for="email">Email</label>
        <input type="email" id="email" name="email" maxlength="100" required value="<c:out value='${email}'/>">
      </div>
      <div class="card">
        <h2>Password</h2>
        <label for="password">New password (optional)</label>
        <input type="password" id="password" name="password">
        <label for="confirm">Confirm new password</label>
        <input type="password" id="confirm" name="confirm">
      </div>
    </div>
    <div class="card" style="margin-top: 16px;">
      <label for="current">Current password (required to save)</label>
      <input type="password" id="current" name="current" required>
      <button type="submit">Save changes</button>
    </div>
  </form>
</main>
    <%@include file="/WEB-INF/jspf/footer.jspf"%>
</body>
</html>