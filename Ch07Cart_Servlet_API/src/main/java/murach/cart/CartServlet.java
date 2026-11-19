package murach.cart;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import murach.business.Cart;
import murach.business.Product;
import murach.data.ProductDB;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        Cart cart = getCart(request);
        request.setAttribute("cart", cart);
        request.getRequestDispatcher("/WEB-INF/views/cart.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        Cart cart = getCart(request);
        String action = request.getParameter("action");
        String code = request.getParameter("code");

        if ("add".equals(action)) {
            Product product = ProductDB.getProduct(code);
            if (product != null) {
                cart.addItem(product);
            }
        }
        else if ("update".equals(action)) {
            try {
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                if (quantity >= 0 && quantity <= 999) {
                    cart.updateItem(code, quantity);
                } else {
                    request.setAttribute("message", "Enter a quantity from 0 to 999.");
                }
            } catch (NumberFormatException e) {
                request.setAttribute("message", "Please enter a valid quantity.");
            }

            if (request.getAttribute("message") != null) {
                doGet(request, response);
                return;
            }
        }
        else if ("remove".equals(action)) {
            cart.removeItem(code);
        }
        else if ("checkout".equals(action)) {
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp")
                   .forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private Cart getCart(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");

        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
}
