package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;

// FIXED: Added "extends JFrame" so you can use Swing methods
public class OrderingApp extends JFrame {

    private final Map<String, Double> menu = new LinkedHashMap<>();

    private JComboBox<String> cbItems;
    private JSpinner spQty;
    private JTextArea taCart;
    private JTextField tfSubtotal, tfVat, tfTotal;
    private JButton btnAdd, btnRemoveLast, btnClear, btnCheckout;

    private double subtotal = 0.0;
    private static final double VAT_RATE = 0.12; 
    private final DecimalFormat money = new DecimalFormat("#,##0.00");

    public OrderingApp() {
        // Now super() works because we extend JFrame
        super("Simple Online Ordering App (Swing GUI)");

        menu.put("Burger", 85.00);
        menu.put("Fries", 45.00);
        menu.put("Milk Tea", 99.00);
        menu.put("Pizza Slice", 65.00);
        menu.put("Iced Coffee", 75.00);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 420);
        setLocationRelativeTo(null);

        Container c = getContentPane();
        c.setLayout(new BorderLayout(10, 10));

        JLabel header = new JLabel("Online Ordering (Demo)", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 18));
        c.add(header, BorderLayout.NORTH);

        c.add(buildOrderPanel(), BorderLayout.CENTER);
        c.add(buildSummaryPanel(), BorderLayout.EAST);

        setVisible(true);
    }

    private JPanel buildOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        cbItems = new JComboBox<>(menu.keySet().toArray(new String[0]));
        spQty = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));

        btnAdd = new JButton("Add to Cart");
        btnRemoveLast = new JButton("Remove Last");
        btnClear = new JButton("Clear Cart");

        g.gridx = 0; g.gridy = 0; top.add(new JLabel("Item:"), g);
        g.gridx = 1; g.gridy = 0; top.add(cbItems, g);
        g.gridx = 0; g.gridy = 1; top.add(new JLabel("Quantity:"), g);
        g.gridx = 1; g.gridy = 1; top.add(spQty, g);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; top.add(btnAdd, g);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 1; top.add(btnRemoveLast, g);
        g.gridx = 1; g.gridy = 3; top.add(btnClear, g);

        panel.add(top, BorderLayout.NORTH);

        taCart = new JTextArea();
        taCart.setEditable(false);
        taCart.setFont(new Font("Monospaced", Font.PLAIN, 12));
        taCart.setText("CART:\n");
        panel.add(new JScrollPane(taCart), BorderLayout.CENTER);

        btnAdd.addActionListener(new AddHandler());
        btnClear.addActionListener(e -> clearCart());
        btnRemoveLast.addActionListener(e -> removeLastLine());

        return panel;
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(240, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Summary"));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 10, 6, 10);
        g.fill = GridBagConstraints.HORIZONTAL;

        tfSubtotal = new JTextField(10);
        tfVat = new JTextField(10);
        tfTotal = new JTextField(10);

        tfSubtotal.setEditable(false);
        tfVat.setEditable(false);
        tfTotal.setEditable(false);

        btnCheckout = new JButton("Checkout");

        g.gridx = 0; g.gridy = 0; panel.add(new JLabel("Subtotal:"), g);
        g.gridx = 0; g.gridy = 1; panel.add(tfSubtotal, g);
        g.gridx = 0; g.gridy = 2; panel.add(new JLabel("VAT (12%):"), g);
        g.gridx = 0; g.gridy = 3; panel.add(tfVat, g);
        g.gridx = 0; g.gridy = 4; panel.add(new JLabel("Total:"), g);
        g.gridx = 0; g.gridy = 5; panel.add(tfTotal, g);
        g.gridx = 0; g.gridy = 6; panel.add(btnCheckout, g);

        btnCheckout.addActionListener(e -> checkout());
        updateTotals();
        return panel;
    }

    private class AddHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String item = (String) cbItems.getSelectedItem();
            int qty = (Integer) spQty.getValue();
            if (item == null) return;

            double price = menu.get(item);
            double lineTotal = computeLineTotal(price, qty);
            subtotal += lineTotal;

            taCart.append(formatLine(item, qty, price, lineTotal) + "\n");
            updateTotals();
        }
    }

    public static double computeLineTotal(double price, int qty) { return price * qty; }
    public static double computeVat(double subtotal, double vatRate) { return subtotal * vatRate; }
    public static double computeTotal(double subtotal, double vat) { return subtotal + vat; }

    private String formatLine(String item, int qty, double unitPrice, double lineTotal) {
        return String.format("%-14s x%2d  @ %7s  = %8s",
                item, qty, money.format(unitPrice), money.format(lineTotal));
    }

    private void updateTotals() {
        double vat = computeVat(subtotal, VAT_RATE);
        double total = computeTotal(subtotal, vat);
        tfSubtotal.setText("₱ " + money.format(subtotal));
        tfVat.setText("₱ " + money.format(vat));
        tfTotal.setText("₱ " + money.format(total));
    }

    private void clearCart() {
        subtotal = 0.0;
        taCart.setText("CART:\n");
        updateTotals();
    }

    private void removeLastLine() {
        String text = taCart.getText();
        String[] lines = text.split("\n");
        if (lines.length <= 1) return;

        StringBuilder rebuilt = new StringBuilder();
        rebuilt.append("CART:\n");
        subtotal = 0.0;
        for (int i = 1; i < lines.length - 1; i++) {
            String line = lines[i].trim();
            if (!line.isEmpty()) {
                rebuilt.append(line).append("\n");
                subtotal += extractLineTotal(line);
            }
        }
        taCart.setText(rebuilt.toString());
        updateTotals();
    }

    private double extractLineTotal(String line) {
        try {
            String[] parts = line.split("=");
            String last = parts[parts.length - 1].trim().replace(",", "");
            return Double.parseDouble(last);
        } catch (Exception ex) {
            return 0.0;
        }
    }

    private void checkout() {
        if (subtotal <= 0.0) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.", "Checkout", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String receipt = taCart.getText() + "\nTotal: " + tfTotal.getText();
        JOptionPane.showMessageDialog(this, receipt, "Receipt", JOptionPane.PLAIN_MESSAGE);
        clearCart();
    }

    public static void main(String[] args) {
        // FIXED: Reference corrected from OnlineOrderingApp to OrderingApp
        SwingUtilities.invokeLater(OrderingApp::new);
    }
}
