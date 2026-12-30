<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Project Gallery</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main>
  <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a><br>
  <span class="role guest">Guest</span>
  <h1>Project Gallery</h1>
  <form class="card" action="${pageContext.request.contextPath}/gallery" method="get">
    <label for="q">Search</label>
    <input type="text" id="q" name="q" value="<c:out value='${q}'/>" placeholder="Search projects by title or keyword...">
    <label for="domain">Filter by technology domain</label>
    <select id="domain" name="domain">
      <option value="">All</option>
      <c:forEach var="d" items="${domains}">
        <option value="<c:out value='${d}'/>" ${d == domain ? 'selected' : ''}><c:out value="${d}"/></option>
      </c:forEach>
    </select>
    <button type="submit">Search</button>
    <a class="btn" href="${pageContext.request.contextPath}/gallery">Clear</a>
  </form>
  
  <c:forEach var="d" items="${domainList}">
    <c:if test="${empty domain || d.domain_name == domain}">
      <p><span class="tag"><c:out value="${d.domain_name}"/></span> <c:out value="${d.description}"/></p>
    </c:if>
  </c:forEach>

  <p>${projects.size()} project(s) found.</p>
  <div class="grid">
    <c:forEach var="p" items="${projects}">
      <div class="card">
        <div class="thumb">Screenshot</div>
        <h3><c:out value="${p.title}"/></h3>
        <span class="tag"><c:out value="${p.domainName}"/></span>
        <p><c:out value="${p.description}"/></p>
        <p>Views: ${p.viewCount}</p>
        <p>Uploaded: <fmt:formatDate value="${p.createdAt}" pattern="d MMM yyyy"/></p>
        <a class="btn" href="${pageContext.request.contextPath}/project?id=${p.projectId}">View</a>
      </div>
    </c:forEach>
  </div>
  <c:if test="${empty projects}">
    <p>No projects match your search.</p>
  </c:if>
</main>
</body>
</html>
