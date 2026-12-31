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
<main class="gallery-page">
  <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a><br>
  <span class="role guest">Guest</span>
  <h1>Project Gallery</h1>

  <form class="card filter-bar" action="${pageContext.request.contextPath}/gallery" method="get">
    <div>
      <label for="q">Search</label>
      <input type="text" id="q" name="q" value="<c:out value='${q}'/>" placeholder="Title or keyword...">
    </div>
    <div>
      <label for="domain">Technology domain</label>
      <select id="domain" name="domain">
        <option value="">All</option>
        <c:forEach var="d" items="${domains}">
          <option value="<c:out value='${d}'/>" ${d == domain ? 'selected' : ''}><c:out value="${d}"/></option>
        </c:forEach>
      </select>
    </div>
    <button type="submit">Search</button>
    <a class="btn" href="${pageContext.request.contextPath}/gallery">Clear</a>
  </form>

  <div class="domain-grid">
    <c:forEach var="d" items="${domainList}">
      <c:url var="link" value="/gallery">
        <c:param name="domain" value="${d.domain_name}"/>
      </c:url>
      <a class="card domain-card ${d.domain_name == domain ? 'selected' : ''}" href="${link}">
        <strong><c:out value="${d.domain_name}"/></strong>
        <span><c:out value="${d.description}"/></span>
      </a>
    </c:forEach>
  </div>

  <p>${projects.size()} project(s) found.</p>
  <div class="grid">
    <c:forEach var="p" items="${projects}">
      <div class="card project-card">
        <div class="thumb cover"><c:out value="${p.domainName}"/><img src="${pageContext.request.contextPath}/cover?id=${p.projectId}" alt="" onerror="this.remove()"></div>
        <h3><c:out value="${p.title}"/></h3>
        <p><c:out value="${p.description}"/></p>
        <p class="meta">${p.viewCount} views &middot; <fmt:formatDate value="${p.createdAt}" pattern="d MMM yyyy"/></p>
        <a class="btn" href="${pageContext.request.contextPath}/project?id=${p.projectId}">View</a>
      </div>
    </c:forEach>
  </div>
  <c:if test="${empty projects}">
    <p>No projects match your search.</p>
  </c:if>
</main>
<%@include file="/WEB-INF/jspf/footer.jspf"%>
</body>
</html>
