<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Checkout</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/styles/main.css">
</head>
<body>
    <h1>Checkout</h1>
    <p>This is a classroom example. No payment is processed.</p>
    <form action="<%= request.getContextPath() %>/cart" method="get">
        <input type="submit" value="Back to Cart">
    </form>
</body>
</html>
