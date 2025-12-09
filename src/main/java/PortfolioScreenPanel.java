import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.AbstractCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Arrays; // Import Arrays
import java.util.EventObject; // Import EventObject

public class PortfolioScreenPanel extends JPanel implements ActionListener {

    // Define colors (consistent with other panels)
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color SECTION_BORDER_COLOR = Color.LIGHT_GRAY;
    private static final Color GREEN_COLOR = new Color(0x2E, 0xCC, 0x71);
    private static final Color RED_COLOR = new Color(0xE7, 0x4C, 0x3C);
    private static final Color TABLE_HEADER_BG = new Color(0xEC, 0xF0, 0xF1);
    private static final Color TABLE_GRID_COLOR = new Color(0xBD, 0xC3, 0xC7);

    // Dropdowns
    private JComboBox<String> categoryDropdown;
    private JComboBox<String> assetDropdown;
    private JComboBox<String> timePeriodDropdown;

    // Tables
    private JTable investedAssetsTable;
    private DefaultTableModel investedAssetsTableModel;
    private JTable interestedAssetsTable;
    private DefaultTableModel interestedAssetsTableModel;

    // Buttons
    private JButton addInvestedAssetButton;
    private JButton addInterestedAssetButton;

    // Reference to the main application for callbacks
    private NewFintrack fintrackApp;

    // Mock data for dropdowns
    private static final String[] CATEGORIES = {"Commodities", "Foreign Exchange", "Stock Indices"};
    private static final Map<String, String[]> ASSETS_BY_CATEGORY = new HashMap<>();

    static {
        ASSETS_BY_CATEGORY.put("Commodities", new String[]{"Gold", "Silver", "Platinum"});
        ASSETS_BY_CATEGORY.put("Foreign Exchange", new String[]{"usd_eur", "usd_jpy", "gbp_usd", "eur_gbp", "usd_pkr", "usd_aed"}); // Example pairs
        ASSETS_BY_CATEGORY.put("Stock Indices", new String[]{"sandp500", "NASDAQ", "FTSE 100", "DAX", "Nikkei 225"});
    }
    private static final String[] TIME_PERIODS = {"30 days", "6 months", "1 year", "5 years"};

    // Mock data for current prices (needed for % calculation) - will be replaced by actual data
    private static final Map<String, Double> MOCK_CURRENT_PRICES = new HashMap<>();
    static {
        MOCK_CURRENT_PRICES.put("Gold", 2355.80);
        MOCK_CURRENT_PRICES.put("Silver", 31.10);
        MOCK_CURRENT_PRICES.put("Platinum", 1045.50);
        MOCK_CURRENT_PRICES.put("usd_eur", 0.88);
        MOCK_CURRENT_PRICES.put("usd_jpy", 157.10);
        MOCK_CURRENT_PRICES.put("gbp_usd", 1.26);
        MOCK_CURRENT_PRICES.put("usd_aed", 3.67);
        MOCK_CURRENT_PRICES.put("sandp500", 5899.35);
        MOCK_CURRENT_PRICES.put("NASDAQ", 19350.0); // Example value
        // Add more as needed
    }

    // Updated constructor to accept NewFintrack instance
    public PortfolioScreenPanel(NewFintrack app) {
        super(new BorderLayout(10, 10));
        this.fintrackApp = app;
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- Title Panel (North) ---
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(PANEL_BG);
        JLabel titleLabel = new JLabel("My Portfolio");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24)); // Larger font
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // --- Main Content Panel (Center) ---
        JPanel mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new BoxLayout(mainContentPanel, BoxLayout.Y_AXIS)); // Stack components vertically
        mainContentPanel.setBackground(PANEL_BG);

        // --- Dropdown Panel ---
        JPanel dropdownPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5)); // Center flow with gaps
        dropdownPanel.setBackground(PANEL_BG);

        categoryDropdown = new JComboBox<>(CATEGORIES);
        assetDropdown = new JComboBox<>(); // Initially empty, populated by category selection
        timePeriodDropdown = new JComboBox<>(TIME_PERIODS);

        // Add labels for clarity
        dropdownPanel.add(new JLabel("Category:"));
        dropdownPanel.add(categoryDropdown);
        dropdownPanel.add(Box.createHorizontalStrut(10)); // Spacer
        dropdownPanel.add(new JLabel("Asset:"));
        dropdownPanel.add(assetDropdown);
        dropdownPanel.add(Box.createHorizontalStrut(10)); // Spacer
        dropdownPanel.add(new JLabel("Period:"));
        dropdownPanel.add(timePeriodDropdown);

        mainContentPanel.add(dropdownPanel);
        mainContentPanel.add(Box.createVerticalStrut(15)); // Spacer

        // --- Tables Panel ---
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 15, 0)); // Two tables side-by-side
        tablesPanel.setBackground(PANEL_BG);

        // Invested Assets Table
        JPanel investedPanel = new JPanel(new BorderLayout());
        investedPanel.setBackground(PANEL_BG);
        investedPanel.setBorder(createTitledBorder("Invested Assets"));
        String[] investedCols = {"Asset", "Buying Price", "Current Price", "%", " ", "Actions"}; // Added Actions column
        investedAssetsTableModel = createNonEditableTableModel(investedCols);
        investedAssetsTable = createStyledTable(investedAssetsTableModel);
        // Set renderers for percentage and arrow
        investedAssetsTable.getColumnModel().getColumn(3).setCellRenderer(new PercentageChangeRenderer());
        investedAssetsTable.getColumnModel().getColumn(4).setCellRenderer(new TrendArrowRenderer());
        investedAssetsTable.getColumnModel().getColumn(4).setPreferredWidth(30); // Narrow column for arrow
        investedPanel.add(new JScrollPane(investedAssetsTable), BorderLayout.CENTER);
        tablesPanel.add(investedPanel);

        // Add button column for invested assets
        investedAssetsTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        investedAssetsTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox(), investedAssetsTable, true));

        // Interested Assets Table
        JPanel interestedPanel = new JPanel(new BorderLayout());
        interestedPanel.setBackground(PANEL_BG);
        interestedPanel.setBorder(createTitledBorder("Interested Assets Watchlist"));
        String[] interestedCols = {"Asset", "Old Price", "New Price", "%", "Std Dev", " ", "Actions"}; // Added Actions column
        interestedAssetsTableModel = createNonEditableTableModel(interestedCols);
        interestedAssetsTable = createStyledTable(interestedAssetsTableModel);
        // Set renderers for percentage and arrow
        interestedAssetsTable.getColumnModel().getColumn(3).setCellRenderer(new PercentageChangeRenderer());
        interestedAssetsTable.getColumnModel().getColumn(5).setCellRenderer(new TrendArrowRenderer());
        interestedAssetsTable.getColumnModel().getColumn(5).setPreferredWidth(30); // Narrow column for arrow
        interestedPanel.add(new JScrollPane(interestedAssetsTable), BorderLayout.CENTER);
        tablesPanel.add(interestedPanel);

        // Add button column for interested assets
        interestedAssetsTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        interestedAssetsTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(), interestedAssetsTable, false));

        mainContentPanel.add(tablesPanel);
        mainContentPanel.add(Box.createVerticalStrut(15)); // Spacer

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setBackground(PANEL_BG);
        addInvestedAssetButton = new JButton("Add Investment");
        addInterestedAssetButton = new JButton("Add to Watchlist");
        buttonPanel.add(addInvestedAssetButton);
        buttonPanel.add(addInterestedAssetButton);

        mainContentPanel.add(buttonPanel);

        // Add main content panel to the center
        add(mainContentPanel, BorderLayout.CENTER);

        // Add Action Listeners
        categoryDropdown.addActionListener(this);
        assetDropdown.addActionListener(this);
        timePeriodDropdown.addActionListener(this);
        addInvestedAssetButton.addActionListener(this);
        addInterestedAssetButton.addActionListener(this);

        // Initial population of asset dropdown
        updateAssetDropdown();
        // Initial table update
        updateTables();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == categoryDropdown) {
            updateAssetDropdown();
            // No need to update tables here, let asset/period selection trigger it
        } else if (source == assetDropdown || source == timePeriodDropdown) {
            // Update tables based on dropdowns (filter view, not adding data)
            // This part needs refinement - currently shows mock data based on selection
            updateTablesBasedOnDropdowns();
        } else if (source == addInvestedAssetButton) {
            showInvestmentForm();
        } else if (source == addInterestedAssetButton) {
            showInterestForm();
        }
    }

    private void showInvestmentForm() {
        InvestmentForm form = new InvestmentForm((Frame) SwingUtilities.getWindowAncestor(this));
        form.setVisible(true);

        InvestedAsset newAsset = form.getSavedAsset();
        if (newAsset != null) {
            DataManager.addInvestedAsset(newAsset);
            updateInvestedAssetsTable(); // Update the table with new data
            // Notify the main application to update other panels (like Home)
            if (fintrackApp != null) {
                fintrackApp.notifyInvestmentAdded();
            }
        }
    }

    private void showInterestForm() {
        InterestForm form = new InterestForm((Frame) SwingUtilities.getWindowAncestor(this));
        form.setVisible(true);

        String assetName = form.getSavedAssetName();
        if (assetName != null && !assetName.isEmpty()) {
            DataManager.addInterestedAsset(assetName);
            updateInterestedAssetsTable(); // Update the table with new data
            // Optionally, trigger update on Home screen if needed (not implemented for interested assets)
        }
    }

    private void updateAssetDropdown() {
        String selectedCategory = (String) categoryDropdown.getSelectedItem();
        assetDropdown.removeAllItems(); // Clear existing items
        if (selectedCategory != null) {
            String[] assets = ASSETS_BY_CATEGORY.get(selectedCategory);
            if (assets != null) {
                for (String asset : assets) {
                    assetDropdown.addItem(asset);
                }
            }
        }
        // Select first item by default if available
        if (assetDropdown.getItemCount() > 0) {
            assetDropdown.setSelectedIndex(0);
        }
        // Update tables after asset dropdown is populated/changed
        updateTablesBasedOnDropdowns();
    }

    // Renamed updateTables to clarify its purpose (filtering view based on dropdowns)
    private void updateTablesBasedOnDropdowns() {
        String selectedCategory = (String) categoryDropdown.getSelectedItem();
        String selectedAsset = (String) assetDropdown.getSelectedItem();
        String selectedPeriod = (String) timePeriodDropdown.getSelectedItem();

        System.out.println("Updating table view for: " + selectedCategory + " - " + selectedAsset + " - " + selectedPeriod);

        // This method should ideally FILTER the display of existing data
        // based on dropdowns, not add mock data.
        // For now, we will just refresh the tables from DataManager.
        updateInvestedAssetsTable();
        updateInterestedAssetsTable();
    }

    // Helper to determine asset type based on name
    private String getAssetType(String assetName) {
        if (Arrays.asList(DataManager.getAvailableCommodityNames()).contains(assetName.toLowerCase())) {
            return "commodity";
        } else if (Arrays.asList(DataManager.getAvailableCurrencyPairs()).contains(assetName.toLowerCase())) {
            return "currency";
        } else if (Arrays.asList(DataManager.getAvailableIndexNames()).contains(assetName.toLowerCase())) {
            return "index";
        }
        return null; // Unknown type
    }

    // New method to specifically update the Invested Assets table from DataManager
    private void updateInvestedAssetsTable() {
        investedAssetsTableModel.setRowCount(0); // Clear table
        List<InvestedAsset> assets = DataManager.getInvestedAssets();

        for (int i = 0; i < assets.size(); i++) {
            InvestedAsset asset = assets.get(i);
            double currentPrice = 0.0;
            double percentageChange = 0.0;
            String trend = "";

            String assetType = getAssetType(asset.name());
            if (assetType != null) {
                Map<String, Object> analysisResults = null;
                switch (assetType) {
                    case "commodity":
                        analysisResults = DataManager.analyzeCommodity(asset.name(), "1 Day");
                        break;
                    case "currency":
                        analysisResults = DataManager.analyzeCurrency(asset.name(), "1 Day");
                        break;
                    case "index":
                        analysisResults = DataManager.analyzeIndex(asset.name(), "1 Day");
                        break;
                }

                if (analysisResults != null && !analysisResults.containsKey("error")) {
                    @SuppressWarnings("unchecked")
                    List<Double> graphData = (List<Double>) analysisResults.getOrDefault("graphData", new java.util.ArrayList<>());
                    if (!graphData.isEmpty()) {
                        currentPrice = graphData.get(graphData.size() - 1); // Latest price
                        if (asset.buyingPrice() != 0) {
                            percentageChange = ((currentPrice - asset.buyingPrice()) / asset.buyingPrice()) * 100;
                        }
                        trend = (percentageChange >= 0) ? "↑" : "↓";
                    }
                }
            } else {
                // Fallback to mock data or default if asset type is unknown
                currentPrice = MOCK_CURRENT_PRICES.getOrDefault(asset.name(), asset.buyingPrice());
                if (asset.buyingPrice() != 0) {
                    percentageChange = ((currentPrice - asset.buyingPrice()) / asset.buyingPrice()) * 100;
                }
                trend = (percentageChange >= 0) ? "↑" : "↓";
            }

            investedAssetsTableModel.addRow(new Object[]{
                    asset.name(),
                    asset.buyingPrice(),
                    currentPrice,
                    percentageChange,
                    trend,
                    i // Pass index for actions
            });
        }
    }

    // New method to specifically update the Interested Assets table from DataManager
    private void updateInterestedAssetsTable() {
        interestedAssetsTableModel.setRowCount(0); // Clear table
        List<String> assetNames = DataManager.getInterestedAssets();

        for (int i = 0; i < assetNames.size(); i++) {
            String name = assetNames.get(i);
            double oldPrice = 0.0;
            double newPrice = 0.0;
            double percentChange = 0.0;
            double stdDev = 0.0;
            String trend = "";

            String assetType = getAssetType(name);
            if (assetType != null) {
                // Get data for "New Price" (latest price) using "1 Day" timeframe
                Map<String, Object> newPriceAnalysis = null;
                switch (assetType) {
                    case "commodity":
                        newPriceAnalysis = DataManager.analyzeCommodity(name, "1 Day");
                        break;
                    case "currency":
                        newPriceAnalysis = DataManager.analyzeCurrency(name, "1 Day");
                        break;
                    case "index":
                        newPriceAnalysis = DataManager.analyzeIndex(name, "1 Day");
                        break;
                }

                if (newPriceAnalysis != null && !newPriceAnalysis.containsKey("error")) {
                    @SuppressWarnings("unchecked")
                    List<Double> newPriceGraphData = (List<Double>) newPriceAnalysis.getOrDefault("graphData", new java.util.ArrayList<>());
                    if (!newPriceGraphData.isEmpty()) {
                        newPrice = newPriceGraphData.get(newPriceGraphData.size() - 1);
                    }
                }

                // Get data for "Old Price", "% Change", "Std Dev", "Trend" using a longer timeframe (e.g., "1 Month")
                Map<String, Object> historicalAnalysis = null;
                String timeframeForWatchlist = "1 Month"; // Or "1 Week", depending on desired granularity
                switch (assetType) {
                    case "commodity":
                        historicalAnalysis = DataManager.analyzeCommodity(name, timeframeForWatchlist);
                        break;
                    case "currency":
                        historicalAnalysis = DataManager.analyzeCurrency(name, timeframeForWatchlist);
                        break;
                    case "index":
                        historicalAnalysis = DataManager.analyzeIndex(name, timeframeForWatchlist);
                        break;
                }

                if (historicalAnalysis != null && !historicalAnalysis.containsKey("error")) {
                    @SuppressWarnings("unchecked")
                    List<Double> historicalGraphData = (List<Double>) historicalAnalysis.getOrDefault("graphData", new java.util.ArrayList<>());
                    if (!historicalGraphData.isEmpty()) {
                        oldPrice = historicalGraphData.get(0); // First price in the historical range
                    }
                    percentChange = (double) historicalAnalysis.getOrDefault("percentChange", 0.0);
                    stdDev = (double) historicalAnalysis.getOrDefault("standardDeviation", 0.0);
                    trend = (String) historicalAnalysis.getOrDefault("trend", "");
                }
            }

            interestedAssetsTableModel.addRow(new Object[]{
                    name,
                    oldPrice == 0.0 ? "-" : String.format("%.2f", oldPrice),
                    newPrice == 0.0 ? "-" : String.format("%.2f", newPrice),
                    percentChange == 0.0 ? "-" : String.format("%.2f%%", percentChange),
                    stdDev == 0.0 ? "-" : String.format("%.2f", stdDev),
                    trend,
                    i // Pass index for actions
            });
        }
    }

    // Initial table population call in constructor
    private void updateTables() {
        updateInvestedAssetsTable();
        updateInterestedAssetsTable();
    }

    // --- Helper Methods --- 
    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECTION_BORDER_COLOR), title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        return border;
    }

    private DefaultTableModel createNonEditableTableModel(String[] columnNames) {
        return new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Only the last column (Actions) should be editable
                return column == getColumnCount() - 1;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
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

        // Center align most columns, right align numbers
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);

        for (int i = 0; i < table.getColumnCount(); i++) {
            String headerText = table.getColumnName(i).toLowerCase();
            if (headerText.contains("price") || headerText.contains("dev")) {
                table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
            } else if (!headerText.contains("asset") && !headerText.contains(" ") && !headerText.contains("actions")) { // Exclude "Asset", empty column, and "Actions"
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        return table;
    }

    // Custom cell renderer for Percentage Change column
    private static class PercentageChangeRenderer extends DefaultTableCellRenderer {
        public PercentageChangeRenderer() {
            setHorizontalAlignment(JLabel.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value instanceof Double) {
                double change = (Double) value;
                setText(String.format("%.2f%%", change));
                if (change >= 0) {
                    c.setForeground(GREEN_COLOR);
                } else {
                    c.setForeground(RED_COLOR);
                }
            } else {
                setText(value != null ? value.toString() : "");
                c.setForeground(table.getForeground());
            }
            return c;
        }
    }

    // Custom cell renderer for Trend Arrow column
    private static class TrendArrowRenderer extends DefaultTableCellRenderer {

        public TrendArrowRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
            setFont(new Font("Arial", Font.BOLD, 16));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value != null) {
                String text = value.toString();
                setText(text);
                if ("↑".equals(text)) {
                    c.setForeground(GREEN_COLOR);
                } else if ("↓".equals(text)) {
                    c.setForeground(RED_COLOR);
                } else {
                    c.setForeground(table.getForeground());
                }
            } else {
                setText("");
            }
            return c;
        }
    }

    // Custom Button Renderer
    class ButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton deleteButton;
        private JButton updateButton;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            deleteButton = new JButton("Delete");
            updateButton = new JButton("Update");
            add(deleteButton);
            add(updateButton);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    // Custom Button Editor
    class ButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private JPanel panel;
        private JButton deleteButton;
        private JButton updateButton;
        private int currentRow;
        private boolean isInvestedAssetTable;

        public ButtonEditor(JCheckBox checkBox, JTable table, boolean isInvestedAssetTable) {
            this.isInvestedAssetTable = isInvestedAssetTable;

            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            deleteButton = new JButton("Delete");
            updateButton = new JButton("Update");

            deleteButton.addActionListener(e -> {
                fireEditingStopped();
                int modelRow = table.convertRowIndexToModel(currentRow);
                if (isInvestedAssetTable) {
                    DataManager.deleteInvestedAsset(modelRow);
                    updateInvestedAssetsTable();
                } else {
                    DataManager.deleteInterestedAsset(modelRow);
                    updateInterestedAssetsTable();
                }
            });

            updateButton.addActionListener(e -> {
                fireEditingStopped();
                int modelRow = table.convertRowIndexToModel(currentRow);
                if (isInvestedAssetTable) {
                    InvestedAsset assetToUpdate = DataManager.getInvestedAssets().get(modelRow);
                    InvestmentForm form = new InvestmentForm((Frame) SwingUtilities.getWindowAncestor(PortfolioScreenPanel.this), assetToUpdate);
                    form.setVisible(true);
                    InvestedAsset updatedAsset = form.getSavedAsset();
                    if (updatedAsset != null) {
                        DataManager.updateInvestedAsset(modelRow, updatedAsset);
                        updateInvestedAssetsTable();
                        if (fintrackApp != null) {
                            fintrackApp.notifyInvestmentAdded(); // Notify home screen of potential change
                        }
                    }
                } else {
                    String assetNameToUpdate = DataManager.getInterestedAssets().get(modelRow);
                    InterestForm form = new InterestForm((Frame) SwingUtilities.getWindowAncestor(PortfolioScreenPanel.this), assetNameToUpdate);
                    form.setVisible(true);
                    String updatedAssetName = form.getSavedAssetName();
                    if (updatedAssetName != null && !updatedAssetName.isEmpty()) {
                        DataManager.updateInterestedAsset(modelRow, updatedAssetName);
                        updateInterestedAssetsTable();
                    }
                }
            });

            panel.add(deleteButton);
            panel.add(updateButton);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            currentRow = row;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return new String(""); // Return dummy value
        }

        @Override
        public boolean isCellEditable(EventObject anEvent) {
            return true;
        }

        @Override
        public boolean shouldSelectCell(EventObject anEvent) {
            return true;
        }

        @Override
        public boolean stopCellEditing() {
            return super.stopCellEditing();
        }

        @Override
        public void cancelCellEditing() {
            super.cancelCellEditing();
        }
    }
}


