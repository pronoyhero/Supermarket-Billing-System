import java.util.ArrayList;

public class ShoppingCart {
    private ArrayList<CartItem> items;

    public ShoppingCart() {
        items = new ArrayList<CartItem>();
    }

    public void clear() {
        items.clear();
    }

    public void addProduct(Product product, int quantity) {
        items.add(new CartItem(product, quantity));
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }

    public double getSubtotal() {
        double subtotal = 0;

        for (int i = 0; i < items.size(); i++) {
            subtotal = subtotal + items.get(i).getAmount();
        }

        return subtotal;
    }

    public boolean isEmpty() {
        return items.size() == 0;
    }
}