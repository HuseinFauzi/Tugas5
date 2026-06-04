package com.bukuku;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminDashboard extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtNama, txtPinjam, txtKembali;
    private JComboBox<String> cmbStatus;
    private int selectedId = -1;

    public AdminDashboard() {
        setTitle("BukuKu - Dashboard Admin");
        setSize(920, 610);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
        loadData();
    }

    private void initUI() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Style.BG);
        add(panel);

        JLabel title = Style.title("Dashboard Admin BukuKu");
        title.setBounds(310, 20, 320, 35);
        panel.add(title);

        model = new DefaultTableModel(new String[]{"ID", "User", "Buku", "Nama Peminjam", "Tgl Pinjam", "Tgl Kembali", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(30, 75, 850, 265);
        panel.add(scroll);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtNama.setText(model.getValueAt(row, 3).toString());
                txtPinjam.setText(model.getValueAt(row, 4).toString());
                txtKembali.setText(model.getValueAt(row, 5).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 6).toString());
            }
        });

        JLabel info = new JLabel("Klik baris tabel untuk mengedit atau menghapus data peminjaman.");
        info.setBounds(30, 350, 600, 25);
        panel.add(info);

        JLabel lNama = new JLabel("Nama Peminjam");
        lNama.setBounds(60, 395, 130, 25);
        panel.add(lNama);
        txtNama = new JTextField();
        txtNama.setBounds(190, 395, 220, 35);
        panel.add(txtNama);

        JLabel lPinjam = new JLabel("Tanggal Pinjam");
        lPinjam.setBounds(450, 395, 130, 25);
        panel.add(lPinjam);
        txtPinjam = new JTextField();
        txtPinjam.setBounds(580, 395, 220, 35);
        panel.add(txtPinjam);

        JLabel lKembali = new JLabel("Tanggal Kembali");
        lKembali.setBounds(60, 445, 130, 25);
        panel.add(lKembali);
        txtKembali = new JTextField();
        txtKembali.setBounds(190, 445, 220, 35);
        panel.add(txtKembali);

        JLabel lStatus = new JLabel("Status");
        lStatus.setBounds(450, 445, 130, 25);
        panel.add(lStatus);
        cmbStatus = new JComboBox<>(new String[]{"Dipinjam", "Dikembalikan"});
        cmbStatus.setBounds(580, 445, 220, 35);
        panel.add(cmbStatus);

        JButton btnEdit = new JButton("EDIT DATA");
        btnEdit.setBounds(190, 505, 140, 40);
        Style.button(btnEdit, Style.PRIMARY);
        btnEdit.addActionListener(e -> editData());
        panel.add(btnEdit);

        JButton btnDelete = new JButton("HAPUS DATA");
        btnDelete.setBounds(350, 505, 140, 40);
        Style.button(btnDelete, Style.DANGER);
        btnDelete.addActionListener(e -> deleteData());
        panel.add(btnDelete);

        JButton btnRefresh = new JButton("REFRESH");
        btnRefresh.setBounds(510, 505, 120, 40);
        Style.button(btnRefresh, Style.DARK);
        btnRefresh.addActionListener(e -> loadData());
        panel.add(btnRefresh);

        JButton btnLogout = new JButton("LOGOUT");
        btnLogout.setBounds(650, 505, 120, 40);
        Style.button(btnLogout, Style.DARK);
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        panel.add(btnLogout);
    }

    private void loadData() {
        model.setRowCount(0);
        selectedId = -1;
        String sql = "SELECT p.id_peminjaman, u.username, b.judul, p.nama_peminjam, p.tanggal_pinjam, p.tanggal_kembali, p.status " +
                     "FROM peminjaman p JOIN users u ON p.id_user=u.id_user JOIN buku b ON p.id_buku=b.id_buku ORDER BY p.id_peminjaman DESC";
        try (Connection conn = DBConnection.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_peminjaman"), rs.getString("username"), rs.getString("judul"),
                    rs.getString("nama_peminjam"), rs.getDate("tanggal_pinjam"), rs.getDate("tanggal_kembali"), rs.getString("status")
                });
            }
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menampilkan data: " + ex.getMessage());
        }
    }

    private void editData() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu!");
            return;
        }
        if (txtNama.getText().trim().isEmpty() || txtPinjam.getText().trim().isEmpty() || txtKembali.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data edit tidak boleh kosong!");
            return;
        }
        String sql = "UPDATE peminjaman SET nama_peminjam=?, tanggal_pinjam=?, tanggal_kembali=?, status=? WHERE id_peminjaman=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNama.getText().trim());
            ps.setString(2, txtPinjam.getText().trim());
            ps.setString(3, txtKembali.getText().trim());
            ps.setString(4, cmbStatus.getSelectedItem().toString());
            ps.setInt(5, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil diedit!");
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus yyyy-MM-dd. Error: " + ex.getMessage());
        }
    }

    private void deleteData() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM peminjaman WHERE id_peminjaman=?")) {
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal hapus data: " + ex.getMessage());
        }
    }

    private void clearForm() {
        txtNama.setText("");
        txtPinjam.setText("");
        txtKembali.setText("");
        cmbStatus.setSelectedIndex(0);
    }
}
