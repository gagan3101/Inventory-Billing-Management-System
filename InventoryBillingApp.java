import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Inventory & Billing Management System
 * Java Swing + object-file persistence. No external libraries required.
 */
public class InventoryBillingApp extends JFrame {
    private static final String DATA_FILE = "inventory-data.dat";
    private final List<Product> products = new ArrayList<>();
    private final List<Sale> sales = new ArrayList<>();
    private final List<CartItem> cart = new ArrayList<>();

    private DefaultTableModel productModel, cartModel, salesModel;
    private JTable productTable, cartTable, salesTable;
    private JTextField idField, nameField, categoryField, priceField, stockField, searchField;
    private JComboBox<Product> billingProductBox;
    private JSpinner quantitySpinner;
    private JLabel dashboardProducts, dashboardStock, dashboardSales, dashboardRevenue;
    private JLabel cartTotalLabel;

    public InventoryBillingApp() {
        setTitle("Inventory & Billing Management System");
        setSize(1120, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        loadData();
        buildUI();
        refreshAll();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(28, 48, 78));
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel title = new JLabel("INVENTORY & BILLING MANAGEMENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        JLabel subtitle = new JLabel("Product control  |  Stock tracking  |  Customer billing");
        subtitle.setForeground(new Color(210, 220, 235));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("Dashboard", buildDashboard());
        tabs.addTab("Products", buildProducts());
        tabs.addTab("Billing", buildBilling());
        tabs.addTab("Sales History", buildSales());
        add(tabs, BorderLayout.CENTER);

        JLabel footer = new JLabel("  Java Swing Application  •  Data is saved locally on this computer");
        footer.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
        footer.setForeground(new Color(90, 100, 115));
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildDashboard() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel heading = new JLabel("Business Overview");
        heading.setFont(new Font("SansSerif", Font.BOLD, 23));
        JLabel hint = new JLabel("A quick summary of your products, stock and completed sales.");
        hint.setForeground(Color.GRAY);
        JPanel top = new JPanel(new GridLayout(2, 1, 0, 5));
        top.setOpaque(false);
        top.add(heading); top.add(hint);
        panel.add(top, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 18, 18));
        dashboardProducts = createMetricCard(cards, "TOTAL PRODUCTS");
        dashboardStock = createMetricCard(cards, "UNITS IN STOCK");
        dashboardSales = createMetricCard(cards, "COMPLETED SALES");
        dashboardRevenue = createMetricCard(cards, "TOTAL REVENUE");
        panel.add(cards, BorderLayout.CENTER);

        JTextArea note = new JTextArea("Getting started\n\n1. Open Products and add the items your shop sells.\n2. Open Billing, select a product and add it to the cart.\n3. Complete the sale to update stock and save an invoice.\n4. Check Sales History to review previous transactions.");
        note.setEditable(false);
        note.setFont(new Font("SansSerif", Font.PLAIN, 14));
        note.setBackground(new Color(245, 247, 250));
        note.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        panel.add(note, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel createMetricCard(JPanel parent, String label) {
        JPanel card = new JPanel(new BorderLayout(5, 12));
        card.setBackground(new Color(241, 245, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 226, 236)),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)));
        JLabel name = new JLabel(label);
        name.setForeground(new Color(75, 90, 110));
        name.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel value = new JLabel("0");
        value.setFont(new Font("SansSerif", Font.BOLD, 30));
        value.setForeground(new Color(28, 48, 78));
        card.add(name, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        parent.add(card);
        return value;
    }

    private JPanel buildProducts() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JPanel form = new JPanel(new GridLayout(2, 5, 9, 7));
        form.setBorder(BorderFactory.createTitledBorder("Product details"));
        idField = new JTextField();
        nameField = new JTextField();
        categoryField = new JTextField();
        priceField = new JTextField();
        stockField = new JTextField();
        addField(form, "Product ID", idField);
        addField(form, "Product name", nameField);
        addField(form, "Category", categoryField);
        addField(form, "Price (₹)", priceField);
        addField(form, "Stock quantity", stockField);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = button("Add Product");
        JButton update = button("Update Selected");
        JButton delete = button("Delete Selected");
        JButton clear = button("Clear Fields");
        add.addActionListener(e -> addProduct());
        update.addActionListener(e -> updateProduct());
        delete.addActionListener(e -> deleteProduct());
        clear.addActionListener(e -> clearProductFields());
        controls.add(add); controls.add(update); controls.add(delete); controls.add(clear);

