package murach.email;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import murach.business.User;
import murach.data.UserDB;

public class EmailListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        String action = request.getParameter("action");
        if (action == null || "join".equals(action)) {
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }
        if (!"add".equals(action)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action");
            return;
        }

        String firstName = clean(request.getParameter("firstName"));
        String lastName = clean(request.getParameter("lastName"));
        String email = clean(request.getParameter("email"));
        request.setAttribute("firstName", firstName);
        request.setAttribute("lastName", lastName);
        request.setAttribute("email", email);

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
            showFormError(request, response, "Please enter your first name, last name, and email.");
            return;
        }
        if (firstName.length() > 100 || lastName.length() > 100 || email.length() > 254
                || !EMAIL.matcher(email).matches()) {
            showFormError(request, response, "Please enter a valid email and names no longer than 100 characters.");
            return;
        }

        User user = new User(firstName, lastName, email);
        try {
            if (!UserDB.insert(user)) {
                showFormError(request, response, "That email address is already registered.");
                return;
            }
        } catch (SQLException | IllegalStateException ex) {
            getServletContext().log("Email subscription save failed", ex);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "The email list is temporarily unavailable. Please try again later.");
            return;
        }

        request.setAttribute("user", user);
        request.getRequestDispatcher("/thanks.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    public void destroy() {
        UserDB.close();
        super.destroy();
    }

    private void showFormError(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
