package com.bukuku;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class RegisterFrame extends JFrame {
    private JTextField txtNama, txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JCheckBox chkShow;

    public RegisterFrame() {
        setTitle("BukuKu - Register");
        setSize(450, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        add(panel);

        JLabel title = Style.title("Daftar Akun BukuKu");
        title.setBounds(110, 35, 250, 35);
        panel.add(title);

        JLabel lNama = new JLabel("Nama Lengkap");
        lNama.setBounds(60, 100, 310, 25);
        panel.add(lNama);
        txtNama = new JTextField();
        txtNama.setBounds(60, 125, 320, 38);
        panel.add(txtNama);

        JLabel lUser = new JLabel("Username");
        lUser.setBounds(60, 175, 310, 25);
        panel.add(lUser);
        txtUsername = new JTextField();
        txtUsername.setBounds(60, 200, 320, 38);
        panel.add(txtUsername);

        JLabel lPass = new JLabel("Password minimal 8 karakter");
        lPass.setBounds(60, 250, 310, 25);
        panel.add(lPass);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(60, 275, 320, 38);
        panel.add(txtPassword);

        chkShow = new JCheckBox("Tampilkan password");
        chkShow.setBackground(Color.WHITE);
        chkShow.setBounds(60, 318, 180, 25);
        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? (char)0 : '•'));
        panel.add(chkShow);

        JLabel lRole = new JLabel("Role");
        lRole.setBounds(60, 350, 310, 25);
        panel.add(lRole);
        cmbRole = new JComboBox<>(new String[]{"user", "admin"});
        cmbRole.setBounds(60, 375, 320, 38);
        panel.add(cmbRole);

        JButton btnDaftar = new JButton("REGISTER");
        btnDaftar.setBounds(60, 435, 320, 42);
        Style.button(btnDaftar, Style.PRIMARY);
        btnDaftar.addActionListener(e -> register());
        panel.add(btnDaftar);

        JButton btnBack = new JButton("Kembali ke Login");
        btnBack.setBounds(60, 490, 320, 35);
        Style.button(btnBack, Style.DARK);
        btnBack.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        panel.add(btnBack);
    }

    private void register() {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String role = cmbRole.getSelectedItem().toString();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!");
            return;
        }
        if (password.length() < 8) {
            JOptionPane.showMessageDialog(this, "Password minimal 8 karakter!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement cek = conn.prepareStatement("SELECT username FROM users WHERE username=?");
            cek.setString(1, username);
            if (cek.executeQuery().next()) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan!");
                return;
            }

            PreparedStatement ps = conn.prepareStatement("INSERT INTO users(nama, username, password, role) VALUES(?,?,?,?)");
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registrasi berhasil, silakan login.");
            dispose();
            new LoginFrame().setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal register: " + ex.getMessage());
        }
    }
}
