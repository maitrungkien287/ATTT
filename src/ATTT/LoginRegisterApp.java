package ATTT;

import javax.swing.*;
import java.awt.*;

public class LoginRegisterApp {

    private final AuthService auth = new AuthService();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginRegisterApp().createAndShow());
    }

    private void createAndShow() {
        JFrame frame = new JFrame("Login/Register (Custom MD5 + Salt)");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Register", buildRegisterPanel());
        tabs.addTab("Login", buildLoginPanel());

        frame.setContentPane(tabs);
        frame.setSize(520, 320);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = baseGbc();

        JTextField user = new JTextField(20);
        JPasswordField pass = new JPasswordField(20);
        JPasswordField confirm = new JPasswordField(20);
        JLabel status = new JLabel(" ");

        JButton btn = new JButton("Register");
        btn.addActionListener(e -> {
            try {
                String u = user.getText();
                String p = new String(pass.getPassword());
                String c = new String(confirm.getPassword());
                status.setText(auth.register(u, p, c));
            } catch (Exception ex) {
                status.setText("Error: " + ex.getMessage());
            }
        });

        int r = 0;
        addRow(panel, g, r++, "Username:", user);
        addRow(panel, g, r++, "Password:", pass);
        addRow(panel, g, r++, "Confirm:", confirm);

        g.gridx = 1; g.gridy = r; g.anchor = GridBagConstraints.LINE_START;
        panel.add(btn, g);

        g.gridx = 0; g.gridy = r+1; g.gridwidth = 2; g.insets = new Insets(12, 6, 6, 6);
        panel.add(status, g);

        return panel;
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = baseGbc();

        JTextField user = new JTextField(20);
        JPasswordField pass = new JPasswordField(20);
        JLabel status = new JLabel(" ");

        JButton btn = new JButton("Login");
        btn.addActionListener(e -> {
            try {
                String u = user.getText();
                String p = new String(pass.getPassword());
                status.setText(auth.login(u, p));
            } catch (Exception ex) {
                status.setText("Error: " + ex.getMessage());
            }
        });

        int r = 0;
        addRow(panel, g, r++, "Username:", user);
        addRow(panel, g, r++, "Password:", pass);

        g.gridx = 1; g.gridy = r; g.anchor = GridBagConstraints.LINE_START;
        panel.add(btn, g);

        g.gridx = 0; g.gridy = r+1; g.gridwidth = 2; g.insets = new Insets(12, 6, 6, 6);
        panel.add(status, g);

        return panel;
    }

    private static GridBagConstraints baseGbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        return g;
    }

    private static void addRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        panel.add(new JLabel(label), g);

        g.gridx = 1; g.gridy = row; g.weightx = 1.0;
        panel.add(field, g);
    }
}
