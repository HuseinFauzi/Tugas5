package com.bukuku;

import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;

public class UserHomeFrame extends JFrame {
    private JTextField txtNama;
    private JComboBox<ItemBuku> cmbBuku;
    private JDateChooser datePinjam, dateKembali;

    public UserHomeFrame() {
        setTitle("BukuKu - Beranda User");
        setSize(620, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
        loadBuku();
    }

    private void initUI() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Style.BG);
        add(panel);

        JLabel title = Style.title("Form Peminjaman Buku");
        title.setBounds(170, 25, 300, 35);
        panel.add(title);

        JLabel welcome = new JLabel("Halo, " + UserSession.nama + " 👋");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 14));
        welcome.setBounds(40, 75, 300, 25);
        panel.add(welcome);

        JLabel lNama = new JLabel("Nama Peminjam");
        lNama.setBounds(70, 125, 180, 25);
        panel.add(lNama);
        txtNama = new JTextField(UserSession.nama);
        txtNama.setBounds(220, 125, 310, 35);
        panel.add(txtNama);

        JLabel lBuku = new JLabel("Pilih Buku");
        lBuku.setBounds(70, 180, 180, 25);
        panel.add(lBuku);
        cmbBuku = new JComboBox<>();
        cmbBuku.setBounds(220, 180, 310, 35);
        panel.add(cmbBuku);

        JLabel lPinjam = new JLabel("Tanggal Pinjam");
        lPinjam.setBounds(70, 235, 180, 25);
        panel.add(lPinjam);
        datePinjam = new JDateChooser();
        datePinjam.setDateFormatString("yyyy-MM-dd");
        datePinjam.setBounds(220, 235, 310, 35);
        panel.add(datePinjam);

        JLabel lKembali = new JLabel("Tanggal Kembali");
        lKembali.setBounds(70, 290, 180, 25);
        panel.add(lKembali);
        dateKembali = new JDateChooser();
        dateKembali.setDateFormatString("yyyy-MM-dd");
        dateKembali.setBounds(220, 290, 310, 35);
        panel.add(dateKembali);

        JButton btnSimpan = new JButton("SIMPAN PEMINJAMAN");
        btnSimpan.setBounds(220, 355, 220, 42);
        Style.button(btnSimpan, Style.PRIMARY);
        btnSimpan.addActionListener(e -> simpanPeminjaman());
        panel.add(btnSimpan);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(455, 355, 75, 42);
        Style.button(btnLogout, Style.DARK);
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        panel.add(btnLogout);
    }

    private void loadBuku() {
        cmbBuku.removeAllItems();
        try (Connection conn = DBConnection.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM buku WHERE stok > 0 ORDER BY judul")) {
            while (rs.next()) {
                cmbBuku.addItem(new ItemBuku(rs.getInt("id_buku"), rs.getString("judul"), rs.getInt("stok")));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal load buku: " + ex.getMessage());
        }
    }

    private void simpanPeminjaman() {
        if (txtNama.getText().trim().isEmpty() || cmbBuku.getSelectedItem() == null || datePinjam.getDate() == null || dateKembali.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Semua data peminjaman wajib diisi!");
            return;
        }
        if (dateKembali.getDate().before(datePinjam.getDate())) {
            JOptionPane.showMessageDialog(this, "Tanggal kembali tidak boleh sebelum tanggal pinjam!");
            return;
        }

        ItemBuku buku = (ItemBuku) cmbBuku.getSelectedItem();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String sql = "INSERT INTO peminjaman(id_user, id_buku, nama_peminjam, tanggal_pinjam, tanggal_kembali, status) VALUES(?,?,?,?,?,'Dipinjam')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, UserSession.idUser);
            ps.setInt(2, buku.id);
            ps.setString(3, txtNama.getText().trim());
            ps.setString(4, sdf.format(datePinjam.getDate()));
            ps.setString(5, sdf.format(dateKembali.getDate()));
            ps.executeUpdate();

            PreparedStatement stok = conn.prepareStatement("UPDATE buku SET stok = stok - 1 WHERE id_buku=? AND stok > 0");
            stok.setInt(1, buku.id);
            stok.executeUpdate();
            conn.commit();

            JOptionPane.showMessageDialog(this, "Peminjaman berhasil disimpan!");
            txtNama.setText(UserSession.nama);
            datePinjam.setDate(null);
            dateKembali.setDate(null);
            loadBuku();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + ex.getMessage());
        }
    }
}