        JPanel north = new JPanel(new BorderLayout(8, 8));
        north.add(form, BorderLayout.CENTER);
        north.add(controls, BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);

        productModel = model("Product ID", "Name", "Category", "Price (₹)", "Stock");
        productTable = new JTable(productModel);
        productTable.setRowHeight(25);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && productTable.getSelectedRow() >= 0) {
                int r = productTable.convertRowIndexToModel(productTable.getSelectedRow());
                Product p = findProduct(String.valueOf(productModel.getValueAt(r, 0)));
                if (p != null) {
                    idField.setText(p.id); nameField.setText(p.name);
                    categoryField.setText(p.category); priceField.setText(String.valueOf(p.price));
                    stockField.setText(String.valueOf(p.stock));
                }
            }
        });
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search products:"));
        searchField = new JTextField(25);
        JButton searchBtn = button("Search");
        JButton showAll = button("Show All");
        searchBtn.addActionListener(e -> filterProducts());
        showAll.addActionListener(e -> { searchField.setText(""); refreshProducts(); });
        search.add(searchField); search.add(searchBtn); search.add(showAll);
        JPanel center = new JPanel(new BorderLayout(5, 8));
        center.add(search, BorderLayout.NORTH);
        center.add(new JScrollPane(productTable), BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBilling() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add item to bill"));
        billingProductBox = new JComboBox<>();
        billingProductBox.setPreferredSize(new Dimension(270, 30));
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        JButton add = button("Add to Cart");
        add.addActionListener(e -> addToCart());
        addPanel.add(new JLabel("Product:")); addPanel.add(billingProductBox);
        addPanel.add(new JLabel("Quantity:")); addPanel.add(quantitySpinner); addPanel.add(add);
        panel.add(addPanel, BorderLayout.NORTH);

        cartModel = model("Product ID", "Product", "Unit Price (₹)", "Quantity", "Line Total (₹)");
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(25);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton remove = button("Remove Selected Item");
        JButton clear = button("Clear Cart");
        JButton checkout = button("Complete Sale & Save Invoice");
        remove.addActionListener(e -> removeCartItem());
        clear.addActionListener(e -> clearCart());
        checkout.addActionListener(e -> checkout());
        actions.add(remove); actions.add(clear); actions.add(checkout);
        cartTotalLabel = new JLabel("Total: ₹0.00");
        cartTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 19));
        cartTotalLabel.setForeground(new Color(28, 48, 78));
        bottom.add(actions, BorderLayout.WEST);
        bottom.add(cartTotalLabel, BorderLayout.EAST);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildSales() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel info = new JLabel("Completed transactions and invoice totals");
        info.setFont(new Font("SansSerif", Font.BOLD, 16));
        panel.add(info, BorderLayout.NORTH);
        salesModel = model("Invoice ID", "Date", "Items", "Total (₹)");
        salesTable = new JTable(salesModel);
        salesTable.setRowHeight(25);
        panel.add(new JScrollPane(salesTable), BorderLayout.CENTER);
        JButton view = button("View / Export Selected Invoice");
        view.addActionListener(e -> viewInvoice());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(view);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void addField(JPanel p, String label, JTextField field) {
        JPanel item = new JPanel(new BorderLayout(3, 4));
        item.add(new JLabel(label), BorderLayout.NORTH);
        item.add(field, BorderLayout.CENTER);
        p.add(item);
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        return b;
    }

    private DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void addProduct() {
        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            if (id.isEmpty() || name.isEmpty() || category.isEmpty()) throw new IllegalArgumentException("Please fill in all product fields.");
            if (price < 0 || stock < 0) throw new IllegalArgumentException("Price and stock cannot be negative.");
            if (findProduct(id) != null) throw new IllegalArgumentException("A product with this ID already exists.");
            products.add(new Product(id, name, category, price, stock));
            saveData(); refreshAll(); clearProductFields();
            message("Product added successfully.");
        } catch (NumberFormatException ex) { message("Enter a valid number for price and stock."); }
        catch (IllegalArgumentException ex) { message(ex.getMessage()); }
    }

    private void updateProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) { message("Select a product from the table first."); return; }
        try {
            String id = idField.getText().trim();
            Product p = findProduct(id);
            if (p == null) throw new IllegalArgumentException("Product ID was not found.");
            String name = nameField.getText().trim(), category = categoryField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            if (name.isEmpty() || category.isEmpty()) throw new IllegalArgumentException("Name and category are required.");
            if (price < 0 || stock < 0) throw new IllegalArgumentException("Price and stock cannot be negative.");
            p.name = name; p.category = category; p.price = price; p.stock = stock;
            saveData(); refreshAll(); clearProductFields(); message("Product updated successfully.");
        } catch (NumberFormatException ex) { message("Enter a valid number for price and stock."); }
        catch (IllegalArgumentException ex) { message(ex.getMessage()); }
    }

    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) { message("Select a product to delete."); return; }
        int r = productTable.convertRowIndexToModel(row);
        String id = String.valueOf(productModel.getValueAt(r, 0));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete product " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            products.removeIf(p -> p.id.equals(id));
            saveData(); refreshAll(); clearProductFields();
        }
    }

    private void clearProductFields() {
        idField.setText(""); nameField.setText(""); categoryField.setText("");
        priceField.setText(""); stockField.setText(""); productTable.clearSelection();
    }

    private void filterProducts() {
        String q = searchField.getText().trim().toLowerCase();
        productModel.setRowCount(0);
        for (Product p : products) if (p.id.toLowerCase().contains(q) || p.name.toLowerCase().contains(q) || p.category.toLowerCase().contains(q))
            productModel.addRow(new Object[]{p.id, p.name, p.category, money(p.price), p.stock});
    }

    private void addToCart() {
        Product p = (Product) billingProductBox.getSelectedItem();
        if (p == null) { message("Add products before creating a bill."); return; }
        int qty = (Integer) quantitySpinner.getValue();
        int already = 0;
        for (CartItem item : cart) if (item.productId.equals(p.id)) already += item.quantity;
        if (qty + already > p.stock) { message("Not enough stock available. Current stock: " + p.stock); return; }
        CartItem existing = null;
        for (CartItem item : cart) if (item.productId.equals(p.id)) existing = item;
        if (existing == null) cart.add(new CartItem(p.id, p.name, p.price, qty));
        else existing.quantity += qty;
        refreshCart();
    }

    private void removeCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) { message("Select a cart item to remove."); return; }
        cart.remove(row);
        refreshCart();
    }

    private void clearCart() { cart.clear(); refreshCart(); }

    private void checkout() {
        if (cart.isEmpty()) { message("Your cart is empty."); return; }
        for (CartItem item : cart) {
            Product p = findProduct(item.productId);
            if (p == null || p.stock < item.quantity) { message("Stock changed for " + item.name + ". Please review the cart."); return; }
        }
        String invoiceId = "INV-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        Sale sale = new Sale(invoiceId, new Date(), new ArrayList<>(cart));
        for (CartItem item : cart) findProduct(item.productId).stock -= item.quantity;
        sales.add(sale);
        saveData();
        File invoice = writeInvoice(sale);
        cart.clear();
        refreshAll();
        JOptionPane.showMessageDialog(this, "Sale completed successfully!\nInvoice saved to:\n" + invoice.getAbsolutePath(),
                "Sale complete", JOptionPane.INFORMATION_MESSAGE);
    }

    private File writeInvoice(Sale sale) {
        File dir = new File("invoices");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, sale.invoiceId + ".txt");
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println("              STORE INVOICE");
            out.println("==============================================");
            out.println("Invoice: " + sale.invoiceId);
            out.println("Date: " + new SimpleDateFormat("dd-MMM-yyyy HH:mm").format(sale.date));
            out.println("----------------------------------------------");
            out.printf("%-20s %5s %10s%n", "Product", "Qty", "Amount");
            for (CartItem item : sale.items)
                out.printf("%-20s %5d %10s%n", trim(item.name, 20), item.quantity, money(item.price * item.quantity));
            out.println("----------------------------------------------");
            out.println("TOTAL: ₹" + money(sale.total()));
            out.println("==============================================");
            out.println("             Thank you for shopping!");
        } catch (IOException ex) { message("Could not save invoice: " + ex.getMessage()); }
        return file;
    }

    private void viewInvoice() {
        int row = salesTable.getSelectedRow();
        if (row < 0) { message("Select a sale first."); return; }
        Sale sale = sales.get(row);
        StringBuilder s = new StringBuilder("Invoice: ").append(sale.invoiceId).append("\n")
                .append(new SimpleDateFormat("dd-MMM-yyyy HH:mm").format(sale.date)).append("\n\n");
        for (CartItem item : sale.items)
            s.append(item.name).append("  x").append(item.quantity).append("  ₹").append(money(item.price * item.quantity)).append("\n");
        s.append("\nTOTAL: ₹").append(money(sale.total()));
        JTextArea area = new JTextArea(s.toString(), 16, 45);
        area.setEditable(false);
        int choice = JOptionPane.showConfirmDialog(this, new JScrollPane(area), "Invoice details", JOptionPane.OK_CANCEL_OPTION);
        if (choice == JOptionPane.OK_OPTION) {
            File f = writeInvoice(sale);
            message("Invoice exported to " + f.getAbsolutePath());
        }
    }

    private void refreshAll() {
        refreshProducts(); refreshBillingProducts(); refreshCart(); refreshSales(); refreshDashboard();
    }

    private void refreshProducts() {
        if (productModel == null) return;
        productModel.setRowCount(0);
        for (Product p : products) productModel.addRow(new Object[]{p.id, p.name, p.category, money(p.price), p.stock});
    }

    private void refreshBillingProducts() {
        if (billingProductBox == null) return;
        billingProductBox.removeAllItems();
        for (Product p : products) if (p.stock > 0) billingProductBox.addItem(p);
    }

    private void refreshCart() {
        if (cartModel == null) return;
        cartModel.setRowCount(0);
        for (CartItem i : cart) cartModel.addRow(new Object[]{i.productId, i.name, money(i.price), i.quantity, money(i.price * i.quantity)});
        cartTotalLabel.setText("Total: ₹" + money(cartTotal()));
    }

    private void refreshSales() {
        if (salesModel == null) return;
        salesModel.setRowCount(0);
        for (Sale s : sales) salesModel.addRow(new Object[]{s.invoiceId,
                new SimpleDateFormat("dd-MMM-yyyy HH:mm").format(s.date), s.items.size(), money(s.total())});
    }

    private void refreshDashboard() {
        if (dashboardProducts == null) return;
        int stock = 0;
        for (Product p : products) stock += p.stock;
        double revenue = 0;
        for (Sale s : sales) revenue += s.total();
        dashboardProducts.setText(String.valueOf(products.size()));
        dashboardStock.setText(String.valueOf(stock));
        dashboardSales.setText(String.valueOf(sales.size()));
        dashboardRevenue.setText("₹" + money(revenue));
    }

    private double cartTotal() {
        double total = 0;
        for (CartItem i : cart) total += i.price * i.quantity;
        return total;
    }

    private Product findProduct(String id) {
        for (Product p : products) if (p.id.equalsIgnoreCase(id)) return p;
        return null;
    }

    private void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(products);
            out.writeObject(sales);
        } catch (IOException ex) { message("Unable to save data: " + ex.getMessage()); }
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            products.addAll((List<Product>) in.readObject());
            sales.addAll((List<Sale>) in.readObject());
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Could not read saved data. Starting with empty records.\n" + ex.getMessage());
            products.clear(); sales.clear();
        }
    }

    private String money(double n) { return String.format(Locale.US, "%.2f", n); }
    private String trim(String s, int n) { return s.length() <= n ? s : s.substring(0, n); }
    private void message(String s) { JOptionPane.showMessageDialog(this, s); }

    static class Product implements Serializable {
        private static final long serialVersionUID = 1L;
        String id, name, category; double price; int stock;
        Product(String id, String name, String category, double price, int stock) {
            this.id=id; this.name=name; this.category=category; this.price=price; this.stock=stock;
        }
        public String toString() { return id + " - " + name + " (₹" + String.format(Locale.US, "%.2f", price) + ", stock " + stock + ")"; }
    }
    static class CartItem implements Serializable {
        private static final long serialVersionUID = 1L;
        String productId, name; double price; int quantity;
        CartItem(String id, String name, double price, int quantity) {
            this.productId=id; this.name=name; this.price=price; this.quantity=quantity;
        }
    }
    static class Sale implements Serializable {
        private static final long serialVersionUID = 1L;
        String invoiceId; Date date; List<CartItem> items;
        Sale(String id, Date date, List<CartItem> items) { this.invoiceId=id; this.date=date; this.items=items; }
        double total() { double t=0; for (CartItem i:items) t += i.price*i.quantity; return t; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventoryBillingApp().setVisible(true));
    }
}
