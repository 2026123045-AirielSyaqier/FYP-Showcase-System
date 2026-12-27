<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Grade <c:out value="${project.title}"/></title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@include file="/WEB-INF/jspf/header.jspf"%>
<main>
  <p><a href="${pageContext.request.contextPath}/lecturer/grade">&larr; Back to all projects</a></p>
  <span class="role">Lecturer</span>
  <h1>Grade: <c:out value="${project.title}"/></h1>
  <p>Student: <c:out value="${project.fullName}"/> &middot; <c:out value="${project.domainName}"/> &middot; ${project.status}
     &middot; <a href="${pageContext.request.contextPath}/project?id=${project.projectId}">View project</a></p>

  <c:if test="${not empty message}">
    <p class="note" role="status"><c:out value="${message}"/></p>
  </c:if>
  <c:if test="${not empty error}">
    <p class="note" role="alert"><c:out value="${error}"/></p>
  </c:if>

  <%-- After a failed save, show what the lecturer typed; otherwise show their saved grade. --%>
  <c:set var="proto" value="${not empty error ? param.prototypeScore : myGrade.prototypeScore}"/>
  <c:set var="rep" value="${not empty error ? param.reportScore : myGrade.reportScore}"/>
  <c:set var="pres" value="${not empty error ? param.presentationScore : myGrade.presentationScore}"/>
  <c:set var="comm" value="${not empty error ? param.comments : myGrade.comments}"/>

  <form class="card" action="${pageContext.request.contextPath}/lecturer/grade" method="post">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="projectId" value="${project.projectId}">
    <label for="prototypeScore">Working prototype (40%)</label>
    <input type="number" id="prototypeScore" name="prototypeScore" min="0" max="100" step="0.01" required
           value="<c:out value='${proto}'/>">
    <label for="reportScore">Report (30%)</label>
    <input type="number" id="reportScore" name="reportScore" min="0" max="100" step="0.01" required
           value="<c:out value='${rep}'/>">
    <label for="presentationScore">Presentation (30%)</label>
    <input type="number" id="presentationScore" name="presentationScore" min="0" max="100" step="0.01" required
           value="<c:out value='${pres}'/>">
    <label for="comments">Comments (optional)</label>
    <textarea id="comments" name="comments" rows="4" maxlength="1000"><c:out value="${comm}"/></textarea>
    <p><strong>Final score: <span id="finalPreview">-</span></strong></p>
    <button type="submit">${empty myGrade ? 'Save Grade' : 'Update Grade'}</button>
  </form>
  <div class="note">Scores are out of 100. The final score is calculated and saved by the server; the preview above is only a guide.</div>

  <c:if test="${not empty myGrade}">
    <form action="${pageContext.request.contextPath}/lecturer/grade" method="post"
          onsubmit="return confirm('Delete your grade for this project?');">
      <input type="hidden" name="action" value="delete">
      <input type="hidden" name="projectId" value="${project.projectId}">
      <button type="submit">Delete my grade</button>
    </form>
  </c:if>
</main>
<script>
  (function () {
    var ids = ['prototypeScore', 'reportScore', 'presentationScore'];
    var weights = [40, 30, 30];
    function update() {
      var total = 0;
      for (var i = 0; i < ids.length; i++) {
        var v = parseFloat(document.getElementById(ids[i]).value);
        if (isNaN(v) || v < 0 || v > 100) {
          document.getElementById('finalPreview').textContent = '-';
          return;
        }
        total += v * weights[i];
      }
      document.getElementById('finalPreview').textContent = (Math.round(total) / 100).toFixed(2);
    }
    for (var i = 0; i < ids.length; i++) {
      document.getElementById(ids[i]).addEventListener('input', update);
    }
    update();
  })();
</script>
</body>
</html>
