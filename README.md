# Ch07Cart - Shopping Cart (Servlet API)

A small Java Servlet / JSP project reproducing the **CD list** and **Your cart** pages in the exercise screenshot.

## Required software
- JDK 17 or newer
- Maven 3.9+
- Apache Tomcat **9** (`javax.servlet.*`), not Tomcat 10+ (`jakarta.servlet.*`)

## Run locally (Windows PowerShell)

Open PowerShell in this project folder:

```powershell
mvn clean package
```

Copy `target\ch07cart.war` into your Tomcat 9 `webapps` folder and start Tomcat:

```powershell
cd C:\apache-tomcat-9.0.123\bin
.\catalina.bat run
```

Replace the Tomcat path above with your installed location.

Then open `http://localhost:8080/ch07cart/`.

## Test the functions

1. Click **Add To Cart** for the first CD: `/ch07cart/cart` shows quantity `1`, price `$14.95`, amount `$14.95`.
2. Click **Continue Shopping** and add the second CD: two rows should appear.
3. Enter quantity `3` for the first CD and click **Update**: its amount changes to `$44.85`.
4. Click **Remove Item**: that CD disappears from your cart.
5. Enter quantity `0` and click **Update**: that CD is removed.
6. Click **Checkout**: the demo-only checkout page appears (there is no payment processing).

## Source structure

- `murach.business.Product`: product data
- `murach.business.LineItem`: one cart row
- `murach.business.Cart`: add, update, remove item
- `murach.data.ProductDB`: four sample CDs; in-memory data, not a real database
- `murach.cart.CartServlet`: handles GET and POST `/cart`, stores cart in `HttpSession`
- `index.jsp`: CD list
- `WEB-INF/views/cart.jsp`: cart page
- `WEB-INF/views/checkout.jsp`: checkout placeholder
- `styles/main.css`: basic table styles

The JSP pages use plain Java `for` loops to avoid introducing JSTL or frameworks not required for this exercise.

## API references
- https://tomcat.apache.org/tomcat-9.0-doc/servletapi/javax/servlet/http/HttpServlet.html
- https://tomcat.apache.org/tomcat-9.0-doc/servletapi/javax/servlet/http/HttpSession.html
- https://tomcat.apache.org/tomcat-9.0-doc/servletapi/javax/servlet/annotation/WebServlet.html

## Optional: Render hosting

The `Dockerfile` supports a separate Render **Web Service** using Docker runtime. In that setup, the app is deployed as `ROOT.war` and opens at `/` rather than `/ch07cart/`.
