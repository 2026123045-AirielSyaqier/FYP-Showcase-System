<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Publication Page</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<div class="container">
  <a class="back" href="${pageContext.request.contextPath}/admin/dashboard">&larr; Back to dashboard</a><br>
  <span class="badge-admin">Admin</span>
  <h1>Update Publication Status</h1>
  <table>
    <tr><th>Project</th><th>Student</th><th>Final Score</th><th>Status</th><th>Action</th></tr>
    <c:forEach var="p" items="${projects}">
      <tr>
        <td><c:out value="${p.title}"/></td>
        <td><c:out value="${p.fullName}"/></td>
        <td>
          <c:choose>
            <c:when test="${p.finalScore < 0}">Not graded</c:when>
            <c:otherwise><fmt:formatNumber value="${p.finalScore}" maxFractionDigits="1"/></c:otherwise>
          </c:choose>
        </td>
        <td>
          <form id="form-${p.projectId}" action="${pageContext.request.contextPath}/admin/publication" method="post">
            <input type="hidden" name="projectId" value="${p.projectId}">
            <select name="status" class="status-select">
              <option value="PENDING" ${p.status == 'PENDING' ? 'selected' : ''}>PENDING</option>
              <option value="PUBLISHED" ${p.status == 'PUBLISHED' ? 'selected' : ''}>PUBLISHED</option>
              <option value="HIDDEN" ${p.status == 'HIDDEN' ? 'selected' : ''}>HIDDEN</option>
            </select>
          </form>
        </td>
        <td>
          <div class="action-group">
            <button type="submit" form="form-${p.projectId}" name="action" value="update">Update</button>
            <button type="submit" class="danger" form="form-${p.projectId}" name="action" value="delete"
                    onclick="return confirm('Are you sure you want to delete this project?');">Delete</button>
          </div>
        </td>
      </tr>
    </c:forEach>
  </table>
</div>
  <%@include file="/WEB-INF/jspf/footer.jspf"%>
</body>
</html>