import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;


public class HomeScreenPanel extends JPanel {

    // Define colors
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color SECTION_BORDER_COLOR = Color.LIGHT_GRAY;
    private static final Color GREEN_COLOR = new Color(0x2E, 0xCC, 0x71);
    private static final Color RED_COLOR = new Color(0xE7, 0x4C, 0x3C);
    private static final Color TABLE_HEADER_BG = new Color(0xEC, 0xF0, 0xF1);
    private static final Color TABLE_GRID_COLOR = new Color(0xBD, 0xC3, 0xC7);

    // Table models and tables
    private DefaultTableModel investedAssetsTableModel;
    private JTable marketChangesTable;
    private JTable investedAssetsTable;
    private JTable bestPerformanceTable;
    private JTable worstPerformanceTable;

    // Single shared graph panel
    private GraphPanel sharedGraphPanel;
    private JLabel graphTitleLabel; // Label to show which asset is graphed

    // Mock data for current prices
    private static final Map<String, Double> MOCK_CURRENT_PRICES = new HashMap<>();
    static {
        MOCK_CURRENT_PRICES.put("Gold", 2355.80);
        MOCK_CURRENT_PRICES.put("Silver", 31.10);
        MOCK_CURRENT_PRICES.put("Platinum", 1045.50);
        MOCK_CURRENT_PRICES.put("USD/EUR", 0.88);
        MOCK_CURRENT_PRICES.put("USD/JPY", 157.10);
        MOCK_CURRENT_PRICES.put("GBP/USD", 1.26);
        MOCK_CURRENT_PRICES.put("S&P 500", 5899.35);
        MOCK_CURRENT_PRICES.put("NASDAQ", 19350.0);
        MOCK_CURRENT_PRICES.put("EUR/USD", 1.075);
        MOCK_CURRENT_PRICES.put("USD/CNY", 7.24);
        MOCK_CURRENT_PRICES.put("USD/INR", 83.15);
        MOCK_CURRENT_PRICES.put("USD/RUB", 91.00);
    }

    // Mock historical data cache
    private static final Map<String, List<Double>> MOCK_HISTORICAL_DATA = new HashMap<>();
    private static final Random random = new Random();

    public HomeScreenPanel() {
        super(new BorderLayout(10, 10)); // Use BorderLayout for overall structure
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- Panel for Tables (Center) ---
        JPanel tablesPanel = new JPanel();
        tablesPanel.setLayout(new BoxLayout(tablesPanel, BoxLayout.Y_AXIS)); // Stack tables vertically
        tablesPanel.setBackground(PANEL_BG);

        // --- 1. Market Changes Section ---
        JScrollPane marketChangesScrollPane = createMarketChangesTable();
        marketChangesTable = (JTable) marketChangesScrollPane.getViewport().getView();
        JPanel marketChangesSection = createSectionPanel("Market Changes", marketChangesScrollPane);
        tablesPanel.add(marketChangesSection);
        tablesPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Spacer

        // --- 2. Invested Assets Section ---
        Component investedAssetsComponent = createInvestedAssetsComponent();
        investedAssetsTable = findTableInComponent(investedAssetsComponent);
        JPanel investedAssetsSection = createSectionPanel("Invested Assets", investedAssetsComponent);
        tablesPanel.add(investedAssetsSection);
        tablesPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Spacer

        // --- Panel for Best/Worst Performance (Side-by-side) ---
        JPanel performancePanel = new JPanel(new GridLayout(1, 2, 10, 0)); // 1 row, 2 columns, horizontal gap
        performancePanel.setBackground(PANEL_BG);

        // --- 3. Best Performance Section ---
        JScrollPane bestPerformanceScrollPane = createBestPerformanceTable();
        bestPerformanceTable = (JTable) bestPerformanceScrollPane.getViewport().getView();
        JPanel bestPerformanceSection = createSectionPanel("Best Performance (7d)", bestPerformanceScrollPane);
        performancePanel.add(bestPerformanceSection);

        // --- 4. Worst Performance Section ---
        JScrollPane worstPerformanceScrollPane = createWorstPerformanceTable();
        worstPerformanceTable = (JTable) worstPerformanceScrollPane.getViewport().getView();
        JPanel worstPerformanceSection = createSectionPanel("Worst Performance (7d)", worstPerformanceScrollPane);
        performancePanel.add(worstPerformanceSection);

        tablesPanel.add(performancePanel);

        // --- Shared Graph Panel (South) ---
        JPanel graphContainerPanel = new JPanel(new BorderLayout(5, 5));
        graphContainerPanel.setBackground(PANEL_BG);
        graphContainerPanel.setBorder(createTitledBorder("Selected Asset Trend"));

        graphTitleLabel = new JLabel("Select an asset from the tables above to view its trend.", SwingConstants.CENTER);
        graphTitleLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        graphContainerPanel.add(graphTitleLabel, BorderLayout.NORTH);

        sharedGraphPanel = new GraphPanel(new ArrayList<>(), true); // Initialize empty, force axes
        sharedGraphPanel.setPreferredSize(new Dimension(600, 150)); // Give it a reasonable size
        graphContainerPanel.add(sharedGraphPanel, BorderLayout.CENTER);

        // Add panels to the main layout
        add(tablesPanel, BorderLayout.CENTER);
        add(graphContainerPanel, BorderLayout.SOUTH);

        // Add selection listeners to tables
        addTableSelectionListener(marketChangesTable, sharedGraphPanel);
        addTableSelectionListener(investedAssetsTable, sharedGraphPanel);
        addTableSelectionListener(bestPerformanceTable, sharedGraphPanel);
        addTableSelectionListener(worstPerformanceTable, sharedGraphPanel);

        // Initial data load for invested assets
        refreshInvestedAssetsTable();
    }

    // Helper to find JTable within a component hierarchy
    private JTable findTableInComponent(Component component) {
        if (component instanceof JTable) {
            return (JTable) component;
        } else if (component instanceof JScrollPane) {
            return findTableInComponent(((JScrollPane) component).getViewport().getView());
        } else if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                JTable table = findTableInComponent(child);
                if (table != null) {
                    return table;
                }
            }
        }
        return null;
    }

    // Helper method to add selection listener
    private void addTableSelectionListener(JTable table, GraphPanel graphPanel) {
        if (table == null || graphPanel == null) {
            System.err.println("Warning: Cannot add listener - table or graph panel is null.");
            return;
        }
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                    // Check if this table is the source of the event
                    // This prevents updates triggered by clearing other selections
                    ListSelectionModel sourceModel = (ListSelectionModel)e.getSource();
                    if (sourceModel.equals(table.getSelectionModel())) {
                        int selectedRow = table.getSelectedRow();
                        String assetName = table.getValueAt(selectedRow, 0).toString();
                        String cleanAssetName = assetName.split(" \t")[0]; // Clean up name
                        
                        System.out.println("Table selection changed: " + cleanAssetName);
                        List<Double> data = getMockDataForAsset(cleanAssetName);
                        graphPanel.setDataPoints(data);
                        graphTitleLabel.setText("Trend for: " + assetName); // Update title
                        graphTitleLabel.setFont(new Font("Arial", Font.BOLD, 13));
                        
                        // Deselect rows in other tables
                        clearOtherTableSelections(table);
                    }
                } else if (table.getSelectedRow() == -1 && !e.getValueIsAdjusting()) {
                     // Optional: Check if ALL tables have no selection, then clear graph
                     if (areAllTablesDeselected()) {
                         graphPanel.setDataPoints(new ArrayList<>());
                         graphTitleLabel.setText("Select an asset from the tables above to view its trend.");
                         graphTitleLabel.setFont(new Font("Arial", Font.ITALIC, 12));
                     }
                }
            }
        });
    }
    
    // Helper to check if all tables have no selection
    private boolean areAllTablesDeselected() {
        JTable[] allTables = {marketChangesTable, investedAssetsTable, bestPerformanceTable, worstPerformanceTable};
        for (JTable table : allTables) {
            if (table != null && table.getSelectedRow() != -1) {
                return false; // Found a selected row
            }
        }
        return true; // No table has a selected row
    }

    // Helper to clear selections in other tables
    private void clearOtherTableSelections(JTable currentTable) {
        JTable[] allTables = {marketChangesTable, investedAssetsTable, bestPerformanceTable, worstPerformanceTable};
        for (JTable table : allTables) {
            if (table != null && table != currentTable) {
                table.clearSelection();
            }
        }
    }

    // --- Helper method to create a section (now only contains the table) ---
    private JPanel createSectionPanel(String title, Component tableComponent) {
        JPanel sectionPanel = new JPanel(new BorderLayout()); // Use BorderLayout for title + table
        sectionPanel.setBorder(createTitledBorder(title));
        sectionPanel.setBackground(PANEL_BG);
        sectionPanel.add(tableComponent, BorderLayout.CENTER);
        return sectionPanel;
    }

    // --- Table Creation Methods ---
    private JScrollPane createMarketChangesTable() {
        String[] columnNames = {"Asset", "Old Price", "New Price"};
        Object[][] data = {
            {"USD/EUR", 0.92, 0.93},
            {"GBP/USD", 1.27, 1.26},
            {"USD/JPY", 157.05, 157.10},
            {"USD/CNY", 7.25, 7.24},
            {"USD/INR", 83.10, 83.15},
            {"USD/RUB", 90.50, 91.00},
            {"Gold (XAU/USD)", 2350.50, 2355.80},
            {"Silver (XAG/USD)", 30.80, 31.10},
            {"Platinum (XPT/USD)", 1050.00, 1045.50}
        };
        JTable table = createStyledTable(data, columnNames);
        return new JScrollPane(table);
    }

    private Component createInvestedAssetsComponent() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(PANEL_BG);
        String[] columnNames = {"Asset", "Buying Price", "Current Price", "% Change", " "};
        investedAssetsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = createStyledTable(investedAssetsTableModel);
        table.getColumnModel().getColumn(3).setCellRenderer(new PercentageChangeRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new TrendArrowRenderer());
        table.getColumnModel().getColumn(4).setPreferredWidth(30);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    public void refreshInvestedAssetsTable() {
        if (investedAssetsTableModel == null) return;
        int selectedRow = -1;
        String selectedAsset = null;
        if (investedAssetsTable != null) {
             selectedRow = investedAssetsTable.getSelectedRow();
             if (selectedRow != -1) {
                 selectedAsset = (String) investedAssetsTableModel.getValueAt(selectedRow, 0);
             }
        }
        
        investedAssetsTableModel.setRowCount(0);
        List<InvestedAsset> assets = DataManager.getInvestedAssets();
        int newSelectedRow = -1;
        for (int i = 0; i < assets.size(); i++) {
            InvestedAsset asset = assets.get(i);
            double currentPrice = MOCK_CURRENT_PRICES.getOrDefault(asset.name(), asset.buyingPrice());
            double percentageChange = (asset.buyingPrice() != 0) ? ((currentPrice - asset.buyingPrice()) / asset.buyingPrice()) * 100 : 0.0;
            String trend = (percentageChange >= 0) ? "↑" : "↓";
            investedAssetsTableModel.addRow(new Object[]{asset.name(), asset.buyingPrice(), currentPrice, percentageChange, trend});
            if (asset.name().equals(selectedAsset)) {
                newSelectedRow = i;
            }
        }
        
        if (newSelectedRow != -1 && investedAssetsTable != null) {
            investedAssetsTable.setRowSelectionInterval(newSelectedRow, newSelectedRow);
        }
    }

    private JScrollPane createBestPerformanceTable() {
        String[] bestCols = {"Asset", "% Change", "Current"};
        Object[][] bestData = {
            {"Silver", 5.8, 31.10},
            {"USD/JPY", 1.2, 157.10},
            {"Gold", 0.9, 2355.80}
        };
        JTable table = createStyledTable(bestData, bestCols);
        table.getColumnModel().getColumn(1).setCellRenderer(new PercentageChangeRenderer());
        return new JScrollPane(table);
    }

    private JScrollPane createWorstPerformanceTable() {
        String[] worstCols = {"Asset", "% Change", "Current"};
        Object[][] worstData = {
            {"Platinum", -2.1, 1045.50},
            {"GBP/USD", -0.8, 1.26},
            {"EUR/USD", -0.5, 1.075}
        };
        JTable table = createStyledTable(worstData, worstCols);
        table.getColumnModel().getColumn(1).setCellRenderer(new PercentageChangeRenderer());
        return new JScrollPane(table);
    }

    // --- Mock Data Generation ---
    private List<Double> getMockDataForAsset(String assetName) {
        if (MOCK_HISTORICAL_DATA.containsKey(assetName)) {
            return MOCK_HISTORICAL_DATA.get(assetName);
        }
        List<Double> data = new ArrayList<>();
        double startValue = MOCK_CURRENT_PRICES.getOrDefault(assetName, 100.0);
        if (startValue <= 0) startValue = 1.0;
        int numPoints = 20;
        double currentValue = startValue * (0.9 + random.nextDouble() * 0.2);
        for (int i = 0; i < numPoints; i++) {
            data.add(currentValue);
            double changePercent = (random.nextDouble() - 0.48) * 0.1;
            currentValue *= (1 + changePercent);
            if (currentValue <= 0) currentValue = startValue * 0.1;
        }
        MOCK_HISTORICAL_DATA.put(assetName, data);
        return data;
    }

    // --- Helper Methods ---
    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECTION_BORDER_COLOR), title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        return border;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        styleTable(table);
        return table;
    }

    private JTable createStyledTable(Object[][] data, String[] columnNames) {
        DefaultTableModel model = new DefaultTableModel(data, columnNames) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        return table;
    }

    private void styleTable(JTable table) {
        table.setFillsViewportHeight(false);
        table.setRowHeight(25);
        table.setGridColor(TABLE_GRID_COLOR);
        table.setShowGrid(true);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(Color.BLACK);
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBorder(BorderFactory.createLineBorder(TABLE_GRID_COLOR));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);

        for (int i = 0; i < table.getColumnCount(); i++) {
            String headerText = table.getColumnName(i);
            if (headerText.contains("Price") || headerText.contains("Current") || headerText.contains("Change")) {
                table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
            } else if (!headerText.equals("Asset") && !headerText.trim().isEmpty()) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Object.class));
    }

    // --- Custom Renderers ---
    private static class PercentageChangeRenderer extends DefaultTableCellRenderer {
        public PercentageChangeRenderer() { setHorizontalAlignment(JLabel.RIGHT); }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value instanceof Number) {
                double percentage = ((Number) value).doubleValue();
                setText(String.format("%.2f%%  ", percentage));
                c.setForeground(percentage >= 0 ? GREEN_COLOR : RED_COLOR);
            } else {
                setText(value != null ? value.toString() : "-");
                c.setForeground(table.getForeground());
            }
            return c;
        }
    }

    private static class TrendArrowRenderer extends DefaultTableCellRenderer {
        public TrendArrowRenderer() { setHorizontalAlignment(JLabel.CENTER); setFont(new Font("Arial", Font.BOLD, 16)); }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value != null) {
                String text = value.toString();
                setText(text);
                if ("↑".equals(text)) c.setForeground(GREEN_COLOR);
                else if ("↓".equals(text)) c.setForeground(RED_COLOR);
                else { setText("-"); c.setForeground(table.getForeground()); }
            } else { setText("-"); c.setForeground(table.getForeground()); }
            return c;
        }
    }
}

