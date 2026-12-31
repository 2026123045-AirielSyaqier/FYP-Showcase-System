<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>FYP-Showcase | Final Year Project &amp; Innovation Repository</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>

<section class="hero">
  <div class="hero-inner">
    <h1>Where Final Year Projects Meet Industry</h1>
    <p>Discover innovative projects from our final-year students, pitched to lecturers and industry partners.</p>
    <form class="hero-search" action="${pageContext.request.contextPath}/gallery" method="get">
      <input type="text" name="q" placeholder="Search projects by title or keyword..." style="color:#1c2533; -webkit-text-fill-color:#1c2533;">
      <button type="submit">Search</button>
    </form>
    <div class="hero-links">
      <a class="btn btn-light" href="${pageContext.request.contextPath}/gallery">Browse All Projects</a>
    </div>
  </div>
</section>

<main>
  <div class="stats">
    <c:forEach var="s" items="${stats}">
      <div class="card stat"><b>${s.value}</b>${s.key}</div>
    </c:forEach>
  </div>

  <h2>Featured Projects</h2>
  <div class="grid">
    <c:forEach var="p" items="${featured}">
      <div class="card">
        <div class="thumb cover"><c:out value="${p.domainName}"/><img src="${pageContext.request.contextPath}/cover?id=${p.projectId}" alt="" onerror="this.remove()"></div>
        <h3><c:out value="${p.title}"/></h3>
        <span class="tag"><c:out value="${p.domainName}"/></span>
        <p><c:out value="${p.description}"/></p>
        <p>Views: ${p.viewCount}</p>
        <a class="btn" href="${pageContext.request.contextPath}/project?id=${p.projectId}">View Project</a>
      </div>
    </c:forEach>
  </div>

  <h2>Browse by Technology</h2>
  <div class="card domains">
    <c:forEach var="d" items="${domains}">
      <c:url var="domainUrl" value="/gallery"><c:param name="domain" value="${d}"/></c:url>
      <a class="tag tag-lg" href="${domainUrl}"><c:out value="${d}"/></a>
    </c:forEach>
  </div>

  <h2>Who Is It For?</h2>
  <div class="grid grid-4">
    <div class="card"><span class="role student">Students</span><h3>Showcase your work</h3><p>Build your portfolio and pitch your project to lecturers and industry.</p><a class="btn" href="${pageContext.request.contextPath}/login">Student Login</a></div>
    <div class="card"><span class="role lecturer">Lecturers</span><h3>Review and grade</h3><p>Explore student projects and submit grades for each project.</p><a class="btn" href="${pageContext.request.contextPath}/login">Lecturer Login</a></div>
    <div class="card"><span class="role guest">Industry &amp; Guests</span><h3>Discover talent</h3><p>Browse published projects. No account needed.</p><a class="btn" href="${pageContext.request.contextPath}/gallery">Browse Projects</a></div>
    <div class="card"><span class="role admin">Administrators</span><h3>Manage the site</h3><p>Publish approved projects and track engagement.</p><a class="btn" href="${pageContext.request.contextPath}/login">Admin Login</a></div>
  </div>

  <h2>How It Works</h2>
  <div class="steps">
    <div class="step"><span class="step-no">1</span><div><span class="t">Submit</span><span class="d">Students upload their portfolio</span></div></div>
    <div class="step"><span class="step-no">2</span><div><span class="t">Evaluate</span><span class="d">Lecturers review and grade</span></div></div>
    <div class="step"><span class="step-no">3</span><div><span class="t">Publish</span><span class="d">Approved projects go public</span></div></div>
    <div class="step"><span class="step-no">4</span><div><span class="t">Discover</span><span class="d">Industry explores and connects</span></div></div>
  </div>
</main>

<%@include file="/WEB-INF/jspf/footer.jspf"%>
</body>
</html>
