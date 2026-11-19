<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="murach.data.ProductDB, murach.business.Product" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>CD list</title>
    <link rel="stylesheet" href="styles/main.css">
</head>
<body>
    <h1>CD list</h1>
    <table>
        <tr>
            <th>Description</th>
            <th>Price</th>
            <th></th>
        </tr>
        <% for (Product product : ProductDB.getProducts()) { %>
        <tr>
            <td><%= product.getDescription() %></td>
            <td class="price"><%= product.getPriceFormatted() %></td>
            <td>
                <form action="cart" method="post">
                    <input type="hidden" name="action" value="add">
                    <input type="hidden" name="code" value="<%= product.getCode() %>">
                    <input type="submit" value="Add To Cart">
                </form>
            </td>
        </tr>
        <% } %>
    </table>
</body>
</html>
