package project;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class LoginDialog extends JDialog {
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final List<UserAccount> users;
    private UserAccount authenticated;

    public LoginDialog(Window owner) {
        super(owner, "Sign in to EstateDesk", ModalityType.APPLICATION_MODAL);
        users = UserStorage.load();
        build();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.WHITE);
        root.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel hero = new JPanel();
        hero.setBackground(UIConstants.DARK_BG);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(30, 34, 28, 34));
        JLabel brand = new JLabel("EstateDesk");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brand.setForeground(UIConstants.WHITE);
        JLabel tagline = new JLabel("Property management made simple");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(new Color(203, 213, 225));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.add(brand);
        hero.add(Box.createVerticalStrut(5));
        hero.add(tagline);
        root.add(hero, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIConstants.WHITE);
        form.setBorder(new EmptyBorder(24, 34, 18, 34));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 6, 0);
        JLabel heading = new JLabel("Welcome back");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(UIConstants.TEXT_COLOR);
        g.gridy = 0; form.add(heading, g);
        JLabel help = new JLabel("Sign in to continue to your workspace.");
        help.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        help.setForeground(UIConstants.MUTED_TEXT);
        g.gridy = 1; g.insets = new Insets(0, 0, 18, 0); form.add(help, g);
        g.insets = new Insets(0, 0, 5, 0);
        JLabel userLabel = new JLabel("Username"); userLabel.setFont(UIConstants.HEADER_FONT);
        g.gridy = 2; form.add(userLabel, g);
        username.setFont(UIConstants.INPUT_FONT); username.setPreferredSize(new Dimension(300, 36));
        g.gridy = 3; g.insets = new Insets(0, 0, 14, 0); form.add(username, g);
        JLabel passLabel = new JLabel("Password"); passLabel.setFont(UIConstants.HEADER_FONT);
        g.gridy = 4; g.insets = new Insets(0, 0, 5, 0); form.add(passLabel, g);
        password.setFont(UIConstants.INPUT_FONT); password.setPreferredSize(new Dimension(300, 36));
        g.gridy = 5; g.insets = new Insets(0, 0, 4, 0); form.add(password, g);
        root.add(form, BorderLayout.CENTER);

        JButton register = new JButton("Create account");
        JButton signIn = new JButton("Sign in");
        for (JButton b : new JButton[]{register, signIn}) {
            b.setFont(UIConstants.BUTTON_FONT); b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setPreferredSize(new Dimension(130, 38));
        }
        signIn.setBackground(UIConstants.PRIMARY_COLOR); signIn.setForeground(Color.WHITE);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        buttons.setBackground(UIConstants.LIGHT_BG);
        buttons.setBorder(new EmptyBorder(0, 24, 0, 24));
        buttons.add(register); buttons.add(signIn);
        root.add(buttons, BorderLayout.SOUTH);

        signIn.addActionListener(e -> login());
        register.addActionListener(e -> register());
        getRootPane().setDefaultButton(signIn);
        setContentPane(root);
        setSize(430, 440);
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void login() {
        String name = username.getText().trim();
        String pass = new String(password.getPassword());
        if (name.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your username and password.", "Sign in", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (UserAccount u : users) {
            if (u.getUsername().equalsIgnoreCase(name) && u.passwordMatches(pass)) {
                UserStorage.saveAccount(u);
                authenticated = u;
                dispose();
                return;
            }
        }
        password.setText("");
        password.requestFocus();
        JOptionPane.showMessageDialog(this, "The username or password is incorrect.", "Unable to sign in", JOptionPane.ERROR_MESSAGE);
    }

    private void register() {
        JTextField name = new JTextField();
        JPasswordField pass = new JPasswordField();
        JPasswordField confirm = new JPasswordField();
        Object[] fields = {"Username:", name, "Password:", pass, "Confirm password:", confirm};
        int result = JOptionPane.showConfirmDialog(this, fields, "Create Account", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        String n = name.getText().trim();
        String p = new String(pass.getPassword());
        String c = new String(confirm.getPassword());
        if (n.length() < 3 || p.length() < 8) {
            JOptionPane.showMessageDialog(this, "Username must be at least 3 characters and password at least 8 characters."); return;
        }
        if (!p.equals(c)) { JOptionPane.showMessageDialog(this, "Passwords do not match."); return; }
        for (UserAccount u : users) if (u.getUsername().equalsIgnoreCase(n)) { JOptionPane.showMessageDialog(this, "That username already exists."); return; }
        users.add(new UserAccount(n, p, false));
        UserStorage.save(users);
        username.setText(n); password.setText("");
        JOptionPane.showMessageDialog(this, "Account created. You can now sign in.", "Account Created", JOptionPane.INFORMATION_MESSAGE);
    }

    public UserAccount getAuthenticatedUser() { return authenticated; }
}
