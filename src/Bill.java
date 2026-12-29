public class Bill {
    private double subtotal;
    private double discountPercent;
    private double discountAmount;
    private double total;

    public Bill(double subtotal, double discountPercent) {
        this.subtotal = subtotal;
        this.discountPercent = discountPercent;
        discountAmount = subtotal * discountPercent / 100;
        total = subtotal - discountAmount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTotal() {
        return total;
    }
}