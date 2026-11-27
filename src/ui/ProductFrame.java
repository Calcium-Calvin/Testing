package src.ui;

import src.dao.*;
import src.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public class ProductFrame extends JFrame {

    // =====================================================
    // COLORS
    // =====================================================

    private final Color SIDEBAR_BG = new Color(13, 17, 26);          // sidebar
    private final Color ACCENT = new Color(109, 74, 214);        // accent
    private final Color PAGE_BG = new Color(18, 22, 32);      // page
    private final Color CARD = new Color(27, 33, 48);
    private final Color INPUT_BG = new Color(20, 25, 37);
    private final Color TABLE_HEADER = new Color(36, 44, 64);
    private final Color ROW_ALT = new Color(32, 39, 56);
    private final Color SELECTION = new Color(55, 48, 92);
    private final Color NEUTRAL = new Color(44, 53, 74);
    private final Color ACCENT_LIGHT = new Color(185, 165, 250);
    private final Color WHITE = Color.WHITE;                   // text on color
    private final Color MAIN_TEXT = new Color(230, 234, 242);  // main text
    private final Color GRAY_TEXT = new Color(150, 161, 182);  // secondary text
    private final Color BORDER = new Color(50, 60, 82);
    private final Color GREEN = new Color(35, 155, 105);
    private final Color RED = new Color(220, 75, 75);
    private final Color LOW_STOCK = new Color(255, 115, 115);
    private final Color DISABLED_BG = new Color(35, 41, 56);

    // Quantities at or below this number are highlighted
    private static final int LOW_STOCK_LIMIT = 5;

    // =====================================================
    // GUI COMPONENTS
    // =====================================================

    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField txtName;
    private JTextField txtPrice;
    private JTextField txtQty;
    private JTextField txtSearch;
    private JTextField txtUnit;

    private JComboBox<Category> cmbCategory;
    private JComboBox<Brand> cmbBrand;
    private JComboBox<Supplier> cmbSupplier;

    private JLabel lblDate;

    private JButton btnUpdate;
    private JButton btnDelete;

    // Dashboard summary labels
    private JLabel lblProductCount;
    private JLabel lblTotalQuantity;
    private JLabel lblInventoryValue;
    private JLabel lblTableCount;

    // Products corresponding to the table model rows
    private List<Product> tableProducts = new ArrayList<>();

    // =====================================================
    // DAOs
    // =====================================================

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final BrandDAO brandDAO = new BrandDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();

    // Currency formatter
    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(Locale.of("en", "PH"));

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public ProductFrame() {

        setTitle("E-Commerce System | Product Management");

        setSize(1250, 800);
        setMinimumSize(new Dimension(1050, 640));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setContentPane(createMainPanel());

        loadDropdowns();
        loadProducts();

        // Open maximized so the table gets more room
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setVisible(true);
    }

    // =====================================================
    // MAIN PANEL
    // =====================================================

    private JPanel createMainPanel() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);

        // Sidebar
        root.add(createSidebar(), BorderLayout.WEST);

        // Main content
        JPanel mainContent = new JPanel(new BorderLayout(0, 10));
        mainContent.setBackground(PAGE_BG);
        mainContent.setBorder(
                new EmptyBorder(14, 20, 14, 20)
        );

        mainContent.add(createHeader(), BorderLayout.NORTH);
        mainContent.add(createWorkspace(), BorderLayout.CENTER);

        root.add(mainContent, BorderLayout.CENTER);

        return root;
    }

    // =====================================================
    // SIDEBAR
    // =====================================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(
                new EmptyBorder(30, 18, 25, 18)
        );

        // Application name
        JLabel lblLogo = new JLabel("SHOP");
        lblLogo.setFont(new Font("Arial", Font.BOLD, 30));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSystem = new JLabel("E-COMMERCE SYSTEM");
        lblSystem.setFont(new Font("Arial", Font.BOLD, 10));
        lblSystem.setForeground(ACCENT_LIGHT);
        lblSystem.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblLogo);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(lblSystem);

        sidebar.add(Box.createVerticalStrut(45));

        // Menu heading
        JLabel lblMenu = new JLabel("MAIN MENU");
        lblMenu.setFont(new Font("Arial", Font.BOLD, 10));
        lblMenu.setForeground(new Color(145, 160, 185));
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblMenu);
        sidebar.add(Box.createVerticalStrut(15));

        // Active menu
        JLabel lblProducts = new JLabel("Products");
        lblProducts.setFont(new Font("Arial", Font.BOLD, 14));
        lblProducts.setForeground(Color.WHITE);
        lblProducts.setOpaque(true);
        lblProducts.setBackground(ACCENT);
        lblProducts.setBorder(
                new EmptyBorder(13, 18, 13, 10)
        );
        lblProducts.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblProducts.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );

        sidebar.add(lblProducts);

        sidebar.add(Box.createVerticalStrut(30));

        JLabel lblCatalog = new JLabel("CATALOG MANAGEMENT");
        lblCatalog.setFont(new Font("Arial", Font.BOLD, 10));
        lblCatalog.setForeground(new Color(145, 160, 185));
        lblCatalog.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblCatalog);
        sidebar.add(Box.createVerticalStrut(12));

        JLabel lblDescription = new JLabel(
                "<html>Manage your products,<br>"
                + "categories, brands, and<br>"
                + "suppliers in one place.</html>"
        );

        lblDescription.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        lblDescription.setForeground(
                new Color(185, 195, 215)
        );

        lblDescription.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblDescription);

        sidebar.add(Box.createVerticalGlue());

        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(65, 80, 110));
        separator.setBackground(SIDEBAR_BG);
        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

        sidebar.add(separator);
        sidebar.add(Box.createVerticalStrut(15));

        JLabel lblVersion = new JLabel("Inventory System v1.0");
        lblVersion.setFont(new Font("Arial", Font.PLAIN, 10));
        lblVersion.setForeground(new Color(145, 160, 185));
        lblVersion.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblVersion);

        return sidebar;
    }

    // =====================================================
    // HEADER AND DASHBOARD SUMMARY
    // =====================================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setBackground(PAGE_BG);

        // Title section
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );
        titlePanel.setBackground(PAGE_BG);

        JLabel lblTitle = new JLabel("Product Management");

        lblTitle.setFont(
                new Font("Arial", Font.BOLD, 23)
        );

        lblTitle.setForeground(MAIN_TEXT);

        JLabel lblSubtitle = new JLabel(
                "Manage your inventory and product information."
        );

        lblSubtitle.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        lblSubtitle.setForeground(GRAY_TEXT);

        titlePanel.add(lblTitle);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(lblSubtitle);

        // Right-side information
        JLabel lblDateToday = new JLabel(
                "  " + LocalDate.now()
        );

        lblDateToday.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        lblDateToday.setForeground(GRAY_TEXT);

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        datePanel.setBackground(PAGE_BG);
        datePanel.add(lblDateToday);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setBackground(PAGE_BG);
        heading.add(titlePanel, BorderLayout.WEST);
        heading.add(datePanel, BorderLayout.EAST);

        // Dashboard cards
        JPanel cards = new JPanel(
                new GridLayout(1, 3, 14, 0)
        );

        cards.setBackground(PAGE_BG);

        lblProductCount = createMetricLabel();
        lblTotalQuantity = createMetricLabel();
        lblInventoryValue = createMetricLabel();

        cards.add(
                createStatCard(
                        "TOTAL PRODUCTS",
                        lblProductCount,
                        "Registered products"
                )
        );

        cards.add(
                createStatCard(
                        "TOTAL QUANTITY",
                        lblTotalQuantity,
                        "Units in inventory"
                )
        );

        cards.add(
                createStatCard(
                        "INVENTORY VALUE",
                        lblInventoryValue,
                        "Based on current price and quantity"
                )
        );

        header.add(heading, BorderLayout.NORTH);
        header.add(cards, BorderLayout.SOUTH);

        return header;
    }

    private JLabel createMetricLabel() {

        JLabel label = new JLabel("0");

        label.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        label.setForeground(MAIN_TEXT);

        return label;
    }

    private JPanel createStatCard(
            String title,
            JLabel value,
            String subtitle
    ) {

        JPanel card = new JPanel();
        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(CARD);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(9, 16, 9, 16)
                )
        );

        JLabel lblTitle = new JLabel(title);

        lblTitle.setFont(
                new Font("Arial", Font.BOLD, 10)
        );

        lblTitle.setForeground(GRAY_TEXT);

        // The description is shown on hover to save vertical space
        card.setToolTipText(subtitle);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(value);

        return card;
    }

    // =====================================================
    // WORKSPACE
    // =====================================================

    private JPanel createWorkspace() {

        JPanel workspace = new JPanel(new BorderLayout(0, 10));
        workspace.setBackground(PAGE_BG);

        workspace.add(createTablePanel(), BorderLayout.CENTER);
        workspace.add(createFormPanel(), BorderLayout.SOUTH);

        return workspace;
    }

    // =====================================================
    // PRODUCT TABLE PANEL
    // =====================================================

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CARD);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(10, 16, 10, 16)
                )
        );

        // Column definitions
        model = new DefaultTableModel(
                new String[]{
                        "ID",
                        "Product Name",
                        "Category",
                        "Brand",
                        "Supplier",
                        "Unit",
                        "Price",
                        "Quantity",
                        "Date Added"
                },
                0
        ) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 0) return Integer.class;
                if (column == 6) return Double.class;
                if (column == 7) return Integer.class;
                // LocalDate sorts correctly by date
                if (column == 8) return LocalDate.class;

                return String.class;
            }
        };

        // Table with alternating row colors
        table = new JTable(model) {

            @Override
            public Component prepareRenderer(
                    javax.swing.table.TableCellRenderer renderer,
                    int row,
                    int column
            ) {

                Component component =
                        super.prepareRenderer(renderer, row, column);

                if (!isRowSelected(row)) {

                    if (row % 2 == 0) {
                        component.setBackground(CARD);
                    } else {
                        component.setBackground(
                                ROW_ALT
                        );
                    }
                }

                return component;
            }

            // Message shown when there are no rows to display
            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                if (getRowCount() == 0) {

                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(
                            RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                    );
                    g2.setFont(new Font("Arial", Font.PLAIN, 13));
                    g2.setColor(GRAY_TEXT);

                    String message = "No products found";
                    int x = (getWidth()
                            - g2.getFontMetrics().stringWidth(message)) / 2;

                    g2.drawString(message, x, 30);
                    g2.dispose();
                }
            }
        };

        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setBackground(CARD);
        table.setForeground(MAIN_TEXT);
        table.setSelectionBackground(
                SELECTION
        );
        table.setSelectionForeground(MAIN_TEXT);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        table.setFillsViewportHeight(true);

        // Sorting
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // Header styling
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 11)
        );

        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setPreferredSize(
                new Dimension(0, 34)
        );

        // Keep the columns in place
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);

        // Headers use the same alignment as their column
        table.getTableHeader().setDefaultRenderer(createHeaderRenderer());

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(65);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);
        table.getColumnModel().getColumn(8).setPreferredWidth(100);

        // Alignment, padding, price format and low-stock highlight
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(createCellRenderer(i));
        }

        // Search section
        JPanel topPanel = new JPanel(new BorderLayout(10, 8));
        topPanel.setBackground(CARD);

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setBackground(CARD);

        JLabel lblTableTitle = new JLabel("Product Inventory");

        lblTableTitle.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        lblTableTitle.setForeground(MAIN_TEXT);

        lblTableCount = new JLabel("0 products");

        lblTableCount.setFont(
                new Font("Arial", Font.PLAIN, 11)
        );

        lblTableCount.setForeground(GRAY_TEXT);

        titlePanel.add(lblTableTitle);
        titlePanel.add(Box.createHorizontalStrut(12));
        titlePanel.add(lblTableCount);

        // Search controls
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 7, 0)
        );

        searchPanel.setBackground(CARD);

        // Text field that shows a hint while it is empty
        txtSearch = new JTextField(17) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                if (getText().isEmpty()) {

                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(
                            RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                    );
                    g2.setFont(getFont());
                    g2.setColor(GRAY_TEXT);

                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2
                            + fm.getAscent();

                    g2.drawString(
                            "Search products...",
                            getInsets().left,
                            y
                    );
                    g2.dispose();
                }
            }
        };
        txtSearch.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );
        styleInputColors(txtSearch);

        txtSearch.setPreferredSize(new Dimension(220, 34));
        txtSearch.setToolTipText(
                "Search by product, category, brand, supplier, or unit"
        );

        txtSearch.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(5, 10, 5, 10)
                )
        );

        JButton btnSearch = createButton(
                "Search",
                ACCENT,
                WHITE
        );

        JButton btnShowAll = createButton(
                "Show All",
                NEUTRAL,
                MAIN_TEXT
        );

        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);

        JPanel searchAndTitle = new JPanel(new BorderLayout());
        searchAndTitle.setBackground(CARD);
        searchAndTitle.add(titlePanel, BorderLayout.WEST);
        searchAndTitle.add(searchPanel, BorderLayout.EAST);

        topPanel.add(searchAndTitle, BorderLayout.CENTER);

        // Scrollable table
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(
                new LineBorder(BORDER, 1)
        );

        scrollPane.getViewport().setBackground(CARD);

        // Fill the corner above the vertical scrollbar
        JPanel corner = new JPanel();
        corner.setBackground(TABLE_HEADER);
        scrollPane.setCorner(
                ScrollPaneConstants.UPPER_RIGHT_CORNER,
                corner
        );

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Search actions
        btnSearch.addActionListener(e -> searchProducts());

        txtSearch.addActionListener(e -> searchProducts());

        btnShowAll.addActionListener(e -> {

            txtSearch.setText("");
            applyFilter();
        });

        // Filter while the user types
        txtSearch.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        applyFilter();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        applyFilter();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        applyFilter();
                    }
                }
        );

        // Table selection
        table.getSelectionModel().addListSelectionListener(
                e -> {

                    if (!e.getValueIsAdjusting()) {

                        int row = table.getSelectedRow();

                        if (row >= 0) {
                            populateFormFromTable();
                        }

                        updateActionButtons();
                    }
                }
        );

        return panel;
    }

    // =====================================================
    // TABLE RENDERERS
    // =====================================================

    // ID and Quantity are centered, Price is right-aligned
    private int columnAlignment(int column) {

        if (column == 0 || column == 7) return SwingConstants.CENTER;
        if (column == 6) return SwingConstants.RIGHT;

        return SwingConstants.LEFT;
    }

    private DefaultTableCellRenderer createHeaderRenderer() {

        return new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {

                super.getTableCellRendererComponent(
                        table, value, false, false, row, column
                );

                int modelColumn =
                        table.convertColumnIndexToModel(column);

                setBackground(TABLE_HEADER);
                setForeground(WHITE);
                setFont(new Font("Arial", Font.BOLD, 11));
                setHorizontalAlignment(columnAlignment(modelColumn));

                // Must be set here, because super resets the border
                setBorder(new EmptyBorder(0, 10, 0, 10));

                // Arrow showing which column is sorted
                Icon sortIcon = null;

                if (table.getRowSorter() != null
                        && !table.getRowSorter().getSortKeys().isEmpty()) {

                    RowSorter.SortKey key =
                            table.getRowSorter().getSortKeys().get(0);

                    if (key.getColumn() == modelColumn) {

                        if (key.getSortOrder() != SortOrder.UNSORTED) {
                            sortIcon = createSortIcon(
                                    key.getSortOrder() == SortOrder.ASCENDING
                            );
                        }
                    }
                }

                setIcon(sortIcon);
                setHorizontalTextPosition(SwingConstants.LEADING);

                return this;
            }
        };
    }

    // Small white triangle that is visible on the dark header
    private Icon createSortIcon(boolean ascending) {

        return new Icon() {

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2.setColor(WHITE);

                int base = ascending ? y + 7 : y + 2;
                int tip = ascending ? y + 2 : y + 7;

                g2.fillPolygon(
                        new int[]{x, x + 8, x + 4},
                        new int[]{base, base, tip},
                        3
                );
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 8;
            }

            @Override
            public int getIconHeight() {
                return 9;
            }
        };
    }

    private DefaultTableCellRenderer createCellRenderer(int modelColumn) {

        return new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {

                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );

                setHorizontalAlignment(columnAlignment(modelColumn));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setForeground(MAIN_TEXT);
                setFont(table.getFont());
                setToolTipText(null);

                if (value == null) {
                    setText("—");
                } else if (modelColumn == 6 && value instanceof Number) {
                    setText(
                            currencyFormat.format(
                                    ((Number) value).doubleValue()
                            )
                    );
                } else if (modelColumn >= 1 && modelColumn <= 4) {
                    // Full text on hover, in case it is cut off
                    setToolTipText(value.toString());
                }

                if (modelColumn == 7
                        && value instanceof Integer
                        && (Integer) value <= LOW_STOCK_LIMIT) {

                    setForeground(LOW_STOCK);
                    setFont(table.getFont().deriveFont(Font.BOLD));
                    setToolTipText("Low stock");
                }

                return this;
            }
        };
    }

    // =====================================================
    // PRODUCT FORM PANEL
    // =====================================================

    private JPanel createFormPanel() {

        JPanel formPanel = new JPanel(new BorderLayout(0, 8));
        formPanel.setBackground(CARD);

        formPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(10, 16, 10, 16)
                )
        );

        // Form heading
        JLabel lblFormTitle = new JLabel("Product Information");

        lblFormTitle.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        lblFormTitle.setForeground(MAIN_TEXT);

        // Create fields
        txtName = createTextField();
        txtUnit = createTextField();
        txtPrice = createTextField();
        txtQty = createTextField();

        cmbCategory = new JComboBox<>();
        cmbBrand = new JComboBox<>();
        cmbSupplier = new JComboBox<>();

        styleComboBox(cmbCategory);
        styleComboBox(cmbBrand);
        styleComboBox(cmbSupplier);

        lblDate = new JLabel(LocalDate.now().toString());

        lblDate.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        lblDate.setForeground(MAIN_TEXT);
        lblDate.setOpaque(true);
        lblDate.setBackground(
                INPUT_BG
        );

        lblDate.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(6, 10, 6, 10)
                )
        );

        lblDate.setPreferredSize(new Dimension(150, 34));

        // Add buttons beside dropdowns
        JButton btnAddCategory = createButton(
                "+",
                NEUTRAL,
                ACCENT_LIGHT
        );

        JButton btnAddBrand = createButton(
                "+",
                NEUTRAL,
                ACCENT_LIGHT
        );

        JButton btnAddSupplier = createButton(
                "+",
                NEUTRAL,
                ACCENT_LIGHT
        );

        btnAddCategory.setToolTipText("Add Category");
        btnAddBrand.setToolTipText("Add Brand");
        btnAddSupplier.setToolTipText("Add Supplier");

        // Form grid
        JPanel grid = new JPanel(
                new GridLayout(2, 4, 14, 8)
        );

        grid.setBackground(CARD);

        grid.add(createField("PRODUCT NAME", txtName));

        grid.add(
                createComboField(
                        "CATEGORY",
                        cmbCategory,
                        btnAddCategory
                )
        );

        grid.add(
                createComboField(
                        "BRAND",
                        cmbBrand,
                        btnAddBrand
                )
        );

        grid.add(
                createComboField(
                        "SUPPLIER",
                        cmbSupplier,
                        btnAddSupplier
                )
        );

        grid.add(createField("UNIT", txtUnit));
        grid.add(createField("PRICE (PHP)", txtPrice));
        grid.add(createField("QUANTITY", txtQty));
        grid.add(createField("DATE ADDED", lblDate));

        // CRUD buttons
        JButton btnAdd = createButton(
                "+  Add Product",
                ACCENT,
                WHITE
        );

        btnUpdate = createButton(
                "Update",
                GREEN,
                WHITE
        );

        btnDelete = createButton(
                "Delete",
                RED,
                WHITE
        );

        JButton btnClear = createButton(
                "Clear Form",
                NEUTRAL,
                MAIN_TEXT
        );

        // Enabled only when a product is selected
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);

        // Button panel
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 9, 0)
        );

        buttonPanel.setBackground(CARD);

        buttonPanel.add(btnClear);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnAdd);

        // Main form header
        JPanel heading = new JPanel(new BorderLayout());
        heading.setBackground(CARD);
        heading.add(lblFormTitle, BorderLayout.WEST);
        heading.add(buttonPanel, BorderLayout.EAST);

        formPanel.add(heading, BorderLayout.NORTH);
        formPanel.add(grid, BorderLayout.CENTER);

        // =================================================
        // BUTTON EVENTS
        // =================================================

        btnAdd.addActionListener(e -> addProduct());

        btnUpdate.addActionListener(e -> updateProduct());

        btnDelete.addActionListener(e -> deleteProduct());

        btnClear.addActionListener(e -> clearForm());

        btnAddCategory.addActionListener(e -> addNewCategory());

        btnAddBrand.addActionListener(e -> addNewBrand());

        btnAddSupplier.addActionListener(e -> addNewSupplier());

        return formPanel;
    }

    // =====================================================
    // CREATE FORM FIELD
    // =====================================================

    private JPanel createField(
            String title,
            JComponent component
    ) {

        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(
                new BoxLayout(fieldPanel, BoxLayout.Y_AXIS)
        );

        fieldPanel.setBackground(CARD);

        JLabel label = new JLabel(title);

        label.setFont(
                new Font("Arial", Font.BOLD, 10)
        );

        label.setForeground(GRAY_TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (component instanceof JTextField) {
            component.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 34)
            );
        }

        if (component instanceof JLabel) {
            component.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 34)
            );
        }

        fieldPanel.add(label);
        fieldPanel.add(Box.createVerticalStrut(4));
        fieldPanel.add(component);

        return fieldPanel;
    }

    // =====================================================
    // CREATE DROPDOWN FIELD
    // =====================================================

    private JPanel createComboField(
            String title,
            JComboBox<?> combo,
            JButton addButton
    ) {

        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(
                new BoxLayout(fieldPanel, BoxLayout.Y_AXIS)
        );

        fieldPanel.setBackground(CARD);

        JLabel label = new JLabel(title);

        label.setFont(
                new Font("Arial", Font.BOLD, 10)
        );

        label.setForeground(GRAY_TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel comboPanel = new JPanel(new BorderLayout(5, 0));
        comboPanel.setBackground(CARD);
        // Same alignment as the label, so the label stays on the left
        comboPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        comboPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34)
        );

        comboPanel.add(combo, BorderLayout.CENTER);
        comboPanel.add(addButton, BorderLayout.EAST);

        fieldPanel.add(label);
        fieldPanel.add(Box.createVerticalStrut(4));
        fieldPanel.add(comboPanel);

        return fieldPanel;
    }

    // =====================================================
    // CREATE TEXT FIELD
    // =====================================================

    private JTextField createTextField() {

        JTextField field = new JTextField();

        field.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        styleInputColors(field);

        field.setPreferredSize(
                new Dimension(150, 34)
        );

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1),
                        new EmptyBorder(5, 10, 5, 10)
                )
        );

        return field;
    }

    // Dark background, light text, cursor and selection
    private void styleInputColors(JTextField field) {

        field.setBackground(INPUT_BG);
        field.setForeground(MAIN_TEXT);
        field.setCaretColor(MAIN_TEXT);
        field.setSelectionColor(SELECTION);
        field.setSelectedTextColor(MAIN_TEXT);
    }

    // =====================================================
    // STYLE COMBOBOX
    // =====================================================

    private void styleComboBox(JComboBox<?> combo) {

        // Flat dropdown that matches the text fields
        combo.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                JButton arrow = new JButton() {

                    @Override
                    protected void paintComponent(Graphics g) {

                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON
                        );
                        g2.setColor(INPUT_BG);
                        g2.fillRect(0, 0, getWidth(), getHeight());

                        int x = getWidth() / 2;
                        int y = getHeight() / 2;

                        g2.setColor(GRAY_TEXT);
                        g2.fillPolygon(
                                new int[]{x - 4, x + 5, x},
                                new int[]{y - 2, y - 2, y + 3},
                                3
                        );
                        g2.dispose();
                    }
                };

                arrow.setBorder(new EmptyBorder(0, 0, 0, 0));
                arrow.setPreferredSize(new Dimension(28, 28));

                return arrow;
            }

            @Override
            public void paintCurrentValueBackground(
                    Graphics g,
                    Rectangle bounds,
                    boolean hasFocus
            ) {

                g.setColor(INPUT_BG);
                g.fillRect(
                        bounds.x, bounds.y,
                        bounds.width, bounds.height
                );
            }
        });

        combo.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                setBorder(new EmptyBorder(4, 8, 4, 8));
                setForeground(MAIN_TEXT);

                // index -1 is the closed dropdown itself
                setBackground(
                        isSelected && index >= 0
                                ? SELECTION
                                : INPUT_BG
                );

                return this;
            }
        });

        combo.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        combo.setBackground(INPUT_BG);
        combo.setForeground(MAIN_TEXT);
        combo.setBorder(new LineBorder(BORDER, 1));

        combo.setPreferredSize(
                new Dimension(130, 34)
        );
    }

    // =====================================================
    // CREATE BUTTON
    // =====================================================

    private JButton createButton(
            String text,
            Color background,
            Color foreground
    ) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 11)
        );

        button.setBackground(background);
        button.setForeground(foreground);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                new EmptyBorder(8, 15, 8, 15)
        );

        Color hoverColor = background.darker();

        button.addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (button.isEnabled()) {
                            button.setBackground(hoverColor);
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (button.isEnabled()) {
                            button.setBackground(background);
                        }
                    }
                }
        );

        // Gray background while disabled
        button.addPropertyChangeListener(
                "enabled",
                e -> button.setBackground(
                        button.isEnabled() ? background : DISABLED_BG
                )
        );

        return button;
    }

    // =====================================================
    // LOAD PRODUCTS
    // =====================================================

    private void loadProducts() {

        model.setRowCount(0);
        tableProducts.clear();

        List<Product> products =
                productDAO.getAllProducts();

        if (products == null) {
            products = new ArrayList<>();
        }

        for (Product p : products) {

            Category cat =
                    categoryDAO.getCategoryById(
                            p.getCategoryId()
                    );

            Brand brand =
                    brandDAO.getBrandById(
                            p.getBrandId()
                    );

            Supplier supplier =
                    supplierDAO.getSupplierById(
                            p.getSupplierId()
                    );

            // Keep product object for accurate row selection
            tableProducts.add(p);

            // Add display values to the table
            model.addRow(
                    new Object[]{
                            p.getId(),
                            p.getName(),
                            displayName(cat),
                            displayName(brand),
                            displayName(supplier),
                            p.getUnit(),
                            p.getPrice(),
                            p.getQuantity(),
                            p.getDateAdded()
                    }
            );
        }

        updateDashboard(products);

        // Keep the current search applied after reloading
        applyFilter();
        updateActionButtons();
    }

    // =====================================================
    // CONVERT OBJECT TO DISPLAY NAME
    // =====================================================

    private String displayName(Object object) {

        return object == null ? "—" : object.toString();
    }

    // =====================================================
    // UPDATE DASHBOARD CARDS
    // =====================================================

    private void updateDashboard(List<Product> products) {

        int productCount = products.size();

        int totalQuantity = 0;

        double inventoryValue = 0;

        for (Product p : products) {

            totalQuantity += p.getQuantity();

            inventoryValue +=
                    p.getPrice() * p.getQuantity();
        }

        lblProductCount.setText(
                String.valueOf(productCount)
        );

        lblTotalQuantity.setText(
                String.valueOf(totalQuantity)
        );

        lblInventoryValue.setText(
                currencyFormat.format(inventoryValue)
        );
    }

    // =====================================================
    // UPDATE TABLE COUNT
    // =====================================================

    private void updateTableCount() {

        int visibleRows = table.getRowCount();

        if (visibleRows == 0) {
            lblTableCount.setText("No products found");
        } else if (visibleRows == 1) {
            lblTableCount.setText("1 product");
        } else {
            lblTableCount.setText(visibleRows + " products");
        }
    }

    // =====================================================
    // UPDATE / DELETE BUTTON STATE
    // =====================================================

    private void updateActionButtons() {

        boolean hasSelection = getSelectedProduct() != null;

        btnUpdate.setEnabled(hasSelection);
        btnDelete.setEnabled(hasSelection);
    }

    // =====================================================
    // SEARCH PRODUCTS
    // =====================================================

    private void searchProducts() {

        applyFilter();

        if (table.getRowCount() == 0) {

            Toolkit.getDefaultToolkit().beep();
        }
    }

    private void applyFilter() {

        String keyword =
                txtSearch.getText().trim();

        if (keyword.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(keyword)
                    )
            );
        }

        updateTableCount();
        table.repaint();
    }

    // =====================================================
    // LOAD DROPDOWNS
    // =====================================================

    private void loadDropdowns() {

        cmbCategory.removeAllItems();

        for (Category c : categoryDAO.getAllCategories()) {
            cmbCategory.addItem(c);
        }

        cmbBrand.removeAllItems();

        for (Brand b : brandDAO.getAllBrands()) {
            cmbBrand.addItem(b);
        }

        cmbSupplier.removeAllItems();

        for (Supplier s : supplierDAO.getAllSuppliers()) {
            cmbSupplier.addItem(s);
        }
    }

    // =====================================================
    // SELECT DROPDOWN VALUES USING DATABASE ID
    // =====================================================

    private void selectCategoryById(int id) {

        for (int i = 0; i < cmbCategory.getItemCount(); i++) {

            Category category = cmbCategory.getItemAt(i);

            if (category.getId() == id) {
                cmbCategory.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectBrandById(int id) {

        for (int i = 0; i < cmbBrand.getItemCount(); i++) {

            Brand brand = cmbBrand.getItemAt(i);

            if (brand.getId() == id) {
                cmbBrand.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectSupplierById(int id) {

        for (int i = 0; i < cmbSupplier.getItemCount(); i++) {

            Supplier supplier = cmbSupplier.getItemAt(i);

            if (supplier.getId() == id) {
                cmbSupplier.setSelectedIndex(i);
                return;
            }
        }
    }

    // =====================================================
    // SELECT NEWLY ADDED DROPDOWN ITEM
    // =====================================================

    private <T> void selectItemByName(
            JComboBox<T> combo,
            String name
    ) {

        for (int i = 0; i < combo.getItemCount(); i++) {

            T item = combo.getItemAt(i);

            if (item != null
                    && item.toString().equalsIgnoreCase(name)) {

                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // =====================================================
    // POPULATE FORM FROM SELECTED TABLE ROW
    // =====================================================

    private void populateFormFromTable() {

        Product p = getSelectedProduct();

        if (p == null) {
            return;
        }

        txtName.setText(p.getName());

        selectCategoryById(p.getCategoryId());
        selectBrandById(p.getBrandId());
        selectSupplierById(p.getSupplierId());

        txtUnit.setText(p.getUnit());

        txtPrice.setText(
                String.valueOf(p.getPrice())
        );

        txtQty.setText(
                String.valueOf(p.getQuantity())
        );

        lblDate.setText(
                p.getDateAdded() == null
                        ? "—"
                        : p.getDateAdded().toString()
        );
    }

    // =====================================================
    // GET SELECTED PRODUCT
    // =====================================================

    private Product getSelectedProduct() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int modelRow =
                table.convertRowIndexToModel(selectedRow);

        if (modelRow < 0 || modelRow >= tableProducts.size()) {
            return null;
        }

        return tableProducts.get(modelRow);
    }

    // =====================================================
    // VALIDATE AND BUILD PRODUCT OBJECT
    // =====================================================

    private Product buildProductFromForm(
            Product existingProduct
    ) {

        String name = txtName.getText().trim();
        String unit = txtUnit.getText().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter the product name."
            );
        }

        if (unit.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter the unit."
            );
        }

        Category category =
                (Category) cmbCategory.getSelectedItem();

        Brand brand =
                (Brand) cmbBrand.getSelectedItem();

        Supplier supplier =
                (Supplier) cmbSupplier.getSelectedItem();

        if (category == null) {
            throw new IllegalArgumentException(
                    "Please add or select a category."
            );
        }

        if (brand == null) {
            throw new IllegalArgumentException(
                    "Please add or select a brand."
            );
        }

        if (supplier == null) {
            throw new IllegalArgumentException(
                    "Please add or select a supplier."
            );
        }

        double price;

        try {
            price = Double.parseDouble(
                    txtPrice.getText()
                            .trim()
                            .replace(",", "")
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid product price."
            );
        }

        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(
                    "Price must be a valid non-negative number."
            );
        }

        int quantity;

        try {
            quantity = Integer.parseInt(
                    txtQty.getText().trim()
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid whole-number quantity."
            );
        }

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative."
            );
        }

        Product p = new Product();

        if (existingProduct != null) {
            p.setId(existingProduct.getId());
        }

        p.setName(name);
        p.setCategoryId(category.getId());
        p.setBrandId(brand.getId());
        p.setSupplierId(supplier.getId());
        p.setUnit(unit);
        p.setPrice(price);
        p.setQuantity(quantity);

        if (existingProduct == null) {

            p.setDateAdded(LocalDate.now());

        } else {

            // Keep the original date (it may be empty)
            p.setDateAdded(existingProduct.getDateAdded());
        }

        return p;
    }

    // =====================================================
    // ADD PRODUCT
    // =====================================================

    private void addProduct() {

        try {

            Product p = buildProductFromForm(null);

            if (productDAO.addProduct(p)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Product successfully added!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadProducts();
                clearForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to add the product.",
                        "Operation Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Product Validation",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // =====================================================
    // UPDATE PRODUCT
    // =====================================================

    private void updateProduct() {

        Product selectedProduct = getSelectedProduct();

        if (selectedProduct == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product from the table.",
                    "No Product Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            Product p =
                    buildProductFromForm(selectedProduct);

            if (productDAO.updateProduct(p)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Product successfully updated!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadProducts();
                clearForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to update the product.",
                        "Operation Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Product Validation",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // =====================================================
    // DELETE PRODUCT
    // =====================================================

    private void deleteProduct() {

        Product selectedProduct = getSelectedProduct();

        if (selectedProduct == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product to delete.",
                    "No Product Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this product?\n\n"
                        + selectedProduct.getName(),
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            if (productDAO.deleteProduct(
                    selectedProduct.getId()
            )) {

                JOptionPane.showMessageDialog(
                        this,
                        "Product successfully deleted!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadProducts();
                clearForm();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to delete the product.",
                        "Operation Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // =====================================================
    // CLEAR FORM
    // =====================================================

    private void clearForm() {

        table.clearSelection();

        txtName.setText("");
        txtUnit.setText("");
        txtPrice.setText("");
        txtQty.setText("");

        if (cmbCategory.getItemCount() > 0) {
            cmbCategory.setSelectedIndex(0);
        }

        if (cmbBrand.getItemCount() > 0) {
            cmbBrand.setSelectedIndex(0);
        }

        if (cmbSupplier.getItemCount() > 0) {
            cmbSupplier.setSelectedIndex(0);
        }

        lblDate.setText(
                LocalDate.now().toString()
        );

        txtName.requestFocusInWindow();
    }

    // =====================================================
    // ADD NEW CATEGORY
    // =====================================================

    private void addNewCategory() {

        addNewItem(
                cmbCategory,
                "Category",
                name -> categoryDAO.addCategory(new Category(0, name))
        );
    }

    // =====================================================
    // ADD NEW BRAND
    // =====================================================

    private void addNewBrand() {

        addNewItem(
                cmbBrand,
                "Brand",
                name -> brandDAO.addBrand(new Brand(0, name))
        );
    }

    // =====================================================
    // ADD NEW SUPPLIER
    // =====================================================

    private void addNewSupplier() {

        addNewItem(
                cmbSupplier,
                "Supplier",
                name -> supplierDAO.addSupplier(new Supplier(0, name))
        );
    }

    // =====================================================
    // SHARED "ADD NEW ITEM" LOGIC
    // =====================================================

    private <T> void addNewItem(
            JComboBox<T> combo,
            String type,
            Predicate<String> save
    ) {

        String input = JOptionPane.showInputDialog(
                this,
                "Enter new " + type.toLowerCase() + " name:",
                "Add " + type,
                JOptionPane.PLAIN_MESSAGE
        );

        // Cancel was pressed
        if (input == null) {
            return;
        }

        String name = input.trim();

        if (name.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a " + type.toLowerCase() + " name.",
                    "Add " + type,
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Check for a duplicate name
        for (int i = 0; i < combo.getItemCount(); i++) {

            if (combo.getItemAt(i).toString().equalsIgnoreCase(name)) {

                combo.setSelectedIndex(i);

                JOptionPane.showMessageDialog(
                        this,
                        type + " \"" + name + "\" already exists.",
                        "Add " + type,
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }
        }

        if (!save.test(name)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to add the " + type.toLowerCase() + ".",
                    "Operation Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Reloading resets the dropdowns, so remember the selections
        String category = String.valueOf(cmbCategory.getSelectedItem());
        String brand = String.valueOf(cmbBrand.getSelectedItem());
        String supplier = String.valueOf(cmbSupplier.getSelectedItem());

        loadDropdowns();

        selectItemByName(cmbCategory, category);
        selectItemByName(cmbBrand, brand);
        selectItemByName(cmbSupplier, supplier);
        selectItemByName(combo, name);

        JOptionPane.showMessageDialog(
                this,
                type + " successfully added!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

}
