import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SupermarketBillingGUI extends JFrame implements ActionListener {
    private Product[] products;
    private JCheckBox[] productChecks;
    private JTextField[] quantityFields;

    private ShoppingCart cart;
    private BillingService billingService;

    private JTextField discountField;
    private JTextArea receiptArea;

    private JButton updateButton;
    private JButton generateButton;
    private JButton clearButton;
    private JButton printButton;

    public SupermarketBillingGUI() {
        cart = new ShoppingCart();
        billingService = new BillingService();

        products = new Product[7];
        products[0] = new Product("Rice (1 kg)", 75);
        products[1] = new Product("Sugar (1 kg)", 120);
        products[2] = new Product("Milk (1 litre)", 90);
        products[3] = new Product("Cooking Oil (1 litre)", 175);
        products[4] = new Product("Eggs (12 pcs)", 150);
        products[5] = new Product("Bread", 60);
        products[6] = new Product("Biscuits", 50);

        productChecks = new JCheckBox[7];
        quantityFields = new JTextField[7];

        setTitle("Supermarket Billing System");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("SUPERMARKET BILLING SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setForeground(new Color(25, 75, 120));
        add(title, BorderLayout.NORTH);

        JPanel productPanel = new JPanel(new GridLayout(8, 3, 6, 8));
        productPanel.setBorder(BorderFactory.createTitledBorder("Available Products"));

        productPanel.add(new JLabel("Select Product"));
        productPanel.add(new JLabel("Price (Tk.)"));
        productPanel.add(new JLabel("Quantity"));

        for (int i = 0; i < products.length; i++) {
            productChecks[i] = new JCheckBox(products[i].getName());
            quantityFields[i] = new JTextField("1");

            productPanel.add(productChecks[i]);
            productPanel.add(new JLabel(String.valueOf(products[i].getPrice())));
            productPanel.add(quantityFields[i]);
        }

        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        receiptArea.setText("Select products and click Generate Bill.");
        JScrollPane receiptScroll = new JScrollPane(receiptArea);
        receiptScroll.setBorder(BorderFactory.createTitledBorder("Bill / Output"));

        JSplitPane center = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                productPanel, receiptScroll);
        center.setResizeWeight(0.48);
        add(center, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        JPanel discountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        discountPanel.add(new JLabel("Discount (%):"));
        discountField = new JTextField("0", 6);
        discountPanel.add(discountField);
        discountPanel.add(new JLabel("Enter your preferred discount percentage."));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        updateButton = new JButton("Update Cart");
        generateButton = new JButton("Generate Bill");
        clearButton = new JButton("Clear All");
        printButton = new JButton("Print Bill");

        updateButton.addActionListener(this);
        generateButton.addActionListener(this);
        clearButton.addActionListener(this);
        printButton.addActionListener(this);

        buttonPanel.add(updateButton);
        buttonPanel.add(generateButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(printButton);

        bottomPanel.add(discountPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == updateButton) {
            updateCart();
        }

        if (e.getSource() == generateButton) {
            generateBill();
        }

        if (e.getSource() == clearButton) {
            clearAll();
        }

        if (e.getSource() == printButton) {
            printBill();
        }
    }

    private boolean updateCart() {
        cart.clear();

        for (int i = 0; i < products.length; i++) {
            if (productChecks[i].isSelected()) {
                try {
                    int quantity = Integer.parseInt(quantityFields[i].getText());

                    if (quantity <= 0) {
                        JOptionPane.showMessageDialog(this,
                                "Quantity must be greater than zero.");
                        return false;
                    }

                    cart.addProduct(products[i], quantity);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Please enter a valid quantity for " + products[i].getName());
                    return false;
                }
            }
        }

        return true;
    }

    private void generateBill() {
        if (updateCart() == false) {
            return;
        }

        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one product.");
            return;
        }

        try {
            double discountPercent = Double.parseDouble(discountField.getText());

            if (discountPercent < 0 || discountPercent > 100) {
                JOptionPane.showMessageDialog(this,
                        "Discount must be between 0 and 100.");
                return;
            }

            Bill bill = billingService.makeBill(cart, discountPercent);

            String receipt = "";
            receipt = receipt + "          SUPERMARKET BILL\n";
            receipt = receipt + "----------------------------------------\n";
            receipt = receipt + "Product             Qty       Amount\n";
            receipt = receipt + "----------------------------------------\n";

            for (int i = 0; i < cart.getItems().size(); i++) {
                CartItem item = cart.getItems().get(i);

                receipt = receipt + item.getProduct().getName()
                        + "       " + item.getQuantity()
                        + "       Tk. " + String.format("%.2f", item.getAmount())
                        + "\n";
            }

            receipt = receipt + "----------------------------------------\n";
            receipt = receipt + "Subtotal:              Tk. "
                    + String.format("%.2f", bill.getSubtotal()) + "\n";
            receipt = receipt + "Discount (" + bill.getDiscountPercent()
                    + "%):           Tk. "
                    + String.format("%.2f", bill.getDiscountAmount()) + "\n";
            receipt = receipt + "Grand Total:            Tk. "
                    + String.format("%.2f", bill.getTotal()) + "\n";
            receipt = receipt + "----------------------------------------\n";
            receipt = receipt + "          Thank you!\n";

            receiptArea.setText(receipt);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid discount percentage.");
        }
    }

    private void clearAll() {
        cart.clear();

        for (int i = 0; i < products.length; i++) {
            productChecks[i].setSelected(false);
            quantityFields[i].setText("1");
        }

        discountField.setText("0");
        receiptArea.setText("Select products and click Generate Bill.");
    }

    private void printBill() {
        if (receiptArea.getText().startsWith("Select products")) {
            JOptionPane.showMessageDialog(this, "Generate a bill before printing.");
            return;
        }

        try {
            boolean printed = receiptArea.print();

            if (printed) {
                JOptionPane.showMessageDialog(this, "Printing completed.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to print the bill.");
        }
    }
}