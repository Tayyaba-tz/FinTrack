
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class InvestmentForm extends JDialog implements ActionListener {

    private JTextField nameField;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField dateField; // Simple text field for date YYYY-MM-DD
    private JComboBox<String> categoryDropdown;
    private JButton saveButton;
    private JButton cancelButton;
    private InvestedAsset savedAsset = null;
    private InvestedAsset originalAsset; // To store the asset being edited

    // Categories passed from PortfolioScreenPanel
    private static final String[] CATEGORIES = {"Commodities", "Foreign Exchange", "Stock Indices"};

    public InvestmentForm(Frame owner) {
        this(owner, null); // Call the overloaded constructor for adding new assets
    }

    public InvestmentForm(Frame owner, InvestedAsset assetToEdit) {
        super(owner, assetToEdit == null ? "Add New Investment" : "Edit Investment", true); // Modal dialog
        this.originalAsset = assetToEdit;

        setSize(350, 250);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = GridBagConstraints.RELATIVE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 4, 4, 4);

        inputPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        categoryDropdown = new JComboBox<>(CATEGORIES);
        inputPanel.add(categoryDropdown, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Asset Name:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        nameField = new JTextField(15);
        inputPanel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Buying Price:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        priceField = new JTextField(10);
        inputPanel.add(priceField, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        quantityField = new JTextField(10);
        inputPanel.add(quantityField, gbc);

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        inputPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        dateField = new JTextField(10);
        dateField.setText(LocalDate.now().toString()); // Default to today
        inputPanel.add(dateField, gbc);

        // If editing an existing asset, populate the fields
        if (originalAsset != null) {
            categoryDropdown.setSelectedItem(originalAsset.category());
            nameField.setText(originalAsset.name());
            priceField.setText(String.valueOf(originalAsset.buyingPrice()));
            quantityField.setText(String.valueOf(originalAsset.quantity()));
            dateField.setText(originalAsset.date().toString());
        }

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        saveButton.addActionListener(this);
        cancelButton.addActionListener(this);
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(inputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveButton) {
            saveInvestment();
        } else if (e.getSource() == cancelButton) {
            savedAsset = null;
            setVisible(false);
            dispose();
        }
    }

    private void saveInvestment() {
        String category = (String) categoryDropdown.getSelectedItem();
        String name = nameField.getText().trim();
        String priceStr = priceField.getText().trim();
        String quantityStr = quantityField.getText().trim();
        String dateStr = dateField.getText().trim();

        // Basic Validation
        if (name.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty() || dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            double quantity = Double.parseDouble(quantityStr);
            LocalDate date = LocalDate.parse(dateStr); // Expects YYYY-MM-DD

            if (price <= 0 || quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Price and Quantity must be positive numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            savedAsset = new InvestedAsset(category, name, price, quantity, date);
            setVisible(false);
            dispose(); // Close the dialog

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number format for Price or Quantity.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Please use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method to get the saved asset after the dialog is closed
    public InvestedAsset getSavedAsset() {
        return savedAsset;
    }
}


