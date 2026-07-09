package TokoRidho;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class TampilTransaksi extends JFrame {

    private JTable tabelTransaksi, tabelDetail;
    private DefaultTableModel modelTransaksi, modelDetail;
    private JLabel lblTotal;

    public TampilTransaksi() {
        initComponents();
        loadData();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Data Transaksi - Toko Ridho");
        setSize(950, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Tema.PRIMARY);
        headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        JLabel lblTitle = new JLabel("DATA TRANSAKSI PENJUALAN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        // Toolbar
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolPanel.setBackground(Color.WHITE);
        JButton btnTambah  = buatBtn("+ Transaksi Baru", Tema.SUKSES);
        JButton btnHapus   = buatBtn("Hapus", Tema.BAHAYA);
        JButton btnRefresh = buatBtn("Refresh", Tema.NETRAL);
        toolPanel.add(btnTambah); toolPanel.add(btnHapus); toolPanel.add(btnRefresh);

        // Split
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setDividerLocation(270);

        // ======== TABEL TRANSAKSI (atas) ========
        JPanel panelAtas = new JPanel(new BorderLayout(5, 5));
        panelAtas.setBackground(Color.WHITE);
        panelAtas.setBorder(BorderFactory.createTitledBorder("Daftar Transaksi  (klik untuk lihat detail)"));
        String[] kolT = {"ID", "No Transaksi", "Pembeli", "Kasir", "Total", "Bayar", "Kembalian", "Tanggal"};
        modelTransaksi = new DefaultTableModel(kolT, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelTransaksi = new JTable(modelTransaksi);
        tabelTransaksi.setRowHeight(25);
        tabelTransaksi.getColumnModel().getColumn(0).setMaxWidth(40);
        tabelTransaksi.setFont(new Font("Arial", Font.PLAIN, 11));

        // Header renderer untuk transaksi (ungu)
        JTableHeader headerTrans = tabelTransaksi.getTableHeader();
        headerTrans.setOpaque(true);
        DefaultTableCellRenderer rendererTrans = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(Tema.PRIMARY);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Arial", Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createLineBorder(Tema.PRIMARY.darker(), 1));
                return label;
            }
        };
        for (int i = 0; i < tabelTransaksi.getColumnCount(); i++) {
            tabelTransaksi.getColumnModel().getColumn(i).setHeaderRenderer(rendererTrans);
        }

        panelAtas.add(new JScrollPane(tabelTransaksi), BorderLayout.CENTER);

        // ======== TABEL DETAIL (bawah) ========
        JPanel panelBawah = new JPanel(new BorderLayout(5, 5));
        panelBawah.setBackground(Color.WHITE);
        panelBawah.setBorder(BorderFactory.createTitledBorder("Detail Item Transaksi"));
        String[] kolD = {"No", "Nama Barang", "Qty", "Harga Satuan", "Subtotal"};
        modelDetail = new DefaultTableModel(kolD, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelDetail = new JTable(modelDetail);
        tabelDetail.setRowHeight(25);
        tabelDetail.setFont(new Font("Arial", Font.PLAIN, 11));

        // Header renderer untuk detail (biru)
        JTableHeader headerDet = tabelDetail.getTableHeader();
        headerDet.setOpaque(true);
        DefaultTableCellRenderer rendererDet = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(Tema.ACCENT);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Arial", Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createLineBorder(Tema.ACCENT.darker(), 1));
                return label;
            }
        };
        for (int i = 0; i < tabelDetail.getColumnCount(); i++) {
            tabelDetail.getColumnModel().getColumn(i).setHeaderRenderer(rendererDet);
        }

        lblTotal = new JLabel("Total: Rp 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 13));
        lblTotal.setForeground(Tema.BAHAYA);
        lblTotal.setBorder(new EmptyBorder(5, 10, 5, 10));
        panelBawah.add(new JScrollPane(tabelDetail), BorderLayout.CENTER);
        panelBawah.add(lblTotal, BorderLayout.SOUTH);

        split.setTopComponent(panelAtas);
        split.setBottomComponent(panelBawah);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(toolPanel, BorderLayout.NORTH);
        tengah.add(split, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tengah, BorderLayout.CENTER);
        add(mainPanel);

        // Events
        tabelTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelTransaksi.getSelectedRow() >= 0) {
                int id = (int) modelTransaksi.getValueAt(tabelTransaksi.getSelectedRow(), 0);
                loadDetail(id);
            }
        });
        btnTambah.addActionListener(e -> new TambahTransaksi(this).setVisible(true));
        btnHapus.addActionListener(e -> hapusData());
        btnRefresh.addActionListener(e -> loadData());
    }

    public void loadData() {
        modelTransaksi.setRowCount(0);
        modelDetail.setRowCount(0);
        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            String sql = "SELECT t.*, u.nama_lengkap FROM transaksi t JOIN users u ON t.id_user=u.id_user ORDER BY t.tanggal DESC";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                modelTransaksi.addRow(new Object[]{
                    rs.getInt("id_transaksi"),
                    rs.getString("no_transaksi"),
                    rs.getString("nama_pembeli"),
                    rs.getString("nama_lengkap"),
                    "Rp " + String.format("%,.0f", rs.getDouble("total_harga")),
                    "Rp " + String.format("%,.0f", rs.getDouble("bayar")),
                    "Rp " + String.format("%,.0f", rs.getDouble("kembalian")),
                    rs.getString("tanggal")
                });
            }
            rs.close();
        } catch (SQLException e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
    }

    private void loadDetail(int idTransaksi) {
        modelDetail.setRowCount(0);
        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT b.nama_barang, td.qty, td.harga_satuan, td.subtotal " +
                "FROM transaksi_detail td JOIN barang b ON td.id_barang=b.id_barang WHERE td.id_transaksi=?");
            ps.setInt(1, idTransaksi);
            ResultSet rs = ps.executeQuery();
            int no = 1; double total = 0;
            while (rs.next()) {
                total += rs.getDouble("subtotal");
                modelDetail.addRow(new Object[]{
                    no++, rs.getString("nama_barang"), rs.getInt("qty"),
                    "Rp " + String.format("%,.0f", rs.getDouble("harga_satuan")),
                    "Rp " + String.format("%,.0f", rs.getDouble("subtotal"))
                });
            }
            lblTotal.setText("Total: Rp " + String.format("%,.0f", total));
            rs.close(); ps.close();
        } catch (SQLException e) {}
    }

    // ========== MODIFIKASI POIN D ==========
    // Hapus transaksi sekaligus kembalikan stok barang
    private void hapusData() {
        if (tabelTransaksi.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin dihapus!");
            return;
        }
        int id = (int) modelTransaksi.getValueAt(tabelTransaksi.getSelectedRow(), 0);
        String no = modelTransaksi.getValueAt(tabelTransaksi.getSelectedRow(), 1).toString();
        
        int k = JOptionPane.showConfirmDialog(this,
                "Hapus transaksi: " + no + "?\nStok barang akan dikembalikan secara otomatis.",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (k != JOptionPane.YES_OPTION) return;

        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            conn.setAutoCommit(false);

            // 1. Ambil semua detail transaksi yang akan dihapus
            PreparedStatement psSelect = conn.prepareStatement(
                "SELECT id_barang, qty FROM transaksi_detail WHERE id_transaksi = ?");
            psSelect.setInt(1, id);
            ResultSet rs = psSelect.executeQuery();

            // 2. Kembalikan stok untuk setiap barang
            while (rs.next()) {
                int idBarang = rs.getInt("id_barang");
                int qty = rs.getInt("qty");
                PreparedStatement psUpdateStok = conn.prepareStatement(
                    "UPDATE barang SET stok = stok + ? WHERE id_barang = ?");
                psUpdateStok.setInt(1, qty);
                psUpdateStok.setInt(2, idBarang);
                psUpdateStok.executeUpdate();
                psUpdateStok.close();
            }
            rs.close();
            psSelect.close();

            // 3. Hapus detail transaksi
            PreparedStatement ps1 = conn.prepareStatement("DELETE FROM transaksi_detail WHERE id_transaksi=?");
            ps1.setInt(1, id);
            ps1.executeUpdate();
            ps1.close();

            // 4. Hapus header transaksi
            PreparedStatement ps2 = conn.prepareStatement("DELETE FROM transaksi WHERE id_transaksi=?");
            ps2.setInt(1, id);
            ps2.executeUpdate();
            ps2.close();

            conn.commit();
            conn.setAutoCommit(true);

            JOptionPane.showMessageDialog(this, "Transaksi berhasil dihapus dan stok dikembalikan!");
            loadData();
            modelDetail.setRowCount(0);

        } catch (SQLException e) {
            try {
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                // ignore
            }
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