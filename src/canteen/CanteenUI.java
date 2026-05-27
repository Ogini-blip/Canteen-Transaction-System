package canteen;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;

/**
 * CanteenUI
 *
 * Responsible for building and refreshing all Swing panels.
 * Delegates every data/business decision to {link CanteenController}.
 *
 * The owning JFrame is passed in so that dialogs and positioning work
 * correctly, but CanteenUI itself is NOT a JFrame.
 */
public class CanteenUI {

    // DESIGN TOKENS
	
    static final Color BG         = new Color(245, 244, 240);
    static final Color DARK       = new Color(26,  26,  26);
    static final Color WHITE      = Color.WHITE;
    static final Color LIGHT_GRAY = new Color(240, 237, 232);
    static final Color MID_GRAY   = new Color(180, 178, 170);
    static final Color TEXT_GRAY  = new Color(100,  99,  95);
    static final Color RED        = new Color(220,  60,  60);
    static final Color GREEN      = new Color(40,  160,  80);

    static Font FONT_BOLD, FONT_MED, FONT_REG, FONT_SMALL, FONT_TITLE;

    // WIRING
    private final JFrame owner;
    private final CanteenController ctrl;

    // LIVE PANEL NEEDED IF REFRESH
    private JPanel  menuGrid;
    private JPanel  orderListPanel;
    private JPanel  salesListPanel;
    private JLabel  totalLabel;
    private JLabel  salesTotalLabel;

    //ROOT CARD LAYOUT
    private JPanel     mainPanel;
    private CardLayout cardLayout;

    // CONSTRUCTOR

    public CanteenUI(JFrame owner, CanteenController ctrl) {
        this.owner = owner;
        this.ctrl  = ctrl;
        initFonts();
    }

    private void initFonts() {
        FONT_TITLE = new Font("SansSerif", Font.BOLD,  13);
        FONT_BOLD  = new Font("SansSerif", Font.BOLD,  12);
        FONT_MED   = new Font("SansSerif", Font.PLAIN, 12);
        FONT_REG   = new Font("SansSerif", Font.PLAIN, 11);
        FONT_SMALL = new Font("SansSerif", Font.PLAIN, 10);
    }

    //ROOT PANEL
    /**
     * Builds and returns the root panel that should be added to the JFrame.
     */
    public JPanel buildRoot() {
        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.add(buildLoginScreen(), "LOGIN");
        mainPanel.add(new JPanel(),       "APP");
        cardLayout.show(mainPanel, "LOGIN");
        return mainPanel;
    }

    //  Login screen

    public JPanel buildLoginScreen() {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(DARK);

        // Brand header
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBackground(DARK);
        brand.setBorder(new EmptyBorder(50, 40, 30, 40));

        JLabel title = new JLabel("TIP MANILA CANTEEN");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Canteen Transaction System");
        sub.setFont(FONT_REG);
        sub.setForeground(MID_GRAY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        brand.add(title);
        brand.add(Box.createVerticalStrut(6));
        brand.add(sub);
        screen.add(brand, BorderLayout.NORTH);

        // Login card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(WHITE);
        card.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel loginTitle = new JLabel("Sign In");
        loginTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        loginTitle.setForeground(DARK);
        loginTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel loginSub = new JLabel("Enter your cashier credentials");
        loginSub.setFont(FONT_REG);
        loginSub.setForeground(TEXT_GRAY);
        loginSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel  idLbl   = fieldLabel("Cashier ID");
        JTextField idField = styledTextField();

        JLabel passLbl  = fieldLabel("Password");
        JPasswordField passField = new JPasswordField();
        passField.setFont(FONT_MED);
        passField.setBorder(new CompoundBorder(
            new LineBorder(new Color(210, 208, 202), 1, true),
            new EmptyBorder(8, 10, 8, 10)));
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel errorLbl = new JLabel(" ");
        errorLbl.setFont(FONT_SMALL);
        errorLbl.setForeground(RED);
        errorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginBtn = new JButton("Sign In");
        loginBtn.setFont(FONT_BOLD);
        loginBtn.setBackground(DARK);
        loginBtn.setForeground(Color.BLACK);
        loginBtn.setBorder(new EmptyBorder(10, 0, 10, 0));
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel(
            "Accounts: ADMIN001/admin123  |  CSH001/cashier1  |  CSH002/cashier2");
        hint.setFont(FONT_SMALL);
        hint.setForeground(MID_GRAY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        ActionListener doLogin = e -> {
            String id   = idField.getText().trim();
            String pass = new String(passField.getPassword());
            if (ctrl.login(id, pass)) {
                errorLbl.setText(" ");
                idField.setText("");
                passField.setText("");
                mainPanel.remove(1);
                mainPanel.add(buildMainApp(), "APP");
                cardLayout.show(mainPanel, "APP");
            } else {
                errorLbl.setText("Invalid ID or password. Try again.");
            }
        };
        loginBtn.addActionListener(doLogin);
        passField.addActionListener(doLogin);

        card.add(loginTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(loginSub);
        card.add(Box.createVerticalStrut(20));
        card.add(idLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(idField);
        card.add(Box.createVerticalStrut(12));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(passField);
        card.add(Box.createVerticalStrut(6));
        card.add(errorLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(hint);
        screen.add(card, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setBackground(DARK);
        bottom.setBorder(new EmptyBorder(14, 0, 14, 0));
        JLabel copy = new JLabel("Technological Institute of the Philippines - Manila");
        copy.setFont(FONT_SMALL);
        copy.setForeground(MID_GRAY);
        bottom.add(copy);
        screen.add(bottom, BorderLayout.SOUTH);

        return screen;
    }

    //MAIN APP

    public JPanel buildMainApp() {
        menuGrid = null; orderListPanel = null; totalLabel = null;
        salesListPanel = null; salesTotalLabel = null;

        JPanel app = new JPanel(new BorderLayout());
        app.add(buildHeader(), BorderLayout.NORTH);

        CardLayout cl     = new CardLayout();
        JPanel    screens = new JPanel(cl);
        screens.add(buildMenuScreen(cl, screens),  "MENU");
        screens.add(buildOrderScreen(cl, screens), "ORDER");
        screens.add(buildSalesScreen(cl, screens), "SALES");
        screens.add(buildHelpScreen(cl, screens),  "HELP");

        app.add(screens, BorderLayout.CENTER);
        cl.show(screens, "MENU");
        return app;
    }

    //HEADER

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(DARK);
        h.setBorder(new EmptyBorder(12, 16, 10, 16));

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);

        JLabel titleLbl = new JLabel("TIP MANILA CANTEEN");
        titleLbl.setFont(FONT_TITLE);
        titleLbl.setForeground(WHITE);

        Cashier cashier = ctrl.getLoggedInCashier();
        String  role    = cashier == null ? "" :
            (ctrl.isAdmin() ? "Admin" : "Cashier: " + cashier.getName());
        JLabel userLbl = new JLabel(role);
        userLbl.setFont(FONT_SMALL);
        userLbl.setForeground(MID_GRAY);

        left.add(titleLbl, BorderLayout.NORTH);
        left.add(userLbl,  BorderLayout.SOUTH);
        h.add(left, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        JButton logoutBtn = smallDarkBtn("Logout");
        logoutBtn.setForeground(new Color(255, 100, 100));
        logoutBtn.addActionListener(e -> {
            ctrl.logout();
            cardLayout.show(mainPanel, "LOGIN");
        });
        btns.add(logoutBtn);
        h.add(btns, BorderLayout.EAST);
        return h;
    }

    //MENU SCREEN

    private JPanel buildMenuScreen(CardLayout cl, JPanel screens) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(BG);

        JPanel sub = new JPanel(new BorderLayout());
        sub.setBackground(WHITE);
        sub.setBorder(new EmptyBorder(8, 16, 8, 16));

        JLabel lbl = new JLabel("Food Menu");
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(DARK);

        JPanel subBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        subBtns.setOpaque(false);

        JButton salesBtn    = smallOutlineBtn("Sales");
        JButton helpBtn     = smallOutlineBtn("?");
        JButton viewOrderBtn = accentBtn("View Order");

        salesBtn.addActionListener(e -> { refreshSales(); cl.show(screens, "SALES"); });
        helpBtn.addActionListener(e -> cl.show(screens, "HELP"));
        viewOrderBtn.addActionListener(e -> { refreshOrder(); cl.show(screens, "ORDER"); });

        subBtns.add(salesBtn);
        subBtns.add(helpBtn);
        subBtns.add(viewOrderBtn);
        sub.add(lbl,      BorderLayout.WEST);
        sub.add(subBtns,  BorderLayout.EAST);
        screen.add(sub,   BorderLayout.NORTH);

        menuGrid = new JPanel(new GridLayout(0, 2, 10, 10));
        menuGrid.setBackground(BG);
        menuGrid.setBorder(new EmptyBorder(12, 12, 12, 12));
        refreshMenuGrid();

        JScrollPane scroll = new JScrollPane(menuGrid);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        screen.add(scroll, BorderLayout.CENTER);
        return screen;
    }

    private void refreshMenuGrid() {
        if (menuGrid == null) return;
        menuGrid.removeAll();
        for (FoodItem item : ctrl.getMenuItems())
            menuGrid.add(buildFoodCard(item, ctrl.isAdmin()));
        menuGrid.revalidate();
        menuGrid.repaint();
    }

    private JPanel buildFoodCard(FoodItem item, boolean isAdmin) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(230, 228, 222), 1, true),
            new EmptyBorder(0, 0, 8, 0)));

        // Image area
        JLabel imgLabel = new JLabel();
        imgLabel.setPreferredSize(new Dimension(0, 90));
        imgLabel.setHorizontalAlignment(JLabel.CENTER);
        imgLabel.setVerticalAlignment(JLabel.CENTER);
        imgLabel.setOpaque(true);
        imgLabel.setBackground(LIGHT_GRAY);
        imgLabel.setIcon(item.image != null ? item.image : placeholderIcon());

        JPanel imgWrapper = new JPanel(new BorderLayout());
        imgWrapper.setBackground(LIGHT_GRAY);
        imgWrapper.add(imgLabel, BorderLayout.CENTER);

        if (isAdmin) {
            JButton uploadBtn = new JButton("+ Photo");
            uploadBtn.setFont(FONT_SMALL);
            uploadBtn.setForeground(TEXT_GRAY);
            uploadBtn.setBackground(WHITE);
            uploadBtn.setBorder(new EmptyBorder(2, 6, 2, 6));
            uploadBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            uploadBtn.addActionListener(e -> chooseImage(item, imgLabel));
            imgWrapper.add(uploadBtn, BorderLayout.SOUTH);
        }
        card.add(imgWrapper, BorderLayout.NORTH);

        // Info area
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(WHITE);
        info.setBorder(new EmptyBorder(6, 8, 0, 8));

        JLabel nameLabel  = new JLabel(item.getName());
        nameLabel.setFont(FONT_BOLD);
        nameLabel.setForeground(DARK);

        JLabel catLabel   = new JLabel(item.getCategory());
        catLabel.setFont(FONT_SMALL);
        catLabel.setForeground(MID_GRAY);

        JLabel priceLabel = new JLabel(String.format("P%.0f", item.getPrice()));
        priceLabel.setFont(FONT_REG);
        priceLabel.setForeground(TEXT_GRAY);

        JButton addBtn = new JButton("+ Add to Order");
        addBtn.setFont(FONT_SMALL);
        addBtn.setBackground(DARK);
        addBtn.setForeground(Color.BLACK);
        addBtn.setBorder(new EmptyBorder(5, 0, 5, 0));
        addBtn.setFocusPainted(false);
        addBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        addBtn.addActionListener(e -> {
            ctrl.addToOrder(item);
            showToast(item.getName() + " added!");
        });
        addBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { addBtn.setBackground(new Color(50, 50, 50)); }
            public void mouseExited (MouseEvent e) { addBtn.setBackground(DARK); }
        });

        info.add(nameLabel);
        info.add(Box.createVerticalStrut(1));
        info.add(catLabel);
        info.add(Box.createVerticalStrut(2));
        info.add(priceLabel);
        info.add(Box.createVerticalStrut(6));
        info.add(addBtn);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    private void chooseImage(FoodItem item, JLabel imgLabel) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif", "bmp"));
        if (fc.showOpenDialog(owner) == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage raw    = ImageIO.read(fc.getSelectedFile());
                Image         scaled = raw.getScaledInstance(160, 90, Image.SCALE_SMOOTH);
                item.image = new ImageIcon(scaled);
                imgLabel.setIcon(item.image);
                imgLabel.repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(owner,
                    "Could not load image.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ORDER SCREEN

    private JPanel buildOrderScreen(CardLayout cl, JPanel screens) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(BG);

        JPanel sub = new JPanel(new BorderLayout());
        sub.setBackground(WHITE);
        sub.setBorder(new EmptyBorder(8, 16, 8, 16));
        JLabel lbl    = new JLabel("Your Order");
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(DARK);
        JButton backBtn = smallOutlineBtn("< Back");
        backBtn.addActionListener(e -> cl.show(screens, "MENU"));
        sub.add(lbl,    BorderLayout.WEST);
        sub.add(backBtn, BorderLayout.EAST);
        screen.add(sub,  BorderLayout.NORTH);

        orderListPanel = new JPanel();
        orderListPanel.setLayout(new BoxLayout(orderListPanel, BoxLayout.Y_AXIS));
        orderListPanel.setBackground(WHITE);
        orderListPanel.setBorder(new EmptyBorder(8, 12, 8, 12));

        JScrollPane scroll = new JScrollPane(orderListPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        screen.add(scroll, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(WHITE);
        footer.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(230, 228, 222)),
            new EmptyBorder(12, 16, 12, 16)));

        totalLabel = new JLabel("Total: P0");
        totalLabel.setFont(FONT_BOLD);
        totalLabel.setForeground(DARK);

        JPanel footerBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footerBtns.setOpaque(false);

        JButton clearBtn    = smallOutlineBtn("Clear");
        clearBtn.setForeground(RED);
        clearBtn.addActionListener(e -> { ctrl.clearOrder(); refreshOrder(); });

        JButton checkoutBtn = accentBtn("Checkout");
        checkoutBtn.addActionListener(e -> doCheckout(cl, screens));

        footerBtns.add(clearBtn);
        footerBtns.add(checkoutBtn);
        footer.add(totalLabel,  BorderLayout.WEST);
        footer.add(footerBtns,  BorderLayout.EAST);
        screen.add(footer, BorderLayout.SOUTH);
        return screen;
    }

    private void refreshOrder() {
        if (orderListPanel == null) return;
        orderListPanel.removeAll();
        ArrayList<FoodItem> items = ctrl.getOrderItems();

        if (items.isEmpty()) {
            JLabel empty = new JLabel("No items added yet.");
            empty.setFont(FONT_MED);
            empty.setForeground(MID_GRAY);
            empty.setBorder(new EmptyBorder(40, 0, 40, 0));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            orderListPanel.add(Box.createVerticalGlue());
            orderListPanel.add(empty);
            orderListPanel.add(Box.createVerticalGlue());
        } else {
            for (int i = 0; i < items.size(); i++) {
                final int idx = i;
                FoodItem  fi  = items.get(i);

                JPanel row = new JPanel(new BorderLayout(10, 0));
                row.setBackground(WHITE);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

                JLabel thumb = new JLabel();
                thumb.setPreferredSize(new Dimension(44, 44));
                thumb.setOpaque(true);
                thumb.setBackground(LIGHT_GRAY);
                thumb.setHorizontalAlignment(JLabel.CENTER);
                if (fi.image != null)
                    thumb.setIcon(new ImageIcon(
                        fi.image.getImage().getScaledInstance(44, 44, Image.SCALE_SMOOTH)));
                else
                    thumb.setIcon(smallPlaceholderIcon());

                JLabel name  = new JLabel(fi.getName());
                name.setFont(FONT_MED);
                name.setForeground(DARK);

                JLabel price = new JLabel(String.format("P%.0f", fi.getPrice()));
                price.setFont(FONT_REG);
                price.setForeground(TEXT_GRAY);

                JButton removeBtn = new JButton("x");
                removeBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
                removeBtn.setForeground(MID_GRAY);
                removeBtn.setBorderPainted(false);
                removeBtn.setContentAreaFilled(false);
                removeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                removeBtn.addActionListener(e -> { ctrl.removeFromOrder(idx); refreshOrder(); });

                JPanel mid = new JPanel(new GridLayout(2, 1));
                mid.setOpaque(false);
                mid.add(name);
                mid.add(price);

                row.add(thumb,     BorderLayout.WEST);
                row.add(mid,       BorderLayout.CENTER);
                row.add(removeBtn, BorderLayout.EAST);
                row.setBorder(new EmptyBorder(6, 0, 6, 0));
                orderListPanel.add(row);

                JSeparator sep = new JSeparator();
                sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                sep.setForeground(LIGHT_GRAY);
                orderListPanel.add(sep);
            }
        }

        if (totalLabel != null)
            totalLabel.setText(String.format("Total: P%.0f", ctrl.getOrderTotal()));
        orderListPanel.revalidate();
        orderListPanel.repaint();
    }

    private void doCheckout(CardLayout cl, JPanel screens) {
        if (ctrl.isOrderEmpty()) {
            JOptionPane.showMessageDialog(owner,
                "No items in order!", "Empty Order", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Show receipt preview before confirming
        // Build a temporary receipt string without finalizing yet 
        StringBuilder preview = new StringBuilder();
        preview.append("=== TIP MANILA CANTEEN ===\n");
        for (FoodItem fi : ctrl.getOrderItems())
            preview.append(String.format("%-18s P%.0f%n", fi.getName(), fi.getPrice()));
        preview.append(String.format("TOTAL:             P%.0f%n", ctrl.getOrderTotal()));
        preview.append("Confirm checkout?");

        JTextArea receiptArea = new JTextArea(preview.toString());
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setBackground(new Color(252, 251, 248));
        receiptArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        int confirm = JOptionPane.showConfirmDialog(owner,
            new JScrollPane(receiptArea),
            "Receipt - Confirm Checkout",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

        if (confirm == JOptionPane.OK_OPTION) {
            Transaction txn = ctrl.checkout();   // controller does the real work
            refreshOrder();
            showToast("Order placed! " + txn.getTransactionID());
            cl.show(screens, "MENU");
        }
    }

    //SALES SCREEN

    private JPanel buildSalesScreen(CardLayout cl, JPanel screens) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(BG);

        JPanel sub = new JPanel(new BorderLayout());
        sub.setBackground(WHITE);
        sub.setBorder(new EmptyBorder(8, 16, 8, 16));
        JLabel lbl    = new JLabel("Daily Sales Report");
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(DARK);
        JButton backBtn = smallOutlineBtn("< Back");
        backBtn.addActionListener(e -> cl.show(screens, "MENU"));
        sub.add(lbl,    BorderLayout.WEST);
        sub.add(backBtn, BorderLayout.EAST);
        screen.add(sub, BorderLayout.NORTH);

        salesListPanel = new JPanel();
        salesListPanel.setLayout(new BoxLayout(salesListPanel, BoxLayout.Y_AXIS));
        salesListPanel.setBackground(WHITE);
        salesListPanel.setBorder(new EmptyBorder(8, 12, 8, 12));

        JScrollPane scroll = new JScrollPane(salesListPanel);
        scroll.setBorder(null);
        screen.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(WHITE);
        footer.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(230, 228, 222)),
            new EmptyBorder(12, 16, 12, 16)));
        salesTotalLabel = new JLabel("Total Sales: P0");
        salesTotalLabel.setFont(FONT_BOLD);
        salesTotalLabel.setForeground(DARK);
        footer.add(salesTotalLabel, BorderLayout.WEST);
        screen.add(footer, BorderLayout.SOUTH);
        return screen;
    }

    private void refreshSales() {
        if (salesListPanel == null) return;
        salesListPanel.removeAll();

        DailySalesReport report = ctrl.getSalesReport();

        JLabel dateLabel = new JLabel("Date: " + report.getReportDate());
        dateLabel.setFont(FONT_MED);
        dateLabel.setForeground(TEXT_GRAY);
        dateLabel.setBorder(new EmptyBorder(4, 0, 8, 0));
        salesListPanel.add(dateLabel);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(230, 228, 222));
        salesListPanel.add(sep);
        salesListPanel.add(Box.createVerticalStrut(8));

        ArrayList<Transaction> txns = report.getTransactions();
        if (txns.isEmpty()) {
            JLabel empty = new JLabel("No transactions yet today.");
            empty.setFont(FONT_MED);
            empty.setForeground(MID_GRAY);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            salesListPanel.add(Box.createVerticalStrut(30));
            salesListPanel.add(empty);
        } else {
            for (int i = 0; i < txns.size(); i++) {
                Transaction t   = txns.get(i);
                JPanel      row = new JPanel(new BorderLayout());
                row.setBackground(i % 2 == 0 ? LIGHT_GRAY : WHITE);
                row.setBorder(new EmptyBorder(6, 8, 6, 8));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

                JLabel txnLabel = new JLabel(t.getTransactionID() + "  (" + t.getDateTime() + ")");
                txnLabel.setFont(FONT_MED);
                txnLabel.setForeground(DARK);

                JLabel amtLabel = new JLabel(String.format("P%.0f", t.getTotalAmount()));
                amtLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
                amtLabel.setForeground(GREEN);

                row.add(txnLabel, BorderLayout.WEST);
                row.add(amtLabel, BorderLayout.EAST);
                salesListPanel.add(row);
            }
            if (salesTotalLabel != null)
                salesTotalLabel.setText(String.format("Total Sales: P%.0f", report.getTotalSales()));
        }
        salesListPanel.revalidate();
        salesListPanel.repaint();
    }

    //HELP SCREEN

    private JPanel buildHelpScreen(CardLayout cl, JPanel screens) {
        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(BG);

        JPanel sub = new JPanel(new BorderLayout());
        sub.setBackground(WHITE);
        sub.setBorder(new EmptyBorder(8, 16, 8, 16));
        JLabel lbl    = new JLabel("Help & Contact");
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(DARK);
        JButton backBtn = smallOutlineBtn("< Back");
        backBtn.addActionListener(e -> cl.show(screens, "MENU"));
        sub.add(lbl,    BorderLayout.WEST);
        sub.add(backBtn, BorderLayout.EAST);
        screen.add(sub, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        content.add(sectionLabel("Canteen Personnel"));
        content.add(infoRow("Name",  "Juan dela Cruz"));
        content.add(infoRow("Phone", "09XX-XXX-XXXX"));
        content.add(infoRow("Email", "canteen@tip.edu.ph"));
        content.add(Box.createVerticalStrut(16));

        content.add(sectionLabel("Canteen Hours"));
        content.add(infoRow("Monday - Friday", "7:00 AM - 5:00 PM"));
        content.add(infoRow("Saturday",        "8:00 AM - 12:00 PM"));
        content.add(Box.createVerticalStrut(16));

        content.add(sectionLabel("Location"));
        content.add(infoRow("Building", "TIP Manila Main Building"));
        content.add(infoRow("Floor",    "Ground Floor, Canteen Area"));

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        screen.add(scroll, BorderLayout.CENTER);
        return screen;
    }

    // SMALL UI HELPERS
    
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BOLD);
        l.setForeground(DARK);
        l.setBorder(new EmptyBorder(0, 0, 6, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel infoRow(String key, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(LIGHT_GRAY);
        row.setBorder(new EmptyBorder(7, 10, 7, 10));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel k = new JLabel(key);
        k.setFont(FONT_REG);
        k.setForeground(TEXT_GRAY);
        JLabel v = new JLabel(value);
        v.setFont(FONT_MED);
        v.setForeground(DARK);
        row.add(k, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrap.add(row);
        wrap.setBorder(new EmptyBorder(0, 0, 2, 0));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return wrap;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_REG);
        l.setForeground(TEXT_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField styledTextField() {
        JTextField f = new JTextField();
        f.setFont(FONT_MED);
        f.setBorder(new CompoundBorder(
            new LineBorder(new Color(210, 208, 202), 1, true),
            new EmptyBorder(8, 10, 8, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    void showToast(String msg) {
        JDialog toast = new JDialog(owner);
        toast.setUndecorated(true);
        JLabel label = new JLabel("  " + msg + "  ");
        label.setFont(FONT_MED);
        label.setForeground(WHITE);
        label.setBackground(DARK);
        label.setOpaque(true);
        label.setBorder(new EmptyBorder(8, 14, 8, 14));
        toast.add(label);
        toast.pack();
        Point loc = owner.getLocation();
        toast.setLocation(
            loc.x + (owner.getWidth() - toast.getWidth()) / 2,
            loc.y + owner.getHeight() - 80);
        toast.setVisible(true);
        new Timer(1800, e -> toast.dispose()).start();
    }

    // PLACEHOLDERS ICONS

    private ImageIcon placeholderIcon() {
        BufferedImage img = new BufferedImage(160, 90, BufferedImage.TYPE_INT_ARGB);
        Graphics2D    g   = img.createGraphics();
        g.setColor(LIGHT_GRAY); g.fillRect(0, 0, 160, 90);
        g.setColor(MID_GRAY);
        g.fillPolygon(new int[]{ 20,  60, 100}, new int[]{80, 30, 80}, 3);
        g.fillPolygon(new int[]{ 60, 100, 140}, new int[]{80, 50, 80}, 3);
        g.fillOval(110, 30, 16, 16);
        g.dispose();
        return new ImageIcon(img);
    }

    private ImageIcon smallPlaceholderIcon() {
        BufferedImage img = new BufferedImage(44, 44, BufferedImage.TYPE_INT_ARGB);
        Graphics2D    g   = img.createGraphics();
        g.setColor(LIGHT_GRAY); g.fillRect(0, 0, 44, 44);
        g.setColor(MID_GRAY);
        g.fillPolygon(new int[]{ 4, 18, 30}, new int[]{40, 10, 40}, 3);
        g.fillPolygon(new int[]{18, 30, 40}, new int[]{40, 24, 40}, 3);
        g.fillOval(30, 10, 8, 8);
        g.dispose();
        return new ImageIcon(img);
    }

    //BUTTONS

    private JButton accentBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_REG);
        b.setBackground(DARK);
        b.setForeground(WHITE);
        b.setBorder(new EmptyBorder(5, 12, 5, 12));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton smallOutlineBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_REG);
        b.setBackground(WHITE);
        b.setForeground(DARK);
        b.setBorder(new LineBorder(new Color(200, 198, 192), 1, true));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton smallDarkBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_SMALL);
        b.setForeground(new Color(160, 160, 160));
        b.setBorder(new LineBorder(new Color(80, 80, 80), 1, true));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(false);
        return b;
    }
}