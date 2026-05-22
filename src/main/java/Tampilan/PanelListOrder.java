/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Tampilan;

/**
 *
 * @author ACER
 */
public class PanelListOrder extends javax.swing.JPanel {
    private java.sql.Connection conn;
    private javax.swing.table.DefaultTableModel model;
    /**
     * Creates new form Dashboard
     */
    public PanelListOrder() {
        initComponents();
        conn = Koneksi.Koneksi.getKoneksi();
        setupTable();
        loadJenis();
        loadMember();
        loadData();

        cbFilterStatus.addActionListener(e -> loadData());
        cbFilterWaktu.addActionListener(e -> loadData());
        btnSegarkan.addActionListener(e -> {
            clearField();
            loadData();
        });
        btnTambah.addActionListener(e -> tambahData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        cbMember.addActionListener(e -> pilihMember());
        tListOrder.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                pilihOrder();
            }
        });
    }
    
    private void setupTable() {
        model = new javax.swing.table.DefaultTableModel(
            new String[]{"ID Order", "Nama", "No. Telp", "Jenis", "Jumlah Kg", "Status", "Total", "Status Bayar", "Order Date"}, 0
        ) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tListOrder.setModel(model);
    }

    private void loadJenis() {
        cbJenis.removeAllItems();
        cbStatus.removeAllItems();
        cbJenis.addItem("Pilih Jenis");
        cbStatus.addItem("Antrian");
        cbStatus.addItem("Proses");
        cbStatus.addItem("Kemas");
        cbStatus.addItem("Selesai");
        try {
            java.sql.Statement st = conn.createStatement();
            java.sql.ResultSet rs = st.executeQuery("SELECT jenis FROM layanan");
            while (rs.next()) {
                cbJenis.addItem(rs.getString("jenis"));
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal load jenis: " + e.getMessage());
        }
    }

    private void loadMember() {
        cbMember.removeAllItems();
        cbMember.addItem("Belum Ada Member");
        try {
            java.sql.Statement st = conn.createStatement();
            java.sql.ResultSet rs = st.executeQuery("SELECT nama FROM pelanggan");
            while (rs.next()) {
                cbMember.addItem(rs.getString("nama"));
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal load member: " + e.getMessage());
        }
    }

    private void pilihMember() {
        String selected = cbMember.getSelectedItem().toString();
        if (selected.equals("Belum Ada Member")) {
            tfNama.setText("");
            tfTelp.setText("");
            return;
        }
        try {
            String sql = "SELECT * FROM pelanggan WHERE nama=?";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, selected);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                tfNama.setText(rs.getString("nama"));
                tfTelp.setText(rs.getString("no_telp"));
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal load member: " + e.getMessage());
        }
    }

    private void loadData() {
        if (model == null) setupTable();
        model.setRowCount(0);
        try {
            String filterStatus = cbFilterStatus.getSelectedItem().toString();
            String filterWaktu = cbFilterWaktu.getSelectedItem().toString();
            
            String sql = "SELECT * FROM orders WHERE 1=1";
            if (!filterStatus.equals("Semua")) {
                sql += " AND status='" + filterStatus + "'";
            }
            if (filterWaktu.equals("Hari Ini")) {
                sql += " AND order_date=CURDATE()";
            } else if (filterWaktu.equals("Bulan Ini")) {
                sql += " AND MONTH(order_date)=MONTH(CURDATE()) AND YEAR(order_date)=YEAR(CURDATE())";
            } else if (filterWaktu.equals("Tahun Ini")) {
                sql += " AND YEAR(order_date)=YEAR(CURDATE())";
            }

            java.sql.Statement st = conn.createStatement();
            java.sql.ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_order"),
                    rs.getString("nama"),
                    rs.getString("no_telp"),
                    rs.getString("jenis"),
                    rs.getDouble("jumlah_kg"),
                    rs.getString("status"),
                    rs.getLong("total"),
                    rs.getString("status_bayar"),
                    rs.getDate("order_date")
                });
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal load data: " + e.getMessage());
        }
    }

    private String generateId(String jenis) {
        String prefix;
        if (jenis.toLowerCase().contains("express")) prefix = "Exp";
        else if (jenis.toLowerCase().contains("setrika")) prefix = "Set";
        else prefix = "Ker";

        try {
            String sql = "SELECT COUNT(*) FROM orders WHERE id_order LIKE ?";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, prefix + "%");
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1) + 1;
                return String.format("%s-%04d", prefix, count);
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal generate ID: " + e.getMessage());
        }
        return prefix + "-0001";
    }

    private long hitungTotal(String jenis, double kg) {
        try {
            String sql = "SELECT harga FROM layanan WHERE jenis=?";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, jenis);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return (long)(rs.getLong("harga") * kg);
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal hitung total: " + e.getMessage());
        }
        return 0;
    }

    private void tambahData() {
        String nama = tfNama.getText();
        String telp = tfTelp.getText();
        String jenis = cbJenis.getSelectedItem().toString();
        String kg = tfJumKG.getText();
        String status = cbStatus.getSelectedItem().toString();

        if (nama.isEmpty() || telp.isEmpty() || jenis.equals("Pilih Jenis") || kg.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Semua field harus diisi!");
            return;
        }

        try {
            double jumlahKg = Double.parseDouble(kg);
            long total = hitungTotal(jenis, jumlahKg);
            String idOrder = generateId(jenis);

            String sql = "INSERT INTO orders (id_order, nama, no_telp, jenis, jumlah_kg, status, total, status_bayar, order_date) VALUES (?,?,?,?,?,?,?,?,?)";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idOrder);
            ps.setString(2, nama);
            ps.setString(3, telp);
            ps.setString(4, jenis);
            ps.setDouble(5, jumlahKg);
            ps.setString(6, status);
            ps.setLong(7, total);
            ps.setString(8, "Belum Lunas");
            ps.setDate(9, java.sql.Date.valueOf(java.time.LocalDate.now()));
            ps.executeUpdate();

        // Update statistik layanan
            String sqlLayanan = "UPDATE layanan SET penggunaan=penggunaan+1, total_pendapatan=total_pendapatan+? WHERE jenis=?";
            java.sql.PreparedStatement psLayanan = conn.prepareStatement(sqlLayanan);
            psLayanan.setLong(1, total);
            psLayanan.setString(2, jenis);
            psLayanan.executeUpdate();

        // Update total loundry pelanggan kalau member
            if (!cbMember.getSelectedItem().toString().equals("Belum Ada Member")) {
                String sqlPelanggan = "UPDATE pelanggan SET total_loundry=total_loundry+? WHERE nama=?";
                java.sql.PreparedStatement psPelanggan = conn.prepareStatement(sqlPelanggan);
                psPelanggan.setLong(1, total);
                psPelanggan.setString(2, nama);
                psPelanggan.executeUpdate();
            }
        
            javax.swing.JOptionPane.showMessageDialog(this, "Order berhasil ditambah! Total: Rp" + total);
            clearField();
            loadData();
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal tambah: " + e.getMessage());
        }
    }

    private void ubahData() {
        int row = tListOrder.getSelectedRow();
        if (row == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih order yang ingin diubah!");
            return;
        }

        String idOrder = model.getValueAt(row, 0).toString();
        String status = cbStatus.getSelectedItem().toString();
        String statusBayar = status.equals("Selesai") ? "Lunas" : "Belum Lunas";

        try {
            String sql = "UPDATE orders SET status=?, status_bayar=? WHERE id_order=?";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, statusBayar);
            ps.setString(3, idOrder);
            ps.executeUpdate();
            javax.swing.JOptionPane.showMessageDialog(this, "Order berhasil diubah!");
            clearField();
            loadData();
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal ubah: " + e.getMessage());
        }
    }

    private void hapusData() {
        int row = tListOrder.getSelectedRow();
        if (row == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih order yang ingin dihapus!");
            return;
        }

        String idOrder = model.getValueAt(row, 0).toString();
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus order ini?");
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM orders WHERE id_order=?";
                java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, idOrder);
                ps.executeUpdate();
                javax.swing.JOptionPane.showMessageDialog(this, "Order berhasil dihapus!");
                clearField();
                loadData();
            } catch (java.sql.SQLException e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage());
            }
        }
    }

    private void pilihOrder() {
        int row = tListOrder.getSelectedRow();
        if (row != -1) {
            tfNama.setText(model.getValueAt(row, 1).toString());
            tfTelp.setText(model.getValueAt(row, 2).toString());
            cbJenis.setSelectedItem(model.getValueAt(row, 3).toString());
            tfJumKG.setText(model.getValueAt(row, 4).toString());
            cbStatus.setSelectedItem(model.getValueAt(row, 5).toString());
        }
    }

    private void clearField() {
        loadMember();
        loadData();
        loadJenis();
        tfNama.setText("");
        tfTelp.setText("");
        tfJumKG.setText("");
        cbJenis.setSelectedIndex(0);
        cbStatus.setSelectedIndex(0);
        cbMember.setSelectedIndex(0);
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();
        jLabel20 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tListOrder = new javax.swing.JTable();
        btnTambah = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnSegarkan = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        cbFilterStatus = new javax.swing.JComboBox<>();
        cbFilterWaktu = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        tfNama = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        tfTelp = new javax.swing.JTextField();
        tfJumKG = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        cbJenis = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cbStatus = new javax.swing.JComboBox<>();
        cbMember = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();

        jMenu1.setText("File");
        jMenuBar1.add(jMenu1);

        jMenu2.setText("Edit");
        jMenuBar1.add(jMenu2);

        setMaximumSize(new java.awt.Dimension(1104, 720));
        setMinimumSize(new java.awt.Dimension(1104, 720));
        setPreferredSize(new java.awt.Dimension(1104, 720));

        jLabel20.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jLabel20.setText("Order List");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        tListOrder.setBackground(new java.awt.Color(15, 40, 84));
        tListOrder.setForeground(new java.awt.Color(255, 255, 255));
        tListOrder.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"Exp-0001", "Alfa", "0812345678", "Cuci Express", "4", "Proses",  new Float(40000.0), "Lunas", null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Order", "Nama", "No. Telp", "Jenis", "Jumlah Kg", "Status", "Total", "Status Bayar", "Order Date"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Float.class, java.lang.Object.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tListOrder.setToolTipText("");
        jScrollPane1.setViewportView(tListOrder);

        btnTambah.setBackground(new java.awt.Color(15, 40, 84));
        btnTambah.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah");

        btnUbah.setBackground(new java.awt.Color(15, 40, 84));
        btnUbah.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnUbah.setForeground(new java.awt.Color(255, 255, 255));
        btnUbah.setText("Ubah");

        btnHapus.setBackground(new java.awt.Color(15, 40, 84));
        btnHapus.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("Hapus");

        btnSegarkan.setBackground(new java.awt.Color(15, 40, 84));
        btnSegarkan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSegarkan.setForeground(new java.awt.Color(255, 255, 255));
        btnSegarkan.setText("Segarkan");

        jLabel1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel1.setText("Filter");

        cbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Antrian", "Proses", "Kemas", "Selesai", "Semua" }));
        cbFilterStatus.setSelectedIndex(4);

        cbFilterWaktu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hari Ini", "Bulan Ini", "Tahun Ini", "Semua" }));

        jLabel2.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel2.setText("Form Pelanggan");

        tfNama.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tfNama.addActionListener(this::tfNamaActionPerformed);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Nama");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("No. Telp");

        tfTelp.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tfTelp.addActionListener(this::tfTelpActionPerformed);

        tfJumKG.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tfJumKG.addActionListener(this::tfJumKGActionPerformed);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Jumlah Kg");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("Jenis Loundry");

        cbJenis.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbJenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Cuci Kering", "Cuci Setrika", "Cuci Express", " " }));
        cbJenis.setSelectedIndex(3);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Status Order");

        cbStatus.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Antrian", "Proses", "Kemas", "Selesai", " " }));
        cbStatus.setSelectedIndex(4);
        cbStatus.addActionListener(this::cbStatusActionPerformed);

        cbMember.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cbMember.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Belum Ada Member", " " }));
        cbMember.addActionListener(this::cbMemberActionPerformed);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Data Dari Pelanggan");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tfNama)
                            .addComponent(tfTelp)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel4)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cbFilterWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(cbJenis, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel5)
                                    .addComponent(tfJumKG, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7)
                                    .addComponent(cbStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addComponent(cbMember, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addGap(648, 648, 648)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btnHapus, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnUbah, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnTambah, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnSegarkan, javax.swing.GroupLayout.DEFAULT_SIZE, 278, Short.MAX_VALUE))
                        .addGap(10, 10, 10)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbFilterWaktu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbMember, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(tfNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4))
                    .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(tfTelp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbJenis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(tfJumKG, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(cbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addGap(28, 28, 28))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnSegarkan, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(102, Short.MAX_VALUE))
        );

        jScrollPane2.setViewportView(jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 914, Short.MAX_VALUE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 1092, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 676, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void tfNamaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfNamaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfNamaActionPerformed

    private void tfTelpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfTelpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfTelpActionPerformed

    private void tfJumKGActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfJumKGActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfJumKGActionPerformed

    private void cbMemberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbMemberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbMemberActionPerformed

    private void cbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbStatusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSegarkan;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cbFilterStatus;
    private javax.swing.JComboBox<String> cbFilterWaktu;
    private javax.swing.JComboBox<String> cbJenis;
    private javax.swing.JComboBox<String> cbMember;
    private javax.swing.JComboBox<String> cbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tListOrder;
    private javax.swing.JTextField tfJumKG;
    private javax.swing.JTextField tfNama;
    private javax.swing.JTextField tfTelp;
    // End of variables declaration//GEN-END:variables
}
