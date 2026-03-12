package atm.management.system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CurrencyConverter extends JFrame implements ActionListener {
    JTextField amountField;
    JComboBox<String> fromCurrency, toCurrency;
    JButton convertButton, backButton;
    JLabel resultLabel;
    String pin;

    CurrencyConverter(String pin) {
        this.pin = pin;
        setTitle("Currency Converter");
        setSize(400, 300);
        setLocation(500, 200);
        setLayout(null);
        
        JLabel title = new JLabel("Currency Converter");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(100, 20, 200, 30);
        add(title);

        JLabel fromLabel = new JLabel("From:");
        fromLabel.setBounds(50, 60, 100, 25);
        add(fromLabel);

        fromCurrency = new JComboBox<>(getCurrencies());
        fromCurrency.setBounds(150, 60, 150, 25);
        add(fromCurrency);

        JLabel toLabel = new JLabel("To:");
        toLabel.setBounds(50, 100, 100, 25);
        add(toLabel);

        toCurrency = new JComboBox<>(getCurrencies());
        toCurrency.setBounds(150, 100, 150, 25);
        add(toCurrency);

        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setBounds(50, 140, 100, 25);
        add(amountLabel);

        amountField = new JTextField();
        amountField.setBounds(150, 140, 150, 25);
        add(amountField);

        convertButton = new JButton("Convert");
        convertButton.setBounds(50, 180, 100, 30);
        convertButton.addActionListener(this);
        add(convertButton);

        backButton = new JButton("Back");
        backButton.setBounds(200, 180, 100, 30);
        backButton.addActionListener(this);
        add(backButton);

        resultLabel = new JLabel();
        resultLabel.setBounds(50, 220, 300, 25);
        add(resultLabel);

        setVisible(true);
    }

    public String[] getCurrencies() {
        String[] currencies = {};
        try {
            Conn conn = new Conn();
            ResultSet rs = conn.s.executeQuery("SELECT currency_code FROM currency_rates");
            rs.last();
            int size = rs.getRow();
            rs.beforeFirst();
            currencies = new String[size];
            int index = 0;
            while (rs.next()) {
                currencies[index++] = rs.getString("currency_code");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return currencies;
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == convertButton) {
            String from = (String) fromCurrency.getSelectedItem();
            String to = (String) toCurrency.getSelectedItem();
            String amountText = amountField.getText();
            if (amountText.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Enter an amount to convert.");
                return;
            }

            try {
                double amount = Double.parseDouble(amountText);
                Conn conn = new Conn();
                ResultSet rsFrom = conn.s.executeQuery("SELECT exchange_rate FROM currency_rates WHERE currency_code='" + from + "'");
                ResultSet rsTo = conn.s.executeQuery("SELECT exchange_rate FROM currency_rates WHERE currency_code='" + to + "'");

                if (rsFrom.next() && rsTo.next()) {
                    double fromRate = rsFrom.getDouble("exchange_rate");
                    double toRate = rsTo.getDouble("exchange_rate");
                    double convertedAmount = (amount / fromRate) * toRate;
                    resultLabel.setText("Converted Amount: " + String.format("%.2f", convertedAmount) + " " + to);
                } else {
                    JOptionPane.showMessageDialog(null, "Exchange rate not found!");
                }
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Conversion error!");
            }
        } else if (ae.getSource() == backButton) {
            setVisible(false);
            new Transactions(pin).setVisible(true);
        }
    }

    public static void main(String[] args) {
        new CurrencyConverter("");
    }
}
