public class BillingService {
    public Bill makeBill(ShoppingCart cart, double discountPercent) {
        Bill bill = new Bill(cart.getSubtotal(), discountPercent);
        return bill;
    }
}