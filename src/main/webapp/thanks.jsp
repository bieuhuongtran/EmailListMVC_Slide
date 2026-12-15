<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thanks for joining</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
</head>
<body>
    <main class="container">
        <h1>Thanks for joining our email list</h1>
        <p>Here is the information you entered:</p>
        <p><strong>Email:</strong> <c:out value="${user.email}"/></p>
        <p><strong>First Name:</strong> <c:out value="${user.firstName}"/></p>
        <p><strong>Last Name:</strong> <c:out value="${user.lastName}"/></p>
        <p>Your information has been saved to the email list.</p>
        <form action="${pageContext.request.contextPath}/emailList" method="get">
            <input type="hidden" name="action" value="join">
            <input type="submit" value="Return">
        </form>
    </main>
</body>
</html>
