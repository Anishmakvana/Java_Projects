import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class CurrencyConverter extends JFrame implements ActionListener {

    JLabel title, output;
    JTextField input;
    JComboBox<String> choiceFrom, choiceTo;
    JButton convert;

    public CurrencyConverter() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Currency Converter");
        setSize(500, 400);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        title = new JLabel("Currency Converter", JLabel.CENTER);
        title.setFont(new Font("Times New Roman", Font.BOLD, 26));
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.add(title, BorderLayout.CENTER);
        add(titlePanel, BorderLayout.NORTH);

        input = new JTextField();

        choiceFrom = new JComboBox<>(new String[]{
                "INR", "USD", "EUR", "CAD", "JPY", "CNY", "BTC"
        });

        choiceTo = new JComboBox<>(new String[]{
                "INR", "USD", "EUR", "CAD", "JPY", "CNY", "BTC"
        });

        convert = new JButton("CONVERT");
        convert.addActionListener(this);

        output = new JLabel("Result", JLabel.CENTER);
        output.setFont(new Font("Times New Roman", Font.BOLD, 18));
        output.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        JPanel formPanel = new JPanel(new GridLayout(5, 1, 10, 10));

formPanel.add(createCenteredRow("Amount:", input));
formPanel.add(createCenteredRow("From:", choiceFrom));
formPanel.add(createCenteredRow("To:", choiceTo));

JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
buttonPanel.add(convert);


formPanel.add(buttonPanel);

JPanel resultPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
resultPanel.add(output);

formPanel.add(resultPanel);

add(formPanel, BorderLayout.CENTER);

    }
    private JPanel createCenteredRow(String labelText, JComponent field) {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

    JLabel label = new JLabel(labelText);
    label.setPreferredSize(new Dimension(80, 25)); // equal width labels

    field.setPreferredSize(new Dimension(180, 25));

    panel.add(label);
    panel.add(field);

    return panel;
}

    @Override
    public void actionPerformed(ActionEvent e) {
        double amount = Double.parseDouble(input.getText());
        String from = choiceFrom.getSelectedItem().toString();
        String to = choiceTo.getSelectedItem().toString();

        double result = convertCurrency(amount, from, to);
        output.setText(amount + " " + from + " = " + result + " " + to+ "Thanks");
    }

    private double convertCurrency(double amount, String from, String to) {

        if (from.equals(to)) return amount;

        // USD base conversion
        switch (from) {
            case "INR": amount *= 0.012; break;
            case "EUR": amount *= 1.06; break;
            case "CAD": amount *= 0.74; break;
            case "JPY": amount *= 0.0075; break;
            case "CNY": amount *= 0.145; break;
            case "BTC": amount *= 16820.84; break;
        }

        switch (to) {
            case "INR": return amount * 82.7;
            case "EUR": return amount * 0.94;
            case "CAD": return amount * 1.35;
            case "JPY": return amount * 132.4;
            case "CNY": return amount * 6.87;
            case "BTC": return amount * 0.000059;
            default: return amount; // USD
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CurrencyConverter().setVisible(true);
        });
    }
}
