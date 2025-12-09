
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class HelpScreenPanel extends JPanel {

    // Define colors (consistent with other panels)
    private static final Color PANEL_BG = Color.WHITE;
    private static final Color SECTION_BORDER_COLOR = Color.LIGHT_GRAY;
    private static final Color FAQ_QUESTION_COLOR = new Color(0x34, 0x98, 0xDB); // Blue for questions
    private static final Color FAQ_ANSWER_COLOR = Color.DARK_GRAY;
    private static final Color LINK_COLOR = Color.BLUE.darker();

    public HelpScreenPanel() {
        super(new BorderLayout(10, 20)); // Add vertical gap
        setBackground(PANEL_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- Main Content Area (Scrollable) ---
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(PANEL_BG);

        // --- FAQs Section ---
        JPanel faqPanel = new JPanel();
        faqPanel.setLayout(new BoxLayout(faqPanel, BoxLayout.Y_AXIS));
        faqPanel.setBackground(PANEL_BG);
        faqPanel.setBorder(createTitledBorder("Frequently Asked Questions (FAQs)"));
        faqPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Sample Q&A
        addFAQ(faqPanel, "Q: How do I view commodity prices?",
                "A: Navigate to the \"Commodities\" screen using the navigation bar. Select the desired commodity and currency from the dropdowns to see the current price and historical data.");
        addFAQ(faqPanel, "Q: Can I search for a specific stock index?",
                "A: Yes, use the search bar at the top. Enter the name or symbol of the index (e.g., \"S&P 500\") and press Enter or click the search button. The results will be displayed on the Search screen.");
        addFAQ(faqPanel, "Q: How do I add an investment to my portfolio?",
                "A: Go to the \"Portfolio\" screen and click the \"Add Investment\" button. Fill in the details in the form that appears and click \"Save\". The new investment will appear in the \"Invested Assets\" table on both the Portfolio and Home screens.");
        addFAQ(faqPanel, "Q: How does the graph on the Home screen work?",
                "A: Click on any row in the tables (Market Changes, Invested Assets, Best/Worst Performance) to see a historical trend graph for that specific asset displayed at the bottom of the screen.");
        addFAQ(faqPanel, "Q: How is Profit/Loss calculated?",
                "A: Go to the \"Profit/Loss\" screen. Enter the name of an asset you have invested in (from your Portfolio), the original invested amount (cost basis), and any associated expenses in USD. The calculation uses the formula: (Current Market Value of Asset) - (Total Expenses) - (Original Invested Amount/Cost Basis). The current market value is based on mock data.");
        addFAQ(faqPanel, "Q: How is the % Change calculated?",
                "A: The % Change displayed in the tables represents the percentage increase or decrease between the buying price (for invested assets) or an old price (for market changes) and the current mock price.");
        addFAQ(faqPanel, "Q: Why are some numbers green or red?",
                "A: Green numbers and upwards arrows (↑) indicate a positive value or percentage change (profit, increase), while red numbers and downwards arrows (↓) indicate a negative value or percentage change (loss, decrease).");
        contentPanel.add(faqPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacer

        // --- Contact Us Section (Updated) ---
        JPanel contactPanel = new JPanel(new GridBagLayout());
        contactPanel.setBackground(PANEL_BG);
        contactPanel.setBorder(createTitledBorder("Contact Us"));
        contactPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Add Member Email Links
        addContactMember(contactPanel, gbc, 0, 0, "Member 1:", "24l-0002@qu.edu.pk");
        addContactMember(contactPanel, gbc, 2, 0, "Member 2:", "24l-0027@qu.edu.pk");
        addContactMember(contactPanel, gbc, 0, 1, "Member 3:", "24l-0035@qu.edu.pk");
        addContactMember(contactPanel, gbc, 2, 1, "Member 4:", "24l-0037@qu.edu.pk");

        contentPanel.add(contactPanel);

        // Add content panel to a scroll pane
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null); // Remove scroll pane border
        scrollPane.setBackground(PANEL_BG);
        scrollPane.getViewport().setBackground(PANEL_BG);

        add(scrollPane, BorderLayout.CENTER);
    }

    // Helper to add a contact member with a clickable email link
    private void addContactMember(JPanel panel, GridBagConstraints gbc, int gridx, int gridy, String labelText, String emailAddress) {
        gbc.gridx = gridx;
        gbc.gridy = gridy;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = gridx + 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        JLabel emailLabel = createEmailLink(emailAddress);
        panel.add(emailLabel, gbc);
    }

    // Helper to create a clickable email link label
    private JLabel createEmailLink(String emailAddress) {
        JLabel emailLabel = new JLabel(String.format("<html><a href=\"mailto:%s\">%s</a></html>", emailAddress, emailAddress));
        emailLabel.setForeground(LINK_COLOR);
        emailLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        emailLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.MAIL)) {
                    try {
                        Desktop.getDesktop().mail(new URI("mailto:" + emailAddress));
                    } catch (IOException | URISyntaxException ex) {
                        System.err.println("Could not open mail client for: " + emailAddress);
                        JOptionPane.showMessageDialog(HelpScreenPanel.this,
                                "Could not open your default email client.",
                                "Mail Error", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    System.err.println("Desktop mail action not supported.");
                    JOptionPane.showMessageDialog(HelpScreenPanel.this,
                            "Cannot open email client automatically on this system.",
                            "Mail Error", JOptionPane.WARNING_MESSAGE);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                emailLabel.setText(String.format("<html><a href=\"mailto:%s\"><u>%s</u></a></html>", emailAddress, emailAddress));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                emailLabel.setText(String.format("<html><a href=\"mailto:%s\">%s</a></html>", emailAddress, emailAddress));
            }
        });
        return emailLabel;
    }

    private void addFAQ(JPanel panel, String question, String answer) {
        JLabel qLabel = new JLabel(String.format("<html><body><b>%s</b></body></html>", question));
        qLabel.setForeground(FAQ_QUESTION_COLOR);
        qLabel.setFont(new Font("Arial", Font.BOLD, 13));
        qLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel aLabel = new JLabel(String.format("<html><body>%s</body></html>", answer));
        aLabel.setForeground(FAQ_ANSWER_COLOR);
        aLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        aLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(qLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 3))); // Small space between Q and A
        panel.add(aLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15))); // Space between FAQs
    }

    private TitledBorder createTitledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SECTION_BORDER_COLOR), title);
        border.setTitleFont(new Font("Arial", Font.BOLD, 14));
        return border;
    }
}


