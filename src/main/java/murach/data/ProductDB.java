package murach.data;

import murach.business.Product;

public class ProductDB {
    private static final Product[] products = {
        new Product("8601", "86 (the band) - True Life Songs and Pictures", 1495),
        new Product("pf01", "Paddlefoot - The first CD", 1295),
        new Product("pf02", "Paddlefoot - The second CD", 1495),
        new Product("jr01", "Joe Rut - Genuine Wood Grained Finish", 1495)
    };

    public static Product[] getProducts() {
        return products;
    }

    public static Product getProduct(String code) {
        for (Product product : products) {
            if (product.getCode().equals(code)) {
                return product;
            }
        }
        return null;
    }
}
