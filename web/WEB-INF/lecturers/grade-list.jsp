<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Grade Projects</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main>
  <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a><br>
  <span class="role lecturer">Lecturer</span>
  <h1>Grade Projects</h1>
  <c:if test="${not empty message}">
    <p class="note" role="status"><c:out value="${message}"/></p>
  </c:if>
  <table>
    <tr><th>Project</th><th>Student</th><th>Domain</th><th>Status</th><th>My Final Score</th><th>Action</th></tr>
    <c:forEach var="p" items="${projects}">
      <tr>
        <td><a href="${pageContext.request.contextPath}/project?id=${p.projectId}"><c:out value="${p.title}"/></a></td>
        <td><c:out value="${p.fullName}"/></td>
        <td><c:out value="${p.domainName}"/></td>
        <td>${p.status}</td>
        <td>
          <c:choose>
            <c:when test="${p.finalScore < 0}">Not graded</c:when>
            <c:otherwise><fmt:formatNumber value="${p.finalScore}" minFractionDigits="2" maxFractionDigits="2"/></c:otherwise>
          </c:choose>
        </td>
        <td>
          <div class="action-group">
            <a class="btn" href="${pageContext.request.contextPath}/lecturer/grade?id=${p.projectId}">
              ${p.finalScore < 0 ? 'Grade' : 'Edit'}
            </a>
            <c:if test="${p.finalScore >= 0}">
              <form action="${pageContext.request.contextPath}/lecturer/grade" method="post"
                    onsubmit="return confirm('Delete your grade for this project?');">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="projectId" value="${p.projectId}">
                <button type="submit">Delete</button>
              </form>
            </c:if>
          </div>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty projects}">
      <tr><td colspan="6">There are no projects to grade yet.</td></tr>
    </c:if>
  </table>
  <div class="note">You can only edit or delete your own grades. Other lecturers' grades stay unchanged.</div>
</main>
  <%@include file="/WEB-INF/jspf/footer.jspf"%>
</body>
</html>
