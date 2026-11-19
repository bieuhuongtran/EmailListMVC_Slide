package murach.business;

import java.util.Locale;

public class LineItem {
    private Product product;
    private int quantity;

    public LineItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getAmountFormatted() {
        int amountCents = product.getPriceCents() * quantity;
        return String.format(Locale.US, "$%.2f", amountCents / 100.0);
    }
}
