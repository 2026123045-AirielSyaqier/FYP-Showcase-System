<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Create Project Portfolio</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main>
  <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a><br>
  <span class="role student">Student</span>
  <h1>Create Project Portfolio</h1>
  <c:if test="${not empty error}">
    <p class="note" role="alert"><c:out value="${error}"/></p>
  </c:if>
  <form class="card" action="${pageContext.request.contextPath}/student/portfolio" method="post" enctype="multipart/form-data">
    <input type="hidden" name="action" value="create">
    <label for="title">Project Title</label>
    <input type="text" id="title" name="title" maxlength="150" required value="<c:out value='${param.title}'/>">
    <label for="domainId">Technology Domain</label>
    <select id="domainId" name="domainId">
      <c:forEach var="d" items="${domains}">
        <option value="${d.key}" ${param.domainId == d.key ? 'selected' : ''}><c:out value="${d.value}"/></option>
      </c:forEach>
    </select>
    <label for="description">Description / Pitch</label>
    <textarea id="description" name="description" rows="5" maxlength="2000"><c:out value="${param.description}"/></textarea>
    <label for="demoUrl">Demo URL</label>
    <input type="text" id="demoUrl" name="demoUrl" placeholder="https://" value="<c:out value='${param.demoUrl}'/>">
    <label for="githubUrl">GitHub URL</label>
    <input type="text" id="githubUrl" name="githubUrl" placeholder="https://github.com/..." value="<c:out value='${param.githubUrl}'/>">
    <label for="report">Screenshots / Report (PDF, up to 10 MB)</label>
    <input type="file" id="report" name="report" accept=".pdf">
    <button type="submit">Submit Portfolio</button>
  </form>
  <div class="note">Saved projects start as PENDING until the admin publishes them.</div>

  <h2>My Projects</h2>
  <table>
    <tr><th>Title</th><th>Domain</th><th>Status</th><th>Action</th></tr>
    <c:forEach var="p" items="${projects}">
      <tr>
        <td><c:out value="${p.title}"/></td>
        <td><c:out value="${p.domainName}"/></td>
        <td>${p.status}</td>
        <td>
          <c:choose>
            <c:when test="${p.status == 'PENDING'}">
              <form action="${pageContext.request.contextPath}/student/portfolio" method="post"
                    onsubmit="return confirm('Delete this project?');">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="projectId" value="${p.projectId}">
                <button type="submit">Delete</button>
              </form>
            </c:when>
            <c:otherwise>
              <button disabled style="opacity: .5; cursor: not-allowed;" title="Only pending projects can be deleted">Locked</button>
            </c:otherwise>
          </c:choose>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty projects}">
      <tr><td colspan="4">You have no projects yet. Submit your first one above.</td></tr>
    </c:if>
  </table>
  <div class="note">Students can only delete their own projects while the status is PENDING.</div>
</main>
</body>
</html>