<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title><c:out value="${project.title}"/> | FYP-Showcase</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main>
  <a class="back" href="${pageContext.request.contextPath}/gallery">&larr; Back to gallery</a>
  <h1><c:out value="${project.title}"/></h1>
  <span class="tag"><c:out value="${project.domainName}"/></span>
  <c:if test="${project.status != 'PUBLISHED'}">
    <span class="tag"><c:out value="${project.status}"/></span>
  </c:if>

  <div class="card">
    <div class="thumb cover big"><c:out value="${project.domainName}"/><img src="${pageContext.request.contextPath}/cover?id=${project.projectId}" alt="" onerror="this.remove()"></div>
    <p><strong>Student:</strong> <c:out value="${project.fullName}"/></p>
    <p><strong>Submitted:</strong> <fmt:formatDate value="${project.createdAt}" pattern="d MMM yyyy"/></p>
    <p><strong>Views:</strong> ${project.viewCount}</p>
    <h2>About the project</h2>
    <p><c:out value="${project.description}"/></p>
    <p>
      <c:if test="${hasReport}">
        <a class="btn" href="${pageContext.request.contextPath}/report?id=${project.projectId}" target="_blank">View report (PDF)</a>
      </c:if>
      <c:if test="${not empty project.demoUrl}">
        <a class="btn" href="<c:out value='${project.demoUrl}'/>" target="_blank" rel="noopener">Live demo</a>
      </c:if>
      <c:if test="${not empty project.githubUrl}">
        <a class="btn" href="<c:out value='${project.githubUrl}'/>" target="_blank" rel="noopener">GitHub</a>
      </c:if>
    </p>
  </div>

  <c:if test="${empty sessionScope.userId && project.status == 'PUBLISHED'}">
    <h2>Industry partners</h2>
    <form class="card" action="${pageContext.request.contextPath}/engage" method="post">
      <input type="hidden" name="projectId" value="${project.projectId}">
      <label for="company">Company</label>
      <input type="text" id="company" name="company" maxlength="100" required>
      <label for="email">Contact email</label>
      <input type="email" id="email" name="email" maxlength="100" required>
      <label for="sector">Industry sector</label>
      <input type="text" id="sector" name="sector" maxlength="100" required>
      <button type="submit" name="type" value="BOOKMARK">Bookmark</button>
      <button type="submit" name="type" value="CONTACT">I'm interested</button>
    </form>
  </c:if>

  <h2>FYP Score</h2>
  <div class="stats">
    <div class="card stat">
      <b>
        <c:choose>
          <c:when test="${empty averageScore}">-</c:when>
          <c:otherwise><fmt:formatNumber value="${averageScore}" minFractionDigits="2" maxFractionDigits="2"/></c:otherwise>
        </c:choose>
      </b>
      Final score
    </div>
    <div class="card stat"><b>${grades.size()}</b> Lecturer grade(s)</div>
  </div>
  <div class="note">Final score = prototype 40% + report 30% + presentation 30%, averaged over every lecturer who graded the project.</div>

  <c:if test="${showBreakdown && not empty grades}">
    <h2>Grade breakdown</h2>
    <table>
        <tr><th>Lecturer</th><th>Prototype /100<br>(weight 40%)</th><th>Report /100<br>(weight 30%)</th><th>Presentation /100<br>(weight 30%)</th><th>Final /100</th><th>Comments</th><th>Graded on</th></tr>
            <c:forEach var="g" items="${grades}">
              <tr>
                <td><c:out value="${g.lecturerName}"/></td>
                <td>${g.prototypeScore}</td>
                <td>${g.reportScore}</td>
                <td>${g.presentationScore}</td>
                <td><strong>${g.finalScore}</strong></td>
                <td><c:out value="${g.comments}"/></td>
                <td><fmt:formatDate value="${g.gradedAt}" pattern="d MMM yyyy"/></td>
              </tr>
            </c:forEach>
    </table>
  </c:if>

  <c:if test="${sessionScope.role == 'LECTURER'}">
    <p><a class="btn" href="${pageContext.request.contextPath}/lecturer/grade?id=${project.projectId}">Grade this project</a></p>
  </c:if>
</main>
<%@include file="/WEB-INF/jspf/footer.jspf"%>
</body>
</html>