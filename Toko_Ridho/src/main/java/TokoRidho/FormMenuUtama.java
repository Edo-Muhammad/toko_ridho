package TokoRidho;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FormMenuUtama extends JFrame {

    public FormMenuUtama() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Menu Utama - Toko Ridho");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 500);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Tema.BG);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.PRIMARY);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel lblTitle = new JLabel("TOKO RIDHO - SISTEM PENJUALAN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblUser = new JLabel("Login: " + FormLogin.namaUserLogin + " [" + FormLogin.roleUserLogin.toUpperCase() + "]");
        lblUser.setFont(new Font("Arial", Font.PLAIN, 11));
        lblUser.setForeground(Color.WHITE);
        lblUser.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(lblTitle, BorderLayout.CENTER);
        header.add(lblUser, BorderLayout.SOUTH);

        // Menu
        JPanel menuPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        menuPanel.setBackground(Tema.BG);
        menuPanel.setBorder(new EmptyBorder(30, 40, 20, 40));

        JButton btnTampilBarang   = buatTombol("DATA BARANG",    Tema.ACCENT);
        JButton btnTampilUser     = buatTombol("DATA USER",      Tema.ACCENT);
        JButton btnTampilTransaksi= buatTombol("DATA TRANSAKSI", Tema.ACCENT);
        JButton btnTambahBarang   = buatTombol("TAMBAH BARANG",  Tema.SUKSES);
        JButton btnTambahUser     = buatTombol("TAMBAH USER",    Tema.SUKSES);
        JButton btnKeluar         = buatTombol("KELUAR",         Tema.BAHAYA);

        menuPanel.add(btnTampilBarang);
        menuPanel.add(btnTampilUser);
        menuPanel.add(btnTampilTransaksi);
        menuPanel.add(btnTambahBarang);
        menuPanel.add(btnTambahUser);
        menuPanel.add(btnKeluar);

        JLabel lblFooter = new JLabel("", SwingConstants.CENTER);
        lblFooter.setFont(new Font("Arial", Font.ITALIC, 11));
        lblFooter.setForeground(Color.GRAY);
        lblFooter.setBorder(new EmptyBorder(5, 0, 10, 0));

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(menuPanel, BorderLayout.CENTER);
        mainPanel.add(lblFooter, BorderLayout.SOUTH);
        add(mainPanel);

        // Events
        btnTampilBarang.addActionListener(e -> new TampilBarang().setVisible(true));
        btnTambahBarang.addActionListener(e -> new TambahBarang(this).setVisible(true));
        btnTampilUser.addActionListener(e -> {
            if ("admin".equals(FormLogin.roleUserLogin)) new TampilUser().setVisible(true);
            else JOptionPane.showMessageDialog(this, "Hanya admin yang bisa akses!", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
        });
        btnTambahUser.addActionListener(e -> {
            if ("admin".equals(FormLogin.roleUserLogin)) new TambahUser(this).setVisible(true);
            else JOptionPane.showMessageDialog(this, "Hanya admin yang bisa akses!", "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
        });
        btnTampilTransaksi.addActionListener(e -> new TampilTransaksi().setVisible(true));
        btnKeluar.addActionListener(e -> {
            int k = JOptionPane.showConfirmDialog(this, "Yakin ingin keluar?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (k == JOptionPane.YES_OPTION) { Koneksi.closeConnection(); System.exit(0); }
        });
    }

    private JButton buatTombol(String label, Color warna) {
        JButton btn = new JButton("<html><center><b>" + label + "</b></center></html>");
        btn.setBackground(warna);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        Color hover = warna.darker();
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(warna); }
        });
        return btn;
    }
}