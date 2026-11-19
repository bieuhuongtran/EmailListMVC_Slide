package murach.business;

import java.util.Locale;

public class Product {
    private String code;
    private String description;
    private int priceCents;

    public Product(String code, String description, int priceCents) {
        this.code = code;
        this.description = description;
        this.priceCents = priceCents;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public int getPriceCents() {
        return priceCents;
    }

    public String getPriceFormatted() {
        return String.format(Locale.US, "$%.2f", priceCents / 100.0);
    }
}
