<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - FYP-Showcase</title>
   <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
   <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dashboard.css?v=1">
</head>
<body>

    <%@ include file="/WEB-INF/jspf/header.jspf" %>

    <main class="container">
        <a class="back" href="${pageContext.request.contextPath}/home">&larr; Back to home</a><br>
        <h1 class="page-title">Dashboard</h1>
        
        <a class="btn export" href="${pageContext.request.contextPath}/admin/export">Export CSV</a>

        <c:if test="${not empty errorMessage}">
            <div class="alert-error">
                <c:out value="${errorMessage}" />
            </div>
        </c:if>

        <section class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-value">
                    <fmt:formatNumber value="${empty publishedCount ? 0 : publishedCount}" />
                </div>
                <div class="kpi-label">Published Projects</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-value">
                    <fmt:formatNumber value="${empty totalViews ? 0 : totalViews}" />
                </div>
                <div class="kpi-label">Total Views</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-value">
                    <fmt:formatNumber value="${empty engagedPartners ? 0 : engagedPartners}" />
                </div>
                <div class="kpi-label">Industry Partners Engaged</div>
            </div>
        </section>
               
        <%@ include file="/WEB-INF/jspf/extras-top.jspf" %>

        <section class="card">
            <h2>Most Viewed Projects</h2>
            <c:choose>
                <c:when test="${empty mostViewedProjects}">
                    <p class="empty-text">No published projects found.</p>
                </c:when>
                <c:otherwise>
                    <div class="bar-list">
                        <c:forEach var="proj" items="${mostViewedProjects}">
                            <div class="bar-row">
                                <span class="bar-label"><c:out value="${proj.title}" /></span>
                                <div class="bar-track">
                                    <div class="bar-fill" style="width: ${proj.percent}%;"></div>
                                    <span class="bar-value">
                                        <fmt:formatNumber value="${proj.views}" />
                                    </span>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <h2>Projects by Technology Domain</h2>
            <c:choose>
                <c:when test="${empty domainStats}">
                    <p class="empty-text">No technology domains found.</p>
                </c:when>
                <c:otherwise>
                    <div class="bar-list">
                        <c:forEach var="dom" items="${domainStats}">
                            <div class="bar-row">
                                <span class="bar-label"><c:out value="${dom.name}" /></span>
                                <div class="bar-track">
                                    <div class="bar-fill" style="width: ${dom.percent}%;"></div>
                                    <span class="bar-value">
                                        <fmt:formatNumber value="${dom.count}" />
                                    </span>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <h2>Industry Engagement</h2>
            <c:choose>
                <c:when test="${empty industryEngagements}">
                    <p class="empty-text">No industry engagement records found.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Company</th>
                                    <th>Views</th>
                                    <th>Bookmarks</th>
                                    <th>Interested</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="eng" items="${industryEngagements}">
                                    <tr>
                                        <td><c:out value="${eng.company}" /></td>
                                        <td><fmt:formatNumber value="${eng.views}" /></td>
                                        <td><fmt:formatNumber value="${eng.bookmarks}" /></td>
                                        <td><fmt:formatNumber value="${eng.contacts}" /></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
        <%@ include file="/WEB-INF/jspf/extras-bottom.jspf" %>
    </main>
    <%@include file="/WEB-INF/jspf/footer.jspf"%>
</body>
</html>