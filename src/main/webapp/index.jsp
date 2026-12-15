<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Join our email list</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
</head>
<body>
    <main class="container">
        <h1>Join our email list</h1>
        <p>Enter your name and email address below.</p>
        <c:if test="${not empty errorMessage}">
            <p role="alert" class="error"><c:out value="${errorMessage}"/></p>
        </c:if>
        <form action="${pageContext.request.contextPath}/emailList" method="post">
            <input type="hidden" name="action" value="add">
            <label for="email">Email:</label>
            <input id="email" type="email" name="email" maxlength="254" required value="<c:out value='${email}'/>"><br>
            <label for="firstName">First Name:</label>
            <input id="firstName" type="text" name="firstName" maxlength="100" required value="<c:out value='${firstName}'/>"><br>
            <label for="lastName">Last Name:</label>
            <input id="lastName" type="text" name="lastName" maxlength="100" required value="<c:out value='${lastName}'/>"><br>
            <label>&nbsp;</label>
            <input type="submit" value="Join Now" id="submit">
        </form>
        <p><a href="${pageContext.request.contextPath}/survey">Take our Survey</a></p>
    </main>
</body>
</html>
