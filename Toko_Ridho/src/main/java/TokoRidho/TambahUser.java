package TokoRidho;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TambahUser extends JDialog {

    private JTextField txtUsername, txtNamaLengkap;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton btnSimpan, btnBatal;
    private TampilUser parentFrame;
    private int idEdit = -1;
    private boolean modeEdit = false;

    public TambahUser(TampilUser parent) {
        super((Frame) null, "Tambah User - Toko Ridho", true);
        this.parentFrame = parent;
        this.modeEdit = false;
        initComponents();
        setLocationRelativeTo(parent);
    }

    public TambahUser(TampilUser parent, int idUser) {
        super((Frame) null, "Edit User - Toko Ridho", true);
        this.parentFrame = parent;
        this.idEdit = idUser;
        this.modeEdit = true;
        initComponents();
        loadDataEdit(idUser);
        setLocationRelativeTo(parent);
    }

    public TambahUser(FormMenuUtama parent) {
        super((Frame) null, "Tambah User - Toko Ridho", true);
        this.parentFrame = null;
        this.modeEdit = false;
        initComponents();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setSize(400, 350);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(modeEdit ? Tema.EDIT : Tema.SUKSES);
        header.setBorder(new EmptyBorder(12, 15, 12, 15));
        JLabel lblTitle = new JLabel(modeEdit ? "EDIT DATA USER" : "TAMBAH DATA USER");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 25, 15, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Username *:"), gbc);
        gbc.gridx = 1; txtUsername = new JTextField(14); formPanel.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Password *:"), gbc);
        gbc.gridx = 1; txtPassword = new JPasswordField(14);
        if (modeEdit) txtPassword.setToolTipText("Kosongkan jika tidak ingin mengubah password");
        formPanel.add(txtPassword, gbc);

        if (modeEdit) {
            gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
            JLabel lblInfo = new JLabel("* Kosongkan password jika tidak diubah");
            lblInfo.setFont(new Font("Arial", Font.ITALIC, 10));
            lblInfo.setForeground(Color.GRAY);
            formPanel.add(lblInfo, gbc);
            gbc.gridwidth = 1;
        }

        int row = modeEdit ? 3 : 2;
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        gbc.gridx = 1; txtNamaLengkap = new JTextField(14); formPanel.add(txtNamaLengkap, gbc);

        gbc.gridx = 0; gbc.gridy = row + 1; formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; cmbRole = new JComboBox<>(new String[]{"kasir", "admin"}); formPanel.add(cmbRole, gbc);

        gbc.gridx = 0; gbc.gridy = row + 2; gbc.gridwidth = 2;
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

        btnPanel.add(btnSimpan); btnPanel.add(btnBatal);
        formPanel.add(btnPanel, gbc);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);

        btnSimpan.addActionListener(e -> simpanData());
        btnBatal.addActionListener(e -> dispose());
    }

    private void loadDataEdit(int id) {
        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE id_user=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                txtUsername.setText(rs.getString("username"));
                txtNamaLengkap.setText(rs.getString("nama_lengkap"));
                cmbRole.setSelectedItem(rs.getString("role"));
            }
            rs.close(); ps.close();
        } catch (SQLException e) {}
    }

    private void simpanData() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty()) { JOptionPane.showMessageDialog(this, "Username wajib diisi!"); return; }
        if (!modeEdit && password.isEmpty()) { JOptionPane.showMessageDialog(this, "Password wajib diisi!"); return; }

        Connection conn = Koneksi.getConnection();
        if (conn == null) return;
        try {
            if (modeEdit) {
                String sql = password.isEmpty()
                    ? "UPDATE users SET username=?, nama_lengkap=?, role=? WHERE id_user=?"
                    : "UPDATE users SET username=?, nama_lengkap=?, role=?, password=? WHERE id_user=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, txtNamaLengkap.getText().trim());
                ps.setString(3, cmbRole.getSelectedItem().toString());
            if (!password.isEmpty()) {
                ps.setString(4, Utils.hashPassword(password));   // ← hash sebelum update
                ps.setInt(5, idEdit);
            } else {
                ps.setInt(4, idEdit);
            }       
                ps.executeUpdate(); ps.close();
                JOptionPane.showMessageDialog(this, "Data user berhasil diupdate!");
            } else {
                PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, nama_lengkap, role) VALUES (?,?,?,?)");
                ps.setString(1, username);
                ps.setString(2, Utils.hashPassword(password));   // ← hash sebelum disimpan
                ps.setString(3, txtNamaLengkap.getText().trim());
                ps.setString(4, cmbRole.getSelectedItem().toString());
                ps.executeUpdate(); ps.close();
                JOptionPane.showMessageDialog(this, "User berhasil ditambahkan!");
            }
            if (parentFrame != null) parentFrame.loadData();
            dispose();
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Username sudah digunakan!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}