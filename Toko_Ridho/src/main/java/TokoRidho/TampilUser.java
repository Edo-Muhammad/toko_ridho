package TokoRidho;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class TampilUser extends JFrame {

    private JTable tabel;
    private DefaultTableModel modelTabel;

    public TampilUser() {
        initComponents();
        loadData();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Data User - Toko Ridho");
        setSize(750, 470);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Tema.PRIMARY);
        headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        JLabel lblTitle = new JLabel("DATA USER");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        // Toolbar
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolPanel.setBackground(Color.WHITE);
        JButton btnTambah = buatBtn("+ Tambah User", Tema.SUKSES);
        JButton btnEdit   = buatBtn("Edit", Tema.EDIT);
        JButton btnHapus  = buatBtn("Hapus", Tema.BAHAYA);
        JButton btnRefresh= buatBtn("Refresh", Tema.NETRAL);
        toolPanel.add(btnTambah);
        toolPanel.add(btnEdit);
        toolPanel.add(btnHapus);
        toolPanel.add(btnRefresh);

        // Tabel
        String[] kolom = {"ID", "Username", "Nama Lengkap", "Role", "Dibuat"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabel = new JTable(modelTabel);
        tabel.setRowHeight(26);
        tabel.getColumnModel().getColumn(0).setMaxWidth(40);
        tabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // ========== PERBAIKAN HEADER DENGAN RENDERER ==========
        JTableHeader header = tabel.getTableHeader();
        header.setOpaque(true); // tetap di-set, tapi tidak cukup

        // Buat renderer khusus untuk header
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
                // Tambahkan border agar lebih jelas
                label.setBorder(BorderFactory.createLineBorder(Tema.PRIMARY.darker(), 1));
                return label;
            }
        };

        // Terapkan renderer ke setiap kolom
        for (int i = 0; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        // =====================================================

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(toolPanel, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tengah, BorderLayout.CENTER);
        add(mainPanel);

        // Events
        btnTambah.addActionListener(e -> { new TambahUser(this).setVisible(true); });
        btnEdit.addActionListener(e -> {
            if (tabel.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(this, "Pilih data yang ingin diedit!");
                return;
            }
            int id = (int) modelTabel.getValueAt(tabel.getSelectedRow(), 0);
            new TambahUser(this, id).setVisible(true);
        });
        btnHapus.addActionListener(e -> hapusData());
        btnRefresh.addActionListener(e -> loadData());
    }

    public void loadData() {
        modelTabel.setRowCount(0);
        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM users ORDER BY id_user");
            while (rs.next()) {
                modelTabel.addRow(new Object[]{
                    rs.getInt("id_user"),
                    rs.getString("username"),
                    rs.getString("nama_lengkap"),
                    rs.getString("role"),
                    rs.getString("created_at")
                });
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void hapusData() {
        if (tabel.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!");
            return;
        }
        int id = (int) modelTabel.getValueAt(tabel.getSelectedRow(), 0);
        if (id == FormLogin.idUserLogin) {
            JOptionPane.showMessageDialog(this, "Tidak bisa menghapus akun sendiri!");
            return;
        }
        String nama = modelTabel.getValueAt(tabel.getSelectedRow(), 2).toString();
        int k = JOptionPane.showConfirmDialog(this, "Hapus user: " + nama + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (k != JOptionPane.YES_OPTION) return;
        Connection conn = Koneksi.getConnection();
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id_user=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close();
            JOptionPane.showMessageDialog(this, "User berhasil dihapus!");
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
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