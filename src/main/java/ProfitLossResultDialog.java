
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfitLossResultDialog extends JDialog implements ActionListener {

    private static final Color PANEL_BG = Color.WHITE;
    private static final Color GREEN_COLOR = new Color(0x2E, 0xCC, 0x71);
    private static final Color RED_COLOR = new Color(0xE7, 0x4C, 0x3C);

    private JLabel assetNameLabel;
    private JLabel investedAmountLabel;
    private JLabel expensesLabel1, expensesLabel2, expensesLabel3, expensesLabel4;
    private JComboBox<String> currencyDropdown;
    private JTextField profitField;
    private JTextField lossField;
    private JButton closeButton;

    private double profitLossUSD; // Store the calculated P/L in USD
    private String assetName;
    private double investedAmount;
    private List<Double> expenses;

    // Mock exchange rates relative to USD
    private static final Map<String, Double> EXCHANGE_RATES = new HashMap<>();

    static {
        EXCHANGE_RATES.put("USD", 1.0);
        EXCHANGE_RATES.put("EUR", 0.92); // 1 USD = 0.92 EUR
        EXCHANGE_RATES.put("GBP", 0.79); // 1 USD = 0.79 GBP
        EXCHANGE_RATES.put("JPY", 157.0); // 1 USD = 157 JPY
        EXCHANGE_RATES.put("PKR", 278.0); // 1 USD = 278 PKR
    }

    public ProfitLossResultDialog(Frame owner, String assetName, double investedAmount, List<Double> expenses, double profitLossUSD) {
        super(owner, "Result of Profit/Loss Statement", true); // Modal dialog
        this.assetName = assetName;
        this.investedAmount = investedAmount;
        this.expenses = expenses;
        this.profitLossUSD = profitLossUSD;

        setSize(450, 400);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(PANEL_BG);

        // --- Title Panel ---
        JLabel titleLabel = new JLabel("Result of Profit/Loss Statement", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // --- Details Panel ---
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(PANEL_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 4, 4, 4);

        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");

        // Asset Details
        detailsPanel.add(new JLabel("Invested Asset:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        assetNameLabel = new JLabel(assetName);
        detailsPanel.add(assetNameLabel, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        detailsPanel.add(new JLabel("Invested Amount (USD):"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        investedAmountLabel = new JLabel(currencyFormat.format(investedAmount));
        detailsPanel.add(investedAmountLabel, gbc);

        // Expenses
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        detailsPanel.add(new JLabel("Expense 1 (USD):"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        expensesLabel1 = new JLabel(currencyFormat.format(expenses.get(0)));
        detailsPanel.add(expensesLabel1, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        detailsPanel.add(new JLabel("Expense 2 (USD):"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        expensesLabel2 = new JLabel(currencyFormat.format(expenses.get(1)));
        detailsPanel.add(expensesLabel2, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        detailsPanel.add(new JLabel("Expense 3 (USD):"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        expensesLabel3 = new JLabel(currencyFormat.format(expenses.get(2)));
        detailsPanel.add(expensesLabel3, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        detailsPanel.add(new JLabel("Expense 4 (USD):"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        expensesLabel4 = new JLabel(currencyFormat.format(expenses.get(3)));
        detailsPanel.add(expensesLabel4, gbc);

        // Currency Dropdown
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        detailsPanel.add(new JLabel("Display Currency:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        currencyDropdown = new JComboBox<>(EXCHANGE_RATES.keySet().toArray(new String[0]));
        currencyDropdown.setSelectedItem("USD");
        currencyDropdown.addActionListener(this);
        detailsPanel.add(currencyDropdown, gbc);

        // Profit/Loss Fields
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        detailsPanel.add(new JLabel("Profit:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        profitField = new JTextField(15);
        profitField.setEditable(false);
        profitField.setFont(profitField.getFont().deriveFont(Font.BOLD));
        profitField.setForeground(GREEN_COLOR);
        profitField.setBackground(PANEL_BG);
        profitField.setBorder(BorderFactory.createEmptyBorder());
        detailsPanel.add(profitField, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        detailsPanel.add(new JLabel("Loss:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        lossField = new JTextField(15);
        lossField.setEditable(false);
        lossField.setFont(lossField.getFont().deriveFont(Font.BOLD));
        lossField.setForeground(RED_COLOR);
        lossField.setBackground(PANEL_BG);
        lossField.setBorder(BorderFactory.createEmptyBorder());
        detailsPanel.add(lossField, gbc);

        add(detailsPanel, BorderLayout.CENTER);

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(PANEL_BG);
        closeButton = new JButton("Close");
        closeButton.addActionListener(this);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Initial calculation display
        updateResultDisplay();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == currencyDropdown) {
            updateResultDisplay();
        } else if (e.getSource() == closeButton) {
            setVisible(false);
            dispose();
        }
    }

    private void updateResultDisplay() {
        String selectedCurrency = (String) currencyDropdown.getSelectedItem();
        double rate = EXCHANGE_RATES.getOrDefault(selectedCurrency, 1.0);
        double resultInSelectedCurrency = profitLossUSD * rate;

        DecimalFormat resultFormat = new DecimalFormat("#,##0.00");
        resultFormat.setPositivePrefix("+");
        resultFormat.setNegativePrefix("-");

        if (resultInSelectedCurrency >= 0) {
            profitField.setText(selectedCurrency + " " + resultFormat.format(resultInSelectedCurrency));
            lossField.setText("");
        } else {
            profitField.setText("");
            // Display loss as a positive number with the currency symbol
            lossField.setText(selectedCurrency + " " + resultFormat.format(Math.abs(resultInSelectedCurrency)));
        }
    }
}
