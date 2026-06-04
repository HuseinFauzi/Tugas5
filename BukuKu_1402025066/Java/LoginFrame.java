package com.bukuku;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShow;

    public LoginFrame() {
        setTitle("BukuKu - Login");
        setSize(430, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Style.BG);
        add(root);

        JPanel box = new JPanel(null);
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createLineBorder(new Color(225, 229, 240)));
        root.add(box, BorderLayout.CENTER);

        JLabel logo = Style.title("📚 BukuKu");
        logo.setBounds(145, 35, 180, 35);
        box.add(logo);

        JLabel sub = new JLabel("Login untuk masuk ke aplikasi");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setBounds(115, 75, 230, 25);
        box.add(sub);

        JLabel lblUser = new JLabel("Username");
        lblUser.setBounds(55, 125, 300, 25);
        box.add(lblUser);
        txtUsername = new JTextField();
        txtUsername.setBounds(55, 150, 310, 38);
        box.add(txtUsername);

        JLabel lblPass = new JLabel("Password");
        lblPass.setBounds(55, 200, 300, 25);
        box.add(lblPass);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(55, 225, 310, 38);
        box.add(txtPassword);

        chkShow = new JCheckBox("Tampilkan password");
        chkShow.setBackground(Color.WHITE);
        chkShow.setBounds(55, 270, 200, 25);
        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? (char)0 : '•'));
        box.add(chkShow);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(55, 315, 310, 42);
        Style.button(btnLogin, Style.PRIMARY);
        btnLogin.addActionListener(e -> login());
        box.add(btnLogin);

        JButton btnRegister = new JButton("Belum punya akun? Register");
        btnRegister.setBounds(55, 370, 310, 38);
        Style.button(btnRegister, Style.DARK);
        btnRegister.addActionListener(e -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });
        box.add(btnRegister);
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!");
            return;
        }

        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                UserSession.idUser = rs.getInt("id_user");
                UserSession.nama = rs.getString("nama");
                UserSession.username = rs.getString("username");
                UserSession.role = rs.getString("role");

                JOptionPane.showMessageDialog(this, "Login berhasil sebagai " + UserSession.role);
                dispose();
                if ("admin".equalsIgnoreCase(UserSession.role)) new AdminDashboard().setVisible(true);
                else new UserHomeFrame().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Username atau password salah!");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Koneksi database gagal: " + ex.getMessage());
        }
    }
}
