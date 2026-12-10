package com.himagar.ui;

import com.himagar.model.PotatoLot;
import com.himagar.model.StoredCrop;
import com.himagar.model.VegetableLot;
import com.himagar.service.StorageFacility;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Main window of the Himagar Cold Storage Manager.
 * Left side: check-in form. Right side: searchable inventory table + check-out.
 */
public class HimagarApp extends JFrame {

    private static final String POTATO = "Potato (Alu) - 6.00 BDT/kg";
    private static final String OTHER = "Other crop - 7.50 BDT/kg";

    private final StorageFacility facility;
    private boolean darkMode = false;

    // header
    private final JProgressBar capacityBar = new JProgressBar(0, 1000);
    private final JLabel capacityText = new JLabel();
    private final JButton themeButton = new JButton("Dark Mode");

    // form
    private final JLabel nextIdLabel = new JLabel();
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{POTATO, OTHER});
    private final JTextField cropNameField = new JTextField(16);
    private final JTextField farmerField = new JTextField(16);
    private final JTextField phoneField = new JTextField(16);
    private final JTextField weightField = new JTextField(16);

    // inventory
    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Lot ID", "Crop", "Farmer", "Phone", "Weight (kg)", "Sacks (~50kg)", "Rent (BDT)", "Stored On"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel summaryLabel = new JLabel();

    public HimagarApp(StorageFacility facility) {
        this.facility = facility;
        setTitle("Himagar - Cold Storage Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 640));

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.WEST);
        root.add(buildInventory(), BorderLayout.CENTER);
        setContentPane(root);

        refresh();
        pack();
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ layout

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Himagar Cold Storage Manager");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitle = new JLabel("Farmer crop inventory & rent system (BDT)");
        subtitle.putClientProperty("FlatLaf.styleClass", "small");
        titles.add(title);
        titles.add(subtitle);

        JPanel capacity = new JPanel();
        capacity.setLayout(new BoxLayout(capacity, BoxLayout.Y_AXIS));
        capacity.add(new JLabel("Storage used"));
        capacityBar.setPreferredSize(new Dimension(260, 16));
        capacityBar.setStringPainted(true);
        capacity.add(capacityBar);
        capacity.add(capacityText);

        themeButton.addActionListener(e -> toggleTheme());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.add(capacity);
        right.add(themeButton);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Farmer Check-In"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        nextIdLabel.setFont(nextIdLabel.getFont().deriveFont(Font.BOLD));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        form.add(nextIdLabel, g);
        g.gridwidth = 1;

        addRow(form, g, 1, "Crop type:", typeBox);
        addRow(form, g, 2, "Crop name:", cropNameField);
        addRow(form, g, 3, "Farmer name:", farmerField);
        addRow(form, g, 4, "Phone:", phoneField);
        addRow(form, g, 5, "Weight (kg):", weightField);

        cropNameField.putClientProperty("JTextField.placeholderText", "Onion, Carrot, Tomato...");
        phoneField.putClientProperty("JTextField.placeholderText", "01XXXXXXXXX");
        weightField.putClientProperty("JTextField.placeholderText", "e.g. 500");
        typeBox.addActionListener(e -> updateCropNameField());
        updateCropNameField();

        JButton storeButton = new JButton("Store Crop Lot");
        storeButton.addActionListener(e -> handleCheckIn());
        getRootPane().setDefaultButton(storeButton); // Enter key stores
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        g.insets = new Insets(14, 4, 6, 4);
        form.add(storeButton, g);

        // push everything to the top
        g.gridy = 7; g.weighty = 1;
        form.add(Box.createVerticalGlue(), g);
        return form;
    }

    private static void addRow(JPanel panel, GridBagConstraints g, int row, String label, java.awt.Component field) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0;
        panel.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        panel.add(field, g);
    }

    private JPanel buildInventory() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Stored Inventory"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.add(new JLabel("Search:"));
        searchField.putClientProperty("JTextField.placeholderText", "Farmer name, Lot ID, phone or crop");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { refreshTable(); }
            public void removeUpdate(DocumentEvent e)  { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        searchRow.add(searchField);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(DefaultTableCellRenderer.RIGHT);
        for (int col = 4; col <= 6; col++) {
            table.getColumnModel().getColumn(col).setCellRenderer(right);
        }

        JButton checkOutButton = new JButton("Check-Out Selected Lot");
        checkOutButton.addActionListener(e -> handleCheckOut());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(summaryLabel, BorderLayout.WEST);
        bottom.add(checkOutButton, BorderLayout.EAST);

        panel.add(searchRow, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // ------------------------------------------------------------------ actions

    private void updateCropNameField() {
        boolean other = OTHER.equals(typeBox.getSelectedItem());
        cropNameField.setEnabled(other);
        if (!other) {
            cropNameField.setText("");
        }
    }

    private void handleCheckIn() {
        double weight;
        try {
            weight = Double.parseDouble(weightField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Please enter the weight as a number, for example 500 or 250.5");
            weightField.requestFocus();
            return;
        }

        try {
            String id = facility.nextLotId();
            StoredCrop lot = POTATO.equals(typeBox.getSelectedItem())
                    ? new PotatoLot(id, farmerField.getText(), phoneField.getText(), weight, LocalDate.now())
                    : new VegetableLot(id, farmerField.getText(), phoneField.getText(), weight,
                                       LocalDate.now(), cropNameField.getText());
            facility.checkIn(lot);

            JOptionPane.showMessageDialog(this,
                    String.format(Locale.US, "Stored %s for %s.%nLot ID: %s%nWeight: %,.2f kg (%d sacks)%nRent: %,.2f BDT",
                            lot.cropLabel(), lot.getFarmerName(), lot.getLotId(),
                            lot.getWeightKg(), lot.getSackCount(), lot.getTotalRent()),
                    "Check-In Successful", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refresh();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (RuntimeException ex) {
            showError("Could not save: " + ex.getMessage());
        }
    }

    private void handleCheckOut() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "First click a row in the table to select a lot.",
                    "No Lot Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String lotId = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        int answer = JOptionPane.showConfirmDialog(this,
                "Check out lot " + lotId + " and give it back to the farmer?",
                "Confirm Check-Out", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            StoredCrop lot = facility.checkOut(lotId);
            if (lot == null) {
                showError("Lot " + lotId + " was not found.");
            } else {
                showReceipt(lot);
            }
            refresh();
        } catch (RuntimeException ex) {
            showError("Could not save: " + ex.getMessage());
        }
    }

    private void showReceipt(StoredCrop lot) {
        String line = "----------------------------------------";
        String receipt = String.join("\n",
                "      HIMAGAR COLD STORAGE",
                "        Check-Out Receipt",
                line,
                String.format("Lot ID       : %s", lot.getLotId()),
                String.format("Farmer       : %s", lot.getFarmerName()),
                String.format("Phone        : %s", lot.getPhone()),
                String.format("Crop         : %s", lot.cropLabel()),
                String.format("Stored on    : %s", lot.getStoredOn()),
                String.format("Checked out  : %s", LocalDate.now()),
                line,
                String.format(Locale.US, "Weight       : %,.2f kg", lot.getWeightKg()),
                String.format("Sacks (bosta): %d", lot.getSackCount()),
                String.format(Locale.US, "Rate         : %.2f BDT/kg", lot.rentPerKg()),
                line,
                String.format(Locale.US, "TOTAL RENT   : %,.2f BDT", lot.getTotalRent()),
                line,
                "   Thank you! Dhonnobad!");
        JTextArea area = new JTextArea(receipt);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Check-Out Receipt", JOptionPane.PLAIN_MESSAGE);
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        ThemeManager.apply(darkMode);
        themeButton.setText(darkMode ? "Light Mode" : "Dark Mode");
    }

    // ------------------------------------------------------------------ refresh helpers

    private void refresh() {
        refreshTable();
        nextIdLabel.setText("Next Lot ID: " + facility.nextLotId());

        double used = facility.getUsedKg();
        double cap = facility.getCapacityKg();
        capacityBar.setValue((int) Math.round(used / cap * 1000));
        capacityBar.setString(String.format(Locale.US, "%.1f%%", used / cap * 100));
        capacityText.setText(String.format(Locale.US, "%,.1f / %,.0f kg  (free %,.1f kg)",
                used, cap, facility.getFreeSpaceKg()));
        summaryLabel.setText(String.format(Locale.US, "Lots: %d   |   Total rent due: %,.2f BDT",
                facility.getAllLots().size(), facility.getTotalRentDue()));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<StoredCrop> lots = facility.search(searchField.getText());
        for (StoredCrop lot : lots) {
            tableModel.addRow(new Object[]{
                    lot.getLotId(),
                    lot.cropLabel(),
                    lot.getFarmerName(),
                    lot.getPhone(),
                    String.format(Locale.US, "%,.2f", lot.getWeightKg()),
                    lot.getSackCount(),
                    String.format(Locale.US, "%,.2f", lot.getTotalRent()),
                    lot.getStoredOn().toString()
            });
        }
    }

    private void clearForm() {
        farmerField.setText("");
        phoneField.setText("");
        weightField.setText("");
        cropNameField.setText("");
        farmerField.requestFocus();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------ main

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Himagar");
        ThemeManager.apply(false);

        SwingUtilities.invokeLater(() -> {
            StorageFacility facility;
            try {
                facility = new StorageFacility();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null, "Could not start: " + ex.getMessage(),
                        "Startup Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            HimagarApp app = new HimagarApp(facility);
            app.setVisible(true);
            if (facility.getSkippedOnLoad() > 0) {
                JOptionPane.showMessageDialog(app,
                        facility.getSkippedOnLoad() + " broken line(s) in the data file were skipped.",
                        "Data Warning", JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}
