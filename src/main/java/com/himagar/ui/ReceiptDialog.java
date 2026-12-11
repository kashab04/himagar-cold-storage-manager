package com.himagar.ui;

import com.himagar.model.StoredCrop;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Check-out receipt window.
 * INHERITANCE from a library class: ReceiptDialog IS-A JDialog.
 */
public class ReceiptDialog extends JDialog {

    private final JTextArea area;
    private final StoredCrop lot;

    public ReceiptDialog(JFrame owner, StoredCrop lot) {
        super(owner, "Check-Out Receipt", true); // true = modal
        this.lot = lot;

        area = new JTextArea(buildReceipt(lot));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JButton save = new JButton("Save as .txt");
        JButton print = new JButton("Print");
        JButton done = new JButton("Done");
        save.addActionListener(e -> saveToFile());
        print.addActionListener(e -> printReceipt());
        done.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(save);
        buttons.add(print);
        buttons.add(done);

        setLayout(new BorderLayout());
        add(new JScrollPane(area), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(done);
        pack();
        setLocationRelativeTo(owner);
    }

    /** STATIC helper: builds the text, needs no object state, so it is easy to test. */
    public static String buildReceipt(StoredCrop lot) {
        String line = "----------------------------------------";
        return String.join("\n",
                "        HIMAGAR COLD STORAGE",
                "          Check-Out Receipt",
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
                String.format("TOTAL RENT   : %s", lot.getFormattedRent()),
                line,
                "      Thank you! Dhonnobad!");
    }

    /** FILE I/O: writes the receipt to a text file chosen by the user. */
    private void saveToFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("receipt_" + lot.getLotId() + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8)) {
            out.println(area.getText());
            JOptionPane.showMessageDialog(this, "Receipt saved to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage(),
                    "Save Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printReceipt() {
        try {
            area.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "Could not print: " + ex.getMessage(),
                    "Print Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
