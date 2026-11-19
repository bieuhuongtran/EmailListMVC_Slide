package murach.business;

import java.util.ArrayList;

public class Cart {
    private ArrayList<LineItem> items = new ArrayList<>();

    public ArrayList<LineItem> getItems() {
        return items;
    }

    public void addItem(Product product) {
        for (LineItem item : items) {
            if (item.getProduct().getCode().equals(product.getCode())) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        items.add(new LineItem(product, 1));
    }

    public void updateItem(String code, int quantity) {
        if (quantity == 0) {
            removeItem(code);
            return;
        }

        for (LineItem item : items) {
            if (item.getProduct().getCode().equals(code)) {
                item.setQuantity(quantity);
                return;
            }
        }
    }

    public void removeItem(String code) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getCode().equals(code)) {
                items.remove(i);
                return;
            }
        }
    }
}
