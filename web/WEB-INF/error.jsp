<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Something went wrong</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<main style="max-width: 480px;">
  <div class="card">
    <h1>Sorry, something went wrong</h1>
    <p>The page could not be found or loaded.</p>
    <a class="btn" href="${pageContext.request.contextPath}/home">Back to home</a>
  </div>
</main>
</body>
</html>
