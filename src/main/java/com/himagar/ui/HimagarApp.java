package com.himagar.ui;

import com.himagar.exception.StorageException;
import com.himagar.model.PotatoLot;
import com.himagar.model.StoredCrop;
import com.himagar.model.VegetableLot;
import com.himagar.service.StorageFacility;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Main window of the Himagar Cold Storage Manager.
 *
 * GUI + EVENT HANDLING: buttons use lambdas, the search box uses an
 * ANONYMOUS CLASS, and the table uses a NESTED CLASS (LotTableModel).
 */
public class HimagarApp extends JFrame {

    private static final String POTATO = "Potato (Alu) - 6.00 BDT/kg";
    private static final String OTHER = "Other crop - 7.50 BDT/kg";
    private static final String[] SORT_OPTIONS = {"Lot ID", "Highest rent", "Farmer name"};

    private final StorageFacility facility;
    private boolean darkMode = false;

    // summary cards
    private final JLabel lotsValue = new JLabel();
    private final JLabel usedValue = new JLabel();
    private final JLabel freeValue = new JLabel();
    private final JLabel rentValue = new JLabel();
    private final JProgressBar capacityBar = new JProgressBar(0, 1000);

    // form
    private final JLabel nextIdLabel = new JLabel();
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{POTATO, OTHER});
    private final JTextField cropNameField = new JTextField(16);
    private final JTextField farmerField = new JTextField(16);
    private final JTextField phoneField = new JTextField(16);
    private final JTextField weightField = new JTextField(16);
    private final JLabel previewLabel = new JLabel(" ");

    // inventory
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> sortBox = new JComboBox<>(SORT_OPTIONS);
    private final LotTableModel tableModel = new LotTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel();
    private final JButton themeButton = new JButton("Dark Mode");

    public HimagarApp(StorageFacility facility) {
        this.facility = facility;
        setTitle("Himagar - Cold Storage Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1150, 700));

        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.add(buildHeader(), BorderLayout.NORTH);
        top.add(buildSummaryCards(), BorderLayout.CENTER);

        root.add(top, BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.WEST);
        root.add(buildInventory(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        refresh();
        pack();
        setLocationRelativeTo(null);
    }

    // =================================================================== layout

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Himagar Cold Storage Manager");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel subtitle = new JLabel("Farmer crop inventory, rent and check-out system (BDT)");
        subtitle.setForeground(mutedColor());
        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(subtitle);

        themeButton.addActionListener(e -> toggleTheme());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.add(themeButton);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSummaryCards() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.add(card("Lots in storage", lotsValue, null));
        cards.add(card("Space used", usedValue, capacityBar));
        cards.add(card("Free space", freeValue, null));
        cards.add(card("Total rent due", rentValue, null));
        capacityBar.setPreferredSize(new Dimension(100, 8));
        return cards;
    }

    private static JPanel card(String caption, JLabel value, JComponent extra) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Separator.foreground") != null
                        ? UIManager.getColor("Separator.foreground") : Color.LIGHT_GRAY, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel cap = new JLabel(caption);
        cap.setForeground(mutedColor());
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        cap.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(cap);
        card.add(Box.createVerticalStrut(4));
        card.add(value);
        if (extra != null) {
            extra.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(Box.createVerticalStrut(6));
            card.add(extra);
        }
        return card;
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Farmer Check-In"),
                BorderFactory.createEmptyBorder(8, 10, 10, 10)));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        nextIdLabel.setFont(nextIdLabel.getFont().deriveFont(Font.BOLD, 14f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        form.add(nextIdLabel, g);
        g.gridwidth = 1;

        addRow(form, g, 1, "Crop type", typeBox);
        addRow(form, g, 2, "Crop name", cropNameField);
        addRow(form, g, 3, "Farmer name", farmerField);
        addRow(form, g, 4, "Phone", phoneField);
        addRow(form, g, 5, "Weight (kg)", weightField);

        cropNameField.putClientProperty("JTextField.placeholderText", "Onion, Carrot, Tomato...");
        phoneField.putClientProperty("JTextField.placeholderText", "01XXXXXXXXX");
        weightField.putClientProperty("JTextField.placeholderText", "e.g. 500");
        typeBox.addActionListener(e -> {
            updateCropNameField();
            updatePreview();
        });
        weightField.getDocument().addDocumentListener(onChange(this::updatePreview));
        updateCropNameField();

        previewLabel.setForeground(mutedColor());
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        form.add(previewLabel, g);

        JButton storeButton = new JButton("Store Crop Lot");
        storeButton.setFont(storeButton.getFont().deriveFont(Font.BOLD));
        storeButton.addActionListener(e -> handleCheckIn());
        getRootPane().setDefaultButton(storeButton); // Enter key stores
        g.gridy = 7;
        g.insets = new Insets(12, 4, 4, 4);
        form.add(storeButton, g);

        JButton clearButton = new JButton("Clear Form");
        clearButton.addActionListener(e -> clearForm());
        g.gridy = 8;
        g.insets = new Insets(2, 4, 4, 4);
        form.add(clearButton, g);

        g.gridy = 9; g.weighty = 1;
        form.add(Box.createVerticalGlue(), g);
        form.setPreferredSize(new Dimension(330, 10));
        return form;
    }

    private static void addRow(JPanel panel, GridBagConstraints g, int row, String label, Component field) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0; g.gridwidth = 1;
        panel.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        panel.add(field, g);
    }

    private JPanel buildInventory() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Stored Inventory"),
                BorderFactory.createEmptyBorder(6, 8, 8, 8)));

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tools.add(new JLabel("Search:"));
        searchField.putClientProperty("JTextField.placeholderText", "Farmer, lot ID, phone or crop");
        searchField.putClientProperty("JTextField.showClearButton", true);
        // ANONYMOUS INNER CLASS implementing the DocumentListener interface
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { refreshTable(); }
            @Override public void removeUpdate(DocumentEvent e)  { refreshTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        tools.add(searchField);
        tools.add(Box.createHorizontalStrut(10));
        tools.add(new JLabel("Sort by:"));
        sortBox.addActionListener(e -> refreshTable());
        tools.add(sortBox);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowSorter(new TableRowSorter<>(tableModel)); // click a header to sort too
        // set on the columns (not as a default) so it survives a theme change
        table.getColumnModel().getColumn(4).setCellRenderer(new NumberRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new NumberRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);

        JButton reportButton = new JButton("Crop Report");
        reportButton.addActionListener(e -> showReport());
        JButton checkOutButton = new JButton("Check-Out Selected Lot");
        checkOutButton.setFont(checkOutButton.getFont().deriveFont(Font.BOLD));
        checkOutButton.addActionListener(e -> handleCheckOut());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.add(reportButton);
        actions.add(checkOutButton);

        panel.add(tools, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        statusLabel.setForeground(mutedColor());
        bar.add(statusLabel, BorderLayout.WEST);
        JLabel data = new JLabel("Data file: " + StorageFacility.defaultDataFile());
        data.setForeground(mutedColor());
        bar.add(data, BorderLayout.EAST);
        return bar;
    }

    // ================================================================== actions

    private void updateCropNameField() {
        boolean other = OTHER.equals(typeBox.getSelectedItem());
        cropNameField.setEnabled(other);
        if (!other) {
            cropNameField.setText("");
        }
    }

    private void updatePreview() {
        try {
            double w = Double.parseDouble(weightField.getText().trim());
            double rate = POTATO.equals(typeBox.getSelectedItem()) ? PotatoLot.RATE : VegetableLot.RATE;
            previewLabel.setText(w > 0
                    ? String.format(Locale.US, "≈ %d sacks · rent %,.2f BDT", (int) Math.ceil(w / StoredCrop.KG_PER_SACK), w * rate)
                    : " ");
        } catch (NumberFormatException e) {
            previewLabel.setText(" ");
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
            // POLYMORPHISM: the variable type is StoredCrop, the object is a subclass
            StoredCrop lot = POTATO.equals(typeBox.getSelectedItem())
                    ? new PotatoLot(id, farmerField.getText(), phoneField.getText(), weight, LocalDate.now())
                    : new VegetableLot(id, farmerField.getText(), phoneField.getText(), weight,
                                       LocalDate.now(), cropNameField.getText());
            facility.checkIn(lot);

            JOptionPane.showMessageDialog(this,
                    String.format(Locale.US, "Stored %s for %s.%nLot ID: %s%nWeight: %,.2f kg (%d sacks)%nRent: %s",
                            lot.cropLabel(), lot.getFarmerName(), lot.getLotId(),
                            lot.getWeightKg(), lot.getSackCount(), lot.getFormattedRent()),
                    "Check-In Successful", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refresh();
            statusLabel.setText("Stored lot " + lot.getLotId() + ".");
        } catch (IllegalArgumentException ex) {   // unchecked: bad input
            showError(ex.getMessage());
        } catch (StorageException ex) {           // checked: duplicate, capacity, file problem
            showError(ex.getMessage());
        }
    }

    private void handleCheckOut() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "First click a row in the table to select a lot.",
                    "No Lot Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        StoredCrop lot = tableModel.getLotAt(table.convertRowIndexToModel(viewRow));
        int answer = JOptionPane.showConfirmDialog(this,
                "Check out lot " + lot.getLotId() + " (" + lot.cropLabel() + ", " + lot.getFarmerName()
                        + ") and give it back to the farmer?",
                "Confirm Check-Out", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            facility.checkOut(lot);
            refresh();
            statusLabel.setText("Checked out lot " + lot.getLotId() + ".");
            new ReceiptDialog(this, lot).setVisible(true);
        } catch (StorageException ex) {
            showError(ex.getMessage());
        }
    }

    private void showReport() {
        Map<String, Double> rent = facility.getRentByCrop();
        Map<String, Double> weight = facility.getWeightByCrop();
        if (rent.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No crops in storage yet.", "Crop Report", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-16s %12s %16s%n", "Crop", "Weight (kg)", "Rent (BDT)"));
        sb.append("-".repeat(46)).append('\n');
        for (Map.Entry<String, Double> e : rent.entrySet()) {
            sb.append(String.format(Locale.US, "%-16s %,12.2f %,16.2f%n", e.getKey(), weight.get(e.getKey()), e.getValue()));
        }
        sb.append("-".repeat(46)).append('\n');
        sb.append(String.format(Locale.US, "%-16s %,12.2f %,16.2f%n", "TOTAL", facility.getUsedKg(), facility.getTotalRentDue()));
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Crop Report", JOptionPane.PLAIN_MESSAGE);
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        ThemeManager.apply(darkMode);
        themeButton.setText(darkMode ? "Light Mode" : "Dark Mode");
    }

    // =========================================================== refresh helpers

    private void refresh() {
        refreshTable();
        nextIdLabel.setText("Next Lot ID: " + facility.nextLotId());
        double used = facility.getUsedKg();
        double cap = facility.getCapacityKg();
        lotsValue.setText(String.valueOf(facility.getLotCount()));
        usedValue.setText(String.format(Locale.US, "%,.1f kg (%.1f%%)", used, used / cap * 100));
        freeValue.setText(String.format(Locale.US, "%,.1f kg", facility.getFreeSpaceKg()));
        rentValue.setText(String.format(Locale.US, "%,.2f BDT", facility.getTotalRentDue()));
        capacityBar.setValue((int) Math.round(used / cap * 1000));
        if (statusLabel.getText().isEmpty()) {
            statusLabel.setText("Ready. Capacity " + String.format(Locale.US, "%,.0f", cap) + " kg.");
        }
    }

    private void refreshTable() {
        String sort = (String) sortBox.getSelectedItem();
        List<StoredCrop> rows;
        if ("Highest rent".equals(sort)) {
            rows = facility.search(searchField.getText(), StoredCrop.BY_RENT_DESC);
        } else if ("Farmer name".equals(sort)) {
            rows = facility.search(searchField.getText(), StoredCrop.BY_FARMER);
        } else {
            rows = facility.search(searchField.getText());
        }
        tableModel.setLots(rows);
    }

    private void clearForm() {
        farmerField.setText("");
        phoneField.setText("");
        weightField.setText("");
        cropNameField.setText("");
        previewLabel.setText(" ");
        farmerField.requestFocus();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Cannot Continue", JOptionPane.ERROR_MESSAGE);
    }

    private static Color mutedColor() {
        Color c = UIManager.getColor("Label.disabledForeground");
        return c != null ? c : Color.GRAY;
    }

    /** Small helper: turns a Runnable into a DocumentListener (lambda friendly). */
    private static DocumentListener onChange(Runnable action) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { action.run(); }
            @Override public void removeUpdate(DocumentEvent e)  { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        };
    }

    // ============================================================ nested classes

    /**
     * NESTED CLASS + INHERITANCE + OVERRIDING:
     * extends AbstractTableModel and overrides the methods JTable calls.
     */
    static class LotTableModel extends AbstractTableModel {
        private static final String[] COLUMNS =
                {"Lot ID", "Crop", "Farmer", "Phone", "Weight (kg)", "Sacks", "Rent (BDT)", "Stored On"};
        private final List<StoredCrop> lots = new ArrayList<>();

        void setLots(List<StoredCrop> newLots) {
            lots.clear();
            lots.addAll(newLots);
            fireTableDataChanged();
        }

        StoredCrop getLotAt(int row) {
            return lots.get(row);
        }

        @Override public int getRowCount()          { return lots.size(); }
        @Override public int getColumnCount()       { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }

        @Override
        public Class<?> getColumnClass(int c) {
            switch (c) {
                case 4: case 6: return Double.class;
                case 5: return Integer.class;
                default: return String.class;
            }
        }

        @Override
        public Object getValueAt(int row, int col) {
            StoredCrop lot = lots.get(row);
            switch (col) {
                case 0: return lot.getLotId();
                case 1: return lot.cropLabel();       // polymorphic call
                case 2: return lot.getFarmerName();
                case 3: return lot.getPhone();
                case 4: return lot.getWeightKg();
                case 5: return lot.getSackCount();
                case 6: return lot.getTotalRent();    // polymorphic call
                default: return lot.getStoredOn().toString();
            }
        }
    }

    /** Shows numbers as 1,250.00 and right-aligns them. Overrides setValue(). */
    static class NumberRenderer extends DefaultTableCellRenderer {
        NumberRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        protected void setValue(Object value) {
            setText(value instanceof Double ? String.format(Locale.US, "%,.2f", (Double) value) : String.valueOf(value));
        }
    }

    // ===================================================================== main

    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Himagar");
        ThemeManager.apply(false);

        SwingUtilities.invokeLater(() -> {
            StorageFacility facility;
            try {
                facility = new StorageFacility();
            } catch (StorageException ex) {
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
