package TokoRidho;

import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class TambahTransaksi extends JDialog {

    private JTextField txtNoPembelian, txtNamaPembeli, txtCariBarang, txtQty, txtBayar;
    private JLabel lblTotal, lblKembalian, lblHargaSatuan;
    private JTable tabelKeranjang, tabelBarang;
    private DefaultTableModel modelKeranjang, modelBarang;
    private JButton btnTambahItem, btnHapusItem, btnBayar, btnBatal;
    private double totalHarga = 0;
    private int idBarangDipilih = -1;
    private TampilTransaksi parentFrame;

    public TambahTransaksi(TampilTransaksi parent) {
        super((Frame) null, "Transaksi Baru - Toko Ridho", true);
        this.parentFrame = parent;
        initComponents();
        generateNoTransaksi();
        loadBarang("");
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setSize(1000, 650);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.SUKSES);
        header.setBorder(new EmptyBorder(10, 15, 10, 15));
        JLabel lblTitle = new JLabel("TRANSAKSI PENJUALAN BARU");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle, BorderLayout.WEST);

        // Info transaksi
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(new EmptyBorder(5, 0, 0, 0));
        infoPanel.add(new JLabel("No. Transaksi:"));
        txtNoPembelian = new JTextField(16);
        txtNoPembelian.setEditable(false);
        txtNoPembelian.setBackground(new Color(240, 240, 240));
        infoPanel.add(txtNoPembelian);
        infoPanel.add(new JLabel("   Nama Pembeli:"));
        txtNamaPembeli = new JTextField(16);
        infoPanel.add(txtNamaPembeli);
        JLabel lblTgl = new JLabel("   " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
        lblTgl.setFont(new Font("Arial", Font.BOLD, 11));
        infoPanel.add(lblTgl);

        // Split
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(400);

        // ====== PANEL KIRI ======
        JPanel panelKiri = new JPanel(new BorderLayout(5, 5));
        panelKiri.setBorder(BorderFactory.createTitledBorder("Pilih Barang"));
        panelKiri.setBackground(Color.WHITE);

        JPanel cariPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cariPanel.setBackground(Color.WHITE);
        cariPanel.add(new JLabel("Cari:"));
        txtCariBarang = new JTextField(18);
        cariPanel.add(txtCariBarang);

        String[] kolBarang = {"ID", "Kode", "Nama Barang", "Harga Jual", "Stok"};
        modelBarang = new DefaultTableModel(kolBarang, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelBarang = new JTable(modelBarang);
        tabelBarang.setRowHeight(24);
        tabelBarang.getColumnModel().getColumn(0).setMaxWidth(40);
        tabelBarang.setFont(new Font("Arial", Font.PLAIN, 11));

        // Header renderer untuk tabel barang (biru)
        JTableHeader headerBarang = tabelBarang.getTableHeader();
        headerBarang.setOpaque(true);
        DefaultTableCellRenderer rendererBarang = new DefaultTableCellRenderer() {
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
        for (int i = 0; i < tabelBarang.getColumnCount(); i++) {
            tabelBarang.getColumnModel().getColumn(i).setHeaderRenderer(rendererBarang);
        }

        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        qtyPanel.setBackground(Color.WHITE);
        qtyPanel.add(new JLabel("Harga:"));
        lblHargaSatuan = new JLabel("Rp 0");
        lblHargaSatuan.setForeground(Tema.SUKSES);
        lblHargaSatuan.setFont(new Font("Arial", Font.BOLD, 12));
        qtyPanel.add(lblHargaSatuan);
        qtyPanel.add(new JLabel("  Qty:"));
        txtQty = new JTextField("1", 5);
        qtyPanel.add(txtQty);
        btnTambahItem = new JButton("+ Tambah");
        btnTambahItem.setBackground(Tema.SUKSES);
        btnTambahItem.setForeground(Color.WHITE);
        btnTambahItem.setFocusPainted(false);
        btnTambahItem.setOpaque(true);
        btnTambahItem.setBorderPainted(false);
        qtyPanel.add(btnTambahItem);

        panelKiri.add(cariPanel, BorderLayout.NORTH);
        panelKiri.add(new JScrollPane(tabelBarang), BorderLayout.CENTER);
        panelKiri.add(qtyPanel, BorderLayout.SOUTH);

        // ====== PANEL KANAN ======
        JPanel panelKanan = new JPanel(new BorderLayout(5, 5));
        panelKanan.setBackground(Color.WHITE);

        JPanel panelKeranjang = new JPanel(new BorderLayout());
        panelKeranjang.setBorder(BorderFactory.createTitledBorder("Keranjang Belanja"));
        panelKeranjang.setBackground(Color.WHITE);

        String[] kolK = {"ID", "Nama Barang", "Qty", "Harga", "Subtotal"};
        modelKeranjang = new DefaultTableModel(kolK, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelKeranjang = new JTable(modelKeranjang);
        tabelKeranjang.setRowHeight(24);
        tabelKeranjang.getColumnModel().getColumn(0).setMaxWidth(0);
        tabelKeranjang.getColumnModel().getColumn(0).setMinWidth(0);
        tabelKeranjang.setFont(new Font("Arial", Font.PLAIN, 11));

        // Header renderer untuk keranjang (hijau)
        JTableHeader headerKeranjang = tabelKeranjang.getTableHeader();
        headerKeranjang.setOpaque(true);
        DefaultTableCellRenderer rendererKeranjang = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                label.setOpaque(true);
                label.setBackground(Tema.SUKSES);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Arial", Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createLineBorder(Tema.SUKSES.darker(), 1));
                return label;
            }
        };
        for (int i = 0; i < tabelKeranjang.getColumnCount(); i++) {
            tabelKeranjang.getColumnModel().getColumn(i).setHeaderRenderer(rendererKeranjang);
        }

        btnHapusItem = new JButton("Hapus Item");
        btnHapusItem.setBackground(Tema.BAHAYA);
        btnHapusItem.setForeground(Color.WHITE);
        btnHapusItem.setFocusPainted(false);
        btnHapusItem.setOpaque(true);
        btnHapusItem.setBorderPainted(false);
        panelKeranjang.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        panelKeranjang.add(btnHapusItem, BorderLayout.SOUTH);

        // Pembayaran
        JPanel panelBayar = new JPanel(new GridBagLayout());
        panelBayar.setBackground(Tema.BG);
        panelBayar.setBorder(BorderFactory.createTitledBorder("Pembayaran"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 10, 6, 10);

        gbc.gridx = 0; gbc.gridy = 0; panelBayar.add(new JLabel("TOTAL HARGA:"), gbc);
        gbc.gridx = 1;
        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotal.setForeground(Tema.BAHAYA);
        panelBayar.add(lblTotal, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panelBayar.add(new JLabel("Bayar:"), gbc);
        gbc.gridx = 1; txtBayar = new JTextField(12); panelBayar.add(txtBayar, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panelBayar.add(new JLabel("Kembalian:"), gbc);
        gbc.gridx = 1;
        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(new Font("Arial", Font.BOLD, 15));
        lblKembalian.setForeground(Tema.SUKSES);
        panelBayar.add(lblKembalian, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JPanel btnBayarPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnBayarPanel.setBackground(Tema.BG);
        btnBayar = new JButton("BAYAR SEKARANG");
        btnBayar.setBackground(Tema.PRIMARY);
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setFont(new Font("Arial", Font.BOLD, 14));
        btnBayar.setPreferredSize(new Dimension(180, 40));
        btnBayar.setFocusPainted(false);
        btnBayar.setOpaque(true);
        btnBayar.setBorderPainted(false);
        btnBatal = new JButton("BATAL");
        btnBatal.setFont(new Font("Arial", Font.BOLD, 13));
        btnBatal.setPreferredSize(new Dimension(90, 40));
        btnBatal.setFocusPainted(false);
        btnBatal.setOpaque(true);
        btnBatal.setBorderPainted(false);
        btnBayarPanel.add(btnBayar); btnBayarPanel.add(btnBatal);
        panelBayar.add(btnBayarPanel, gbc);

        panelKanan.add(panelKeranjang, BorderLayout.CENTER);
        panelKanan.add(panelBayar, BorderLayout.SOUTH);

        split.setLeftComponent(panelKiri);
        split.setRightComponent(panelKanan);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(infoPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(split, BorderLayout.CENTER);
        add(mainPanel);

        // Events
        txtCariBarang.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadBarang(txtCariBarang.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadBarang(txtCariBarang.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        tabelBarang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelBarang.getSelectedRow() >= 0) {
                idBarangDipilih = (int) modelBarang.getValueAt(tabelBarang.getSelectedRow(), 0);
                lblHargaSatuan.setText(modelBarang.getValueAt(tabelBarang.getSelectedRow(), 3).toString());
            }
        });
        txtBayar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { hitungKembalian(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { hitungKembalian(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {}
        });
        btnTambahItem.addActionListener(e -> tambahKeKeranjang());
        btnHapusItem.addActionListener(e -> hapusItemKeranjang());
        btnBayar.addActionListener(e -> prosesBayar());
        btnBatal.addActionListener(e -> {
            int k = JOptionPane.showConfirmDialog(this, "Batalkan transaksi?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (k == JOptionPane.YES_OPTION) dispose();
        });
    }

    private void generateNoTransaksi() {
        txtNoPembelian.setText("TRX" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()));
    }

    private void loadBarang(String keyword) {
        modelBarang.setRowCount(0);
        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM barang WHERE stok > 0 AND (kode_barang LIKE ? OR nama_barang LIKE ?) ORDER BY nama_barang");
            ps.setString(1, "%" + keyword + "%"); ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelBarang.addRow(new Object[]{
                    rs.getInt("id_barang"), rs.getString("kode_barang"), rs.getString("nama_barang"),
                    "Rp " + String.format("%,.0f", rs.getDouble("harga_jual")), rs.getInt("stok")
                });
            }
            rs.close(); ps.close();
        } catch (SQLException e) {}
    }

    private void tambahKeKeranjang() {
        if (idBarangDipilih < 0) { JOptionPane.showMessageDialog(this, "Pilih barang terlebih dahulu!"); return; }
        int qty;
        try { qty = Integer.parseInt(txtQty.getText().trim()); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Qty harus angka!"); return; }
        if (qty <= 0) { JOptionPane.showMessageDialog(this, "Qty harus lebih dari 0!"); return; }

        try {
            Connection conn = Koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM barang WHERE id_barang=?");
            ps.setInt(1, idBarangDipilih);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int stok = rs.getInt("stok");
                String nama = rs.getString("nama_barang");
                double harga = rs.getDouble("harga_jual");
                for (int i = 0; i < modelKeranjang.getRowCount(); i++) {
                    if ((int) modelKeranjang.getValueAt(i, 0) == idBarangDipilih) {
                        JOptionPane.showMessageDialog(this, "Barang sudah ada di keranjang!"); return;
                    }
                }
                if (qty > stok) { JOptionPane.showMessageDialog(this, "Stok tidak cukup! Stok: " + stok); return; }
                double subtotal = qty * harga;
                modelKeranjang.addRow(new Object[]{
                    idBarangDipilih, nama, qty,
                    "Rp " + String.format("%,.0f", harga),
                    "Rp " + String.format("%,.0f", subtotal)
                });
                totalHarga += subtotal;
                lblTotal.setText("Rp " + String.format("%,.0f", totalHarga));
                txtQty.setText("1");
                hitungKembalian();
            }
            rs.close(); ps.close();
        } catch (SQLException e) {}
    }

    private void hapusItemKeranjang() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0) { JOptionPane.showMessageDialog(this, "Pilih item yang akan dihapus!"); return; }
        String subtotalStr = modelKeranjang.getValueAt(baris, 4).toString().replace("Rp ", "").replace(",", "");
        totalHarga -= Double.parseDouble(subtotalStr);
        lblTotal.setText("Rp " + String.format("%,.0f", totalHarga));
        modelKeranjang.removeRow(baris);
        hitungKembalian();
    }

    private void hitungKembalian() {
        try {
            double bayar = Double.parseDouble(txtBayar.getText().trim().replace(",", ""));
            double kembalian = bayar - totalHarga;
            lblKembalian.setText("Rp " + String.format("%,.0f", kembalian));
            lblKembalian.setForeground(kembalian >= 0 ? Tema.SUKSES : Tema.BAHAYA);
        } catch (NumberFormatException e) { lblKembalian.setText("Rp 0"); }
    }

    private void prosesBayar() {
        if (modelKeranjang.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "Keranjang masih kosong!"); return; }
        double bayar;
        try { bayar = Double.parseDouble(txtBayar.getText().trim().replace(",", "")); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Masukkan jumlah bayar!"); return; }
        if (bayar < totalHarga) { JOptionPane.showMessageDialog(this, "Uang bayar kurang!"); return; }

        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            conn.setAutoCommit(false);
            PreparedStatement psT = conn.prepareStatement(
                "INSERT INTO transaksi (no_transaksi, id_user, nama_pembeli, total_harga, bayar, kembalian) VALUES (?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            psT.setString(1, txtNoPembelian.getText());
            psT.setInt(2, FormLogin.idUserLogin);
            psT.setString(3, txtNamaPembeli.getText().trim().isEmpty() ? "Umum" : txtNamaPembeli.getText().trim());
            psT.setDouble(4, totalHarga); psT.setDouble(5, bayar); psT.setDouble(6, bayar - totalHarga);
            psT.executeUpdate();
            ResultSet rsKey = psT.getGeneratedKeys();
            int idT = 0; if (rsKey.next()) idT = rsKey.getInt(1);

            for (int i = 0; i < modelKeranjang.getRowCount(); i++) {
                int idBrg = (int) modelKeranjang.getValueAt(i, 0);
                int qty = (int) modelKeranjang.getValueAt(i, 2);
                double harga = Double.parseDouble(modelKeranjang.getValueAt(i, 3).toString().replace("Rp ", "").replace(",", ""));
                double subtotal = Double.parseDouble(modelKeranjang.getValueAt(i, 4).toString().replace("Rp ", "").replace(",", ""));

                PreparedStatement psD = conn.prepareStatement(
                    "INSERT INTO transaksi_detail (id_transaksi, id_barang, qty, harga_satuan, subtotal) VALUES (?,?,?,?,?)");
                psD.setInt(1, idT); psD.setInt(2, idBrg); psD.setInt(3, qty);
                psD.setDouble(4, harga); psD.setDouble(5, subtotal);
                psD.executeUpdate(); psD.close();

                PreparedStatement psS = conn.prepareStatement("UPDATE barang SET stok=stok-? WHERE id_barang=?");
                psS.setInt(1, qty); psS.setInt(2, idBrg);
                psS.executeUpdate(); psS.close();
            }
            conn.commit(); conn.setAutoCommit(true);

            JOptionPane.showMessageDialog(this,
                "TRANSAKSI BERHASIL!\n\n" +
                "No: " + txtNoPembelian.getText() + "\n" +
                "Total  : Rp " + String.format("%,.0f", totalHarga) + "\n" +
                "Bayar  : Rp " + String.format("%,.0f", bayar) + "\n" +
                "Kembali: Rp " + String.format("%,.0f", bayar - totalHarga),
                "Sukses", JOptionPane.INFORMATION_MESSAGE);

            if (parentFrame != null) parentFrame.loadData();
            dispose();
        } catch (SQLException e) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) {}
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }
}