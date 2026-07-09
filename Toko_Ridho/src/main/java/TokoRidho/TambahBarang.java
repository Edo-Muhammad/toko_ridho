package TokoRidho;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TambahBarang extends JDialog {

    private JTextField txtKode, txtNama, txtKategori, txtHargaBeli, txtHargaJual, txtStok, txtSatuan;
    private JButton btnSimpan, btnBatal;
    private TampilBarang parentFrame;   // untuk refresh data jika dipanggil dari TampilBarang
    private int idEdit = -1;
    private boolean modeEdit = false;

    // Konstruktor untuk TAMBAH dari TampilBarang
    public TambahBarang(TampilBarang parent) {
        super((Frame) null, "Tambah Barang - Toko Ridho", true);
        this.parentFrame = parent;
        this.modeEdit = false;
        initComponents();
        setLocationRelativeTo(parent);
    }

    // Konstruktor untuk EDIT dari TampilBarang
    public TambahBarang(TampilBarang parent, int idBarang) {
        super((Frame) null, "Edit Barang - Toko Ridho", true);
        this.parentFrame = parent;
        this.idEdit = idBarang;
        this.modeEdit = true;
        initComponents();
        loadDataEdit(idBarang);
        setLocationRelativeTo(parent);
    }

    // 🔧 KONSTRUKTOR BARU untuk dipanggil dari FormMenuUtama
    public TambahBarang(FormMenuUtama parent) {
        super((Frame) null, "Tambah Barang - Toko Ridho", true);
        this.parentFrame = null;   // tidak ada parent TampilBarang
        this.modeEdit = false;
        initComponents();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setSize(420, 420);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        mainPanel.setBackground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(modeEdit ? Tema.EDIT : Tema.SUKSES);
        header.setBorder(new EmptyBorder(12, 15, 12, 15));
        JLabel lblTitle = new JLabel(modeEdit ? "EDIT DATA BARANG" : "TAMBAH DATA BARANG");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 5, 7, 5);

        txtKode       = addField(formPanel, gbc, "Kode Barang *", 0);
        txtNama       = addField(formPanel, gbc, "Nama Barang *", 1);
        txtKategori   = addField(formPanel, gbc, "Kategori", 2);
        txtHargaBeli  = addField(formPanel, gbc, "Harga Beli *", 3);
        txtHargaJual  = addField(formPanel, gbc, "Harga Jual *", 4);
        txtStok       = addField(formPanel, gbc, "Stok *", 5);
        txtSatuan     = addField(formPanel, gbc, "Satuan", 6);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnPanel.setBackground(Color.WHITE);

        btnSimpan = new JButton(modeEdit ? "UPDATE" : "SIMPAN");
        btnSimpan.setBackground(modeEdit ? Tema.EDIT : Tema.SUKSES);
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Arial", Font.BOLD, 13));
        btnSimpan.setPreferredSize(new Dimension(110, 36));
        btnSimpan.setFocusPainted(false);
        btnSimpan.setOpaque(true);
        btnSimpan.setBorderPainted(false);

        btnBatal = new JButton("BATAL");
        btnBatal.setFont(new Font("Arial", Font.BOLD, 13));
        btnBatal.setPreferredSize(new Dimension(110, 36));
        btnBatal.setFocusPainted(false);
        btnBatal.setOpaque(true);
        btnBatal.setBorderPainted(false);

        btnPanel.add(btnSimpan);
        btnPanel.add(btnBatal);
        formPanel.add(btnPanel, gbc);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);

        btnSimpan.addActionListener(e -> simpanData());
        btnBatal.addActionListener(e -> dispose());
    }

    private JTextField addField(JPanel panel, GridBagConstraints gbc, String label, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        JTextField tf = new JTextField(14);
        panel.add(tf, gbc);
        return tf;
    }

    private void loadDataEdit(int id) {
        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM barang WHERE id_barang=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtKode.setText(rs.getString("kode_barang"));
                txtNama.setText(rs.getString("nama_barang"));
                txtKategori.setText(rs.getString("kategori"));
                txtHargaBeli.setText(String.valueOf(rs.getDouble("harga_beli")));
                txtHargaJual.setText(String.valueOf(rs.getDouble("harga_jual")));
                txtStok.setText(String.valueOf(rs.getInt("stok")));
                txtSatuan.setText(rs.getString("satuan"));
            }
            rs.close(); ps.close();
        } catch (SQLException e) {}
    }

    private void simpanData() {
        if (txtKode.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode dan Nama Barang wajib diisi!"); return;
        }
        double hargaBeli, hargaJual; int stok;
        try {
            hargaBeli = Double.parseDouble(txtHargaBeli.getText().trim());
            hargaJual = Double.parseDouble(txtHargaJual.getText().trim());
            stok = Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!"); return;
        }

        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            if (modeEdit) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE barang SET kode_barang=?, nama_barang=?, kategori=?, harga_beli=?, harga_jual=?, stok=?, satuan=? WHERE id_barang=?");
                ps.setString(1, txtKode.getText().trim());
                ps.setString(2, txtNama.getText().trim());
                ps.setString(3, txtKategori.getText().trim());
                ps.setDouble(4, hargaBeli); ps.setDouble(5, hargaJual);
                ps.setInt(6, stok); ps.setString(7, txtSatuan.getText().trim());
                ps.setInt(8, idEdit);
                ps.executeUpdate(); ps.close();
                JOptionPane.showMessageDialog(this, "Data barang berhasil diupdate!");
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO barang (kode_barang, nama_barang, kategori, harga_beli, harga_jual, stok, satuan) VALUES (?,?,?,?,?,?,?)");
                ps.setString(1, txtKode.getText().trim());
                ps.setString(2, txtNama.getText().trim());
                ps.setString(3, txtKategori.getText().trim());
                ps.setDouble(4, hargaBeli); ps.setDouble(5, hargaJual);
                ps.setInt(6, stok); ps.setString(7, txtSatuan.getText().trim());
                ps.executeUpdate(); ps.close();
                JOptionPane.showMessageDialog(this, "Data barang berhasil disimpan!");
            }
            // Jika dipanggil dari TampilBarang, refresh tabel
            if (parentFrame != null) {
                parentFrame.loadData("");
            }
            dispose();
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Kode barang sudah ada!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}