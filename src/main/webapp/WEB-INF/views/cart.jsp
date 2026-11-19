<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="murach.business.Cart, murach.business.LineItem" %>
<%
    Cart cart = (Cart) request.getAttribute("cart");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Your cart</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/styles/main.css">
</head>
<body>
    <h1>Your cart</h1>

    <% if (request.getAttribute("message") != null) { %>
        <p class="message"><%= request.getAttribute("message") %></p>
    <% } %>

    <% if (cart.getItems().isEmpty()) { %>
        <p>Your cart is empty.</p>
    <% } else { %>
        <table>
            <tr>
                <th>Quantity</th>
                <th>Description</th>
                <th>Price</th>
                <th>Amount</th>
                <th></th>
            </tr>
            <% for (LineItem item : cart.getItems()) { %>
            <tr>
                <td>
                    <form action="<%= request.getContextPath() %>/cart" method="post">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="code" value="<%= item.getProduct().getCode() %>">
                        <input type="number" name="quantity" min="0" max="999"
                               value="<%= item.getQuantity() %>">
                        <input type="submit" value="Update">
                    </form>
                </td>
                <td><%= item.getProduct().getDescription() %></td>
                <td class="price"><%= item.getProduct().getPriceFormatted() %></td>
                <td class="price"><%= item.getAmountFormatted() %></td>
                <td>
                    <form action="<%= request.getContextPath() %>/cart" method="post">
                        <input type="hidden" name="action" value="remove">
                        <input type="hidden" name="code" value="<%= item.getProduct().getCode() %>">
                        <input type="submit" value="Remove Item">
                    </form>
                </td>
            </tr>
            <% } %>
        </table>
        <p>To change the quantity, enter the new quantity and click on the Update button.</p>
    <% } %>

    <form class="navigation" action="<%= request.getContextPath() %>/" method="get">
        <input type="submit" value="Continue Shopping">
    </form>
    <form class="navigation" action="<%= request.getContextPath() %>/cart" method="post">
        <input type="hidden" name="action" value="checkout">
        <input type="submit" value="Checkout">
    </form>
</body>
</html>
