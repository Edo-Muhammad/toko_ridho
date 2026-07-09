package TokoRidho;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class TampilBarang extends JFrame {

    private JTable tabel;
    private DefaultTableModel modelTabel;
    private JTextField txtCari;

    public TampilBarang() {
        initComponents();
        loadData("");
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Data Barang - Toko Ridho");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Tema.PRIMARY);
        headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        JLabel lblTitle = new JLabel("DATA BARANG");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        // Toolbar
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolPanel.setBackground(Color.WHITE);
        toolPanel.add(new JLabel("Cari:"));
        txtCari = new JTextField(20);
        JButton btnCari = buatBtn("Cari", Tema.ACCENT);
        JButton btnRefresh = buatBtn("Refresh", Tema.NETRAL);
        JButton btnTambah = buatBtn("+ Tambah Barang", Tema.SUKSES);
        JButton btnEdit = buatBtn("Edit", Tema.EDIT);
        JButton btnHapus = buatBtn("Hapus", Tema.BAHAYA);
        toolPanel.add(txtCari);
        toolPanel.add(btnCari);
        toolPanel.add(btnRefresh);
        toolPanel.add(new JSeparator(SwingConstants.VERTICAL));
        toolPanel.add(btnTambah);
        toolPanel.add(btnEdit);
        toolPanel.add(btnHapus);

        // Tabel
        String[] kolom = {"ID", "Kode", "Nama Barang", "Kategori", "Harga Beli", "Harga Jual", "Stok", "Satuan"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(26);
        tabel.getColumnModel().getColumn(0).setMaxWidth(40);
        tabel.setFont(new Font("Arial", Font.PLAIN, 12));
        tabel.setSelectionBackground(new Color(200, 230, 255));

        // ===== HEADER RENDERER =====
        JTableHeader header = tabel.getTableHeader();
        header.setOpaque(true);
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(Tema.PRIMARY);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Arial", Font.BOLD, 12));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createLineBorder(Tema.PRIMARY.darker(), 1));
                return label;
            }
        };
        for (int i = 0; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(toolPanel, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tengah, BorderLayout.CENTER);
        add(mainPanel);

        // Events
        btnCari.addActionListener(e -> loadData(txtCari.getText()));
        btnRefresh.addActionListener(e -> { txtCari.setText(""); loadData(""); });
        txtCari.addActionListener(e -> loadData(txtCari.getText()));
        btnTambah.addActionListener(e -> new TambahBarang(this).setVisible(true));
        btnEdit.addActionListener(e -> {
            if (tabel.getSelectedRow() < 0) { JOptionPane.showMessageDialog(this, "Pilih data yang ingin diedit!"); return; }
            int id = (int) modelTabel.getValueAt(tabel.getSelectedRow(), 0);
            new TambahBarang(this, id).setVisible(true);
        });
        btnHapus.addActionListener(e -> hapusData());
    }

    public void loadData(String keyword) {
        modelTabel.setRowCount(0);
        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM barang WHERE kode_barang LIKE ? OR nama_barang LIKE ? ORDER BY id_barang");
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelTabel.addRow(new Object[]{
                    rs.getInt("id_barang"),
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getString("kategori"),
                    "Rp " + String.format("%,.0f", rs.getDouble("harga_beli")),
                    "Rp " + String.format("%,.0f", rs.getDouble("harga_jual")),
                    rs.getInt("stok"),
                    rs.getString("satuan")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    private void hapusData() {
        if (tabel.getSelectedRow() < 0) { JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!"); return; }
        int id = (int) modelTabel.getValueAt(tabel.getSelectedRow(), 0);
        String nama = modelTabel.getValueAt(tabel.getSelectedRow(), 2).toString();
        int k = JOptionPane.showConfirmDialog(this, "Hapus barang: " + nama + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (k != JOptionPane.YES_OPTION) return;
        Connection conn = Koneksi.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM barang WHERE id_barang=?");
            ps.setInt(1, id); ps.executeUpdate(); ps.close();
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
            loadData("");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal hapus! Barang mungkin sudah digunakan di transaksi.");
        }
    }

    private JButton buatBtn(String label, Color warna) {
        JButton btn = new JButton(label);
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }
}