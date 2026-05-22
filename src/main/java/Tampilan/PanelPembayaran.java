/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Tampilan;

/**
 *
 * @author ACER
 */
public class PanelPembayaran extends javax.swing.JPanel {
private java.sql.Connection conn;
private javax.swing.table.DefaultTableModel model;
private String selectedOrderId = null;
private long subtotal = 0;
private long diskon = 0;
private long total = 0;
private String metodeBayar = null;
    /**
     * Creates new form Pembayaran
     */
    public PanelPembayaran() {
        initComponents();
        conn = Koneksi.Koneksi.getKoneksi();
        setupTable();
        loadData();

        btnSegarkan.addActionListener(e -> loadData());
        btnOrderList.addActionListener(e -> {
            // Pindah ke panel Order List
            java.awt.Container parent = getParent();
            if (parent != null) {
                java.awt.CardLayout cl = (java.awt.CardLayout) parent.getLayout();
                cl.show(parent, "listorder");
            }
        });
        btnSelect.addActionListener(e -> pilihOrder());
        btnResetProfil.addActionListener(e -> resetProfil());
        btnKonfir.addActionListener(e -> konfirmasiPembayaran());
        btnCancel.addActionListener(e -> resetRingkasan());

        checkTunai.addActionListener(e -> {
            if (checkTunai.isSelected()) {
                checkTransfer.setSelected(false);
                metodeBayar = "Tunai";
            }
        });
        checkTransfer.addActionListener(e -> {
            if (checkTransfer.isSelected()) {
                checkTunai.setSelected(false);
                metodeBayar = "Transfer";
            }
        });

        tOrder.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                pilihBaris();
            }
        });
    }
    
    private void setupTable() {
        model = new javax.swing.table.DefaultTableModel(
            new String[]{"ID Order", "Nama", "Total", "Status Pembayaran"}, 0
        ) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tOrder.setModel(model);
    }

    private void loadData() {
        if (model == null) setupTable();
        model.setRowCount(0);
        try {
            String sql = "SELECT id_order, nama, total, status_bayar FROM orders WHERE status_bayar='Belum Lunas'";
            java.sql.Statement st = conn.createStatement();
            java.sql.ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_order"),
                    rs.getString("nama"),
                    rs.getLong("total"),
                    rs.getString("status_bayar")
                });
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal load data: " + e.getMessage());
        }
    }

    private void pilihBaris() {
        int row = tOrder.getSelectedRow();
        if (row != -1) {
            String idOrder = model.getValueAt(row, 0).toString();
            String nama = model.getValueAt(row, 1).toString();
            long totalOrder = Long.parseLong(model.getValueAt(row, 2).toString());
            String status = model.getValueAt(row, 3).toString();

            lProfilOrder.setText("Profil Order " + idOrder);
            lNamaCust.setText("Nama : " + nama);

            // Ambil no telp dari database
            try {
                String sql = "SELECT no_telp FROM orders WHERE id_order=?";
                java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, idOrder);
                java.sql.ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    lCustNumber.setText("No Telp. : " + rs.getString("no_telp"));
                }
            } catch (java.sql.SQLException e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }

            lSubtotalP.setText("Total : Rp " + String.format("%,d", totalOrder));
            lStatusBayar.setText("Status : " + status);
        }
    }

    private void pilihOrder() {
        int row = tOrder.getSelectedRow();
        if (row == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih order dulu dari tabel!");
            return;
        }

        selectedOrderId = model.getValueAt(row, 0).toString();
        String nama = model.getValueAt(row, 1).toString();
        subtotal = Long.parseLong(model.getValueAt(row, 2).toString());

        // Hitung diskon
        diskon = subtotal > 100000 ? 10000 : 0;
        total = subtotal - diskon;

        // Update ringkasan
        lCurrentOrder.setText("Order Saat Ini  :  " + selectedOrderId + " - " + nama);
        lSubtotalR.setText("Rp " + String.format("%,d", subtotal));
        lDiskonR.setText("- Rp " + String.format("%,d", diskon));
        lTotalPembayaran.setText("Rp " + String.format("%,d", total));
        lTotalFormatHuruf.setText(terbilang(total));
        lStatusPembayaranR.setText("Status Pembayaran  :  Belum Di Bayar");
    }

    private void resetProfil() {
        lProfilOrder.setText("Profil Order");
        lNamaCust.setText("Nama : ");
        lCustNumber.setText("No Telp. : ");
        lSubtotalP.setText("Total : ");
        lStatusBayar.setText("Status : ");
        tOrder.clearSelection();
    }

    private void resetRingkasan() {
        selectedOrderId = null;
        subtotal = 0;
        diskon = 0;
        total = 0;
        metodeBayar = null;
        checkTunai.setSelected(false);
        checkTransfer.setSelected(false);
        lCurrentOrder.setText("Order Saat Ini  :  Belum Pilih Order ID");
        lSubtotalR.setText("Rp 0,00");
        lDiskonR.setText("- Rp 0,00");
        lTotalPembayaran.setText("Rp 0,00");
        lTotalFormatHuruf.setText("Terbilang Nol Rupiah");
        lStatusPembayaranR.setText("Status Pembayaran  :  Belum Di Bayar");
    }

    private void konfirmasiPembayaran() {
        if (selectedOrderId == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih order dulu!");
            return;
        }
        if (metodeBayar == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih metode pembayaran dulu!");
            return;
        }

        int confirm = javax.swing.JOptionPane.showConfirmDialog(this,
            "Konfirmasi pembayaran " + selectedOrderId + "?\nTotal: Rp " + String.format("%,d", total) + "\nMetode: " + metodeBayar);

        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try {
                String sql = "UPDATE orders SET status_bayar='Lunas', metode_bayar=? WHERE id_order=?";
                java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, metodeBayar);
                ps.setString(2, selectedOrderId);
                ps.executeUpdate();

                lStatusPembayaranR.setText("Status Pembayaran  :  Lunas");
                cetakStruk();
                javax.swing.JOptionPane.showMessageDialog(this, "Pembayaran berhasil dikonfirmasi!");
                resetRingkasan();
                loadData();
            } catch (java.sql.SQLException e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Gagal konfirmasi: " + e.getMessage());
            }
        }
    }

    private void cetakStruk() {
        try {
            // Ambil data order dari database
            String nama = "", noTelp = "", jenis = "";
            double jumlahKg = 0;
            java.sql.Date orderDate = null;

            String sql = "SELECT * FROM orders WHERE id_order=?";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, selectedOrderId);
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nama = rs.getString("nama");
                noTelp = rs.getString("no_telp");
                jenis = rs.getString("jenis");
                jumlahKg = rs.getDouble("jumlah_kg");
                orderDate = rs.getDate("order_date");
            }

            // Setup PDF ukuran struk (80mm = 226.77 pt)
            float struklebar = 226.77f;
            com.itextpdf.text.Rectangle ukuranStruk = new com.itextpdf.text.Rectangle(struklebar, 600);
            com.itextpdf.text.Document doc = new com.itextpdf.text.Document(ukuranStruk, 10, 10, 15, 15);

            new java.io.File("C:\\Users\\ACER\\Downloads\\OutputProjek").mkdirs();
            String path = "C:\\Users\\ACER\\Downloads\\OutputProjek\\Struk_" + selectedOrderId + "_" + java.time.LocalDate.now() + ".pdf";
            com.itextpdf.text.pdf.PdfWriter.getInstance(doc, new java.io.FileOutputStream(path));
            doc.open();

            // Font
            com.itextpdf.text.Font fontJudul = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 11, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontSub = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font fontNormal = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7);
            com.itextpdf.text.Font fontKecil = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 6);

            // ===== HEADER =====
            com.itextpdf.text.Paragraph judul = new com.itextpdf.text.Paragraph("iWash Loundry", fontJudul);
            judul.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            doc.add(judul);

            com.itextpdf.text.Paragraph alamat = new com.itextpdf.text.Paragraph(
                "Jl. Masjid Al-Farouq, Kukusan, Kec. Beji\nKota Depok, Jawa Barat 16425", fontKecil);
            alamat.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            doc.add(alamat);

            doc.add(new com.itextpdf.text.Paragraph(" "));

            // Garis pemisah
            com.itextpdf.text.pdf.draw.LineSeparator garis = new com.itextpdf.text.pdf.draw.LineSeparator();
            doc.add(new com.itextpdf.text.Chunk(garis));
            doc.add(new com.itextpdf.text.Paragraph(" "));

            // ===== ISI STRUK =====
            // Tanggal & ID
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            String tanggalStr = orderDate != null ? orderDate.toLocalDate().format(fmt) : java.time.LocalDate.now().format(fmt);

            addBaris(doc, "ID Order", selectedOrderId, fontNormal);
            addBaris(doc, "Tanggal", tanggalStr, fontNormal);

            addBaris(doc, "Nama", nama, fontNormal);
            addBaris(doc, "No. Telp", noTelp, fontNormal);

            doc.add(new com.itextpdf.text.Chunk(garis));
            doc.add(new com.itextpdf.text.Paragraph(" "));

            addBaris(doc, "Jenis Layanan", jenis, fontNormal);
            addBaris(doc, "Jumlah Kg", String.format("%.1f Kg", jumlahKg), fontNormal);
            addBaris(doc, "Subtotal", "Rp " + String.format("%,d", subtotal), fontNormal);
            addBaris(doc, "Diskon", "- Rp " + String.format("%,d", diskon), fontNormal);
            addBaris(doc, "Total", "Rp " + String.format("%,d", total), fontNormal);            
            addBaris(doc, "Metode Bayar", metodeBayar, fontNormal);

            doc.add(new com.itextpdf.text.Chunk(garis));
            doc.add(new com.itextpdf.text.Paragraph(" "));

            // ===== PENUTUP =====
            com.itextpdf.text.Paragraph penutup = new com.itextpdf.text.Paragraph(
                "Terima kasih atas kepercayaan Anda.\nKepuasan pelanggan adalah prioritas utama kami.\nKami berharap dapat melayani Anda kembali.", fontKecil);
            penutup.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            doc.add(penutup);

            doc.close();
            java.awt.Desktop.getDesktop().open(new java.io.File(path));

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal cetak struk: " + e.getMessage());
        }
    }

    private void addBaris(com.itextpdf.text.Document doc, String label, String value,
            com.itextpdf.text.Font font) throws com.itextpdf.text.DocumentException {
        com.itextpdf.text.pdf.PdfPTable t = new com.itextpdf.text.pdf.PdfPTable(2);
        t.setWidthPercentage(100);
        t.setWidths(new float[]{2, 3});

        com.itextpdf.text.pdf.PdfPCell cLabel = new com.itextpdf.text.pdf.PdfPCell(
            new com.itextpdf.text.Phrase(label, font));
        cLabel.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
        cLabel.setPadding(2);

        com.itextpdf.text.pdf.PdfPCell cValue = new com.itextpdf.text.pdf.PdfPCell(
            new com.itextpdf.text.Phrase(": " + value, font));
        cValue.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
        cValue.setPadding(2);

        t.addCell(cLabel);
        t.addCell(cValue);
        doc.add(t);
    }

    private String terbilang(long angka) {
        if (angka == 0) return "Terbilang Nol Rupiah";
        String[] satuan = {"", "Satu", "Dua", "Tiga", "Empat", "Lima", "Enam", "Tujuh", "Delapan", "Sembilan",
            "Sepuluh", "Sebelas", "Dua Belas", "Tiga Belas", "Empat Belas", "Lima Belas",
            "Enam Belas", "Tujuh Belas", "Delapan Belas", "Sembilan Belas"};
        String[] puluhan = {"", "", "Dua Puluh", "Tiga Puluh", "Empat Puluh", "Lima Puluh",
            "Enam Puluh", "Tujuh Puluh", "Delapan Puluh", "Sembilan Puluh"};

        String hasil = "";
        if (angka >= 1000000) {
            hasil += satuan[(int)(angka / 1000000)] + " Juta ";
            angka %= 1000000;
        }
        if (angka >= 100000) {
            hasil += satuan[(int)(angka / 100000)] + " Ratus ";
            angka %= 100000;
        }
        if (angka >= 10000) {
            if (angka >= 10000 && angka < 20000) {
                hasil += satuan[(int)(angka / 1000)] + " Ribu ";
                angka %= 1000;
            } else {
                hasil += puluhan[(int)(angka / 10000)] + " ";
                angka %= 10000;
                if (angka >= 1000) {
                    hasil += satuan[(int)(angka / 1000)] + " Ribu ";
                    angka %= 1000;
                }
            }
        } else if (angka >= 1000) {
            hasil += satuan[(int)(angka / 1000)] + " Ribu ";
            angka %= 1000;
        }
        if (angka >= 100) {
            hasil += satuan[(int)(angka / 100)] + " Ratus ";
            angka %= 100;
        }
        if (angka >= 20) {
            hasil += puluhan[(int)(angka / 10)] + " ";
            angka %= 10;
        }
        if (angka > 0) {
            hasil += satuan[(int)angka] + " ";
        }

        return "Terbilang " + hasil.trim() + " Rupiah";
    }

    @Override
    public void addNotify() {
        super.addNotify();
        loadData();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jToolBar1 = new javax.swing.JToolBar();
        pRingkasanPembayaran = new javax.swing.JPanel();
        JudulPanelRingkasan = new javax.swing.JLabel();
        labelSubtotal = new javax.swing.JLabel();
        labelDiskon = new javax.swing.JLabel();
        labelTotalPembayaran = new javax.swing.JLabel();
        garis = new javax.swing.JPanel();
        lSubtotalR = new javax.swing.JLabel();
        lDiskonR = new javax.swing.JLabel();
        lTotalPembayaran = new javax.swing.JLabel();
        lTotalFormatHuruf = new javax.swing.JLabel();
        labelMetodePembayaran = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        checkTunai = new javax.swing.JCheckBox();
        jPanel5 = new javax.swing.JPanel();
        checkTransfer = new javax.swing.JCheckBox();
        btnKonfir = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        lCurrentOrder = new javax.swing.JLabel();
        lStatusPembayaranR = new javax.swing.JLabel();
        judulPanel = new javax.swing.JLabel();
        pTableOrder = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tOrder = new javax.swing.JTable();
        btnOrderList = new javax.swing.JButton();
        btnSegarkan = new javax.swing.JButton();
        JudulPanel = new javax.swing.JLabel();
        pProfilOrder = new javax.swing.JPanel();
        btnSelect = new javax.swing.JButton();
        btnResetProfil = new javax.swing.JButton();
        lProfilOrder = new javax.swing.JLabel();
        lNamaCust = new javax.swing.JLabel();
        lCustNumber = new javax.swing.JLabel();
        lSubtotalP = new javax.swing.JLabel();
        lStatusBayar = new javax.swing.JLabel();

        jToolBar1.setRollover(true);

        setMaximumSize(new java.awt.Dimension(1104, 720));
        setMinimumSize(new java.awt.Dimension(1104, 720));

        pRingkasanPembayaran.setBackground(new java.awt.Color(255, 255, 255));

        JudulPanelRingkasan.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        JudulPanelRingkasan.setText("Ringkasan Pembayaran");

        labelSubtotal.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        labelSubtotal.setText("Subtotal");

        labelDiskon.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        labelDiskon.setText("Diskon");

        labelTotalPembayaran.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        labelTotalPembayaran.setText("Total Pembayaran");

        garis.setBackground(new java.awt.Color(0, 0, 0));

        javax.swing.GroupLayout garisLayout = new javax.swing.GroupLayout(garis);
        garis.setLayout(garisLayout);
        garisLayout.setHorizontalGroup(
            garisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        garisLayout.setVerticalGroup(
            garisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 2, Short.MAX_VALUE)
        );

        lSubtotalR.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lSubtotalR.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lSubtotalR.setText("Rp.0,00");

        lDiskonR.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lDiskonR.setForeground(new java.awt.Color(153, 0, 0));
        lDiskonR.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lDiskonR.setText("- Rp.0,00");

        lTotalPembayaran.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lTotalPembayaran.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lTotalPembayaran.setText("Rp.0,00");

        lTotalFormatHuruf.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        lTotalFormatHuruf.setText("Terbilang Nol Rupiah");

        labelMetodePembayaran.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        labelMetodePembayaran.setText("Metode Pembayaran");

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 3));
        jPanel4.setMaximumSize(new java.awt.Dimension(111, 111));
        jPanel4.setMinimumSize(new java.awt.Dimension(108, 108));
        jPanel4.setPreferredSize(new java.awt.Dimension(102, 102));

        checkTunai.setBorder(new javax.swing.border.MatteBorder(null));
        checkTunai.setIcon(new javax.swing.ImageIcon("C:\\Users\\ACER\\Downloads\\IconProjek\\iconTunaiOff1.png")); // NOI18N
        checkTunai.setMinimumSize(new java.awt.Dimension(100, 100));
        checkTunai.setSelectedIcon(new javax.swing.ImageIcon("C:\\Users\\ACER\\Downloads\\IconProjek\\iconTunaiOn1.png")); // NOI18N
        checkTunai.addActionListener(this::checkTunaiActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(checkTunai, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(checkTunai, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 3));
        jPanel5.setMaximumSize(new java.awt.Dimension(111, 111));
        jPanel5.setMinimumSize(new java.awt.Dimension(108, 108));
        jPanel5.setPreferredSize(new java.awt.Dimension(102, 102));

        checkTransfer.setBorder(new javax.swing.border.MatteBorder(null));
        checkTransfer.setIcon(new javax.swing.ImageIcon("C:\\Users\\ACER\\Downloads\\IconProjek\\iconBankOff.png")); // NOI18N
        checkTransfer.setMinimumSize(new java.awt.Dimension(100, 100));
        checkTransfer.setSelectedIcon(new javax.swing.ImageIcon("C:\\Users\\ACER\\Downloads\\IconProjek\\iconBankOn.png")); // NOI18N
        checkTransfer.addActionListener(this::checkTransferActionPerformed);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(checkTransfer, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(checkTransfer, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
        );

        btnKonfir.setBackground(new java.awt.Color(15, 40, 84));
        btnKonfir.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnKonfir.setForeground(new java.awt.Color(255, 255, 255));
        btnKonfir.setText("Konfirmasi Pembayaran");
        btnKonfir.addActionListener(this::btnKonfirActionPerformed);

        btnCancel.setBackground(new java.awt.Color(15, 40, 84));
        btnCancel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancel.setForeground(new java.awt.Color(255, 255, 255));
        btnCancel.setText("Batal Pilih");
        btnCancel.addActionListener(this::btnCancelActionPerformed);

        lCurrentOrder.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lCurrentOrder.setText("Order Saat Ini  : Belum Pilih Order ID");

        lStatusPembayaranR.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lStatusPembayaranR.setText("Status Pembayaran  : Belum Di Bayar");

        javax.swing.GroupLayout pRingkasanPembayaranLayout = new javax.swing.GroupLayout(pRingkasanPembayaran);
        pRingkasanPembayaran.setLayout(pRingkasanPembayaranLayout);
        pRingkasanPembayaranLayout.setHorizontalGroup(
            pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pRingkasanPembayaranLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pRingkasanPembayaranLayout.createSequentialGroup()
                        .addComponent(lCurrentOrder)
                        .addGap(0, 231, Short.MAX_VALUE))
                    .addComponent(btnKonfir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pRingkasanPembayaranLayout.createSequentialGroup()
                        .addGroup(pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(labelSubtotal)
                            .addComponent(labelDiskon))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                        .addGroup(pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(lSubtotalR, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lDiskonR, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 371, Short.MAX_VALUE))
                        .addGap(17, 17, 17))
                    .addComponent(garis, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pRingkasanPembayaranLayout.createSequentialGroup()
                        .addComponent(labelTotalPembayaran)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lTotalPembayaran, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(11, 11, 11))
                    .addGroup(pRingkasanPembayaranLayout.createSequentialGroup()
                        .addGroup(pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(labelMetodePembayaran)
                            .addComponent(lTotalFormatHuruf)
                            .addComponent(JudulPanelRingkasan)
                            .addGroup(pRingkasanPembayaranLayout.createSequentialGroup()
                                .addGap(107, 107, 107)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lStatusPembayaranR))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        pRingkasanPembayaranLayout.setVerticalGroup(
            pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pRingkasanPembayaranLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(JudulPanelRingkasan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lCurrentOrder)
                .addGap(18, 18, 18)
                .addGroup(pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelSubtotal)
                    .addComponent(lSubtotalR))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelDiskon)
                    .addComponent(lDiskonR))
                .addGap(18, 18, 18)
                .addComponent(garis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(labelTotalPembayaran)
                    .addComponent(lTotalPembayaran))
                .addGap(30, 30, 30)
                .addComponent(lTotalFormatHuruf)
                .addGap(14, 14, 14)
                .addComponent(lStatusPembayaranR)
                .addGap(18, 18, 18)
                .addComponent(labelMetodePembayaran)
                .addGap(18, 18, 18)
                .addGroup(pRingkasanPembayaranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 48, Short.MAX_VALUE)
                .addComponent(btnKonfir, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );

        judulPanel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        judulPanel.setText("Pembayaran");

        pTableOrder.setBackground(new java.awt.Color(255, 255, 255));

        tOrder.setBackground(new java.awt.Color(15, 40, 84));
        tOrder.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tOrder.setForeground(new java.awt.Color(255, 255, 255));
        tOrder.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID Order", "Nama", "Total", "Status Pembayaran"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Float.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tOrder);

        btnOrderList.setBackground(new java.awt.Color(15, 40, 84));
        btnOrderList.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnOrderList.setForeground(new java.awt.Color(255, 255, 255));
        btnOrderList.setText("Ke Order List");
        btnOrderList.addActionListener(this::btnOrderListActionPerformed);

        btnSegarkan.setBackground(new java.awt.Color(15, 40, 84));
        btnSegarkan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSegarkan.setForeground(new java.awt.Color(255, 255, 255));
        btnSegarkan.setText("Segarkan");
        btnSegarkan.addActionListener(this::btnSegarkanActionPerformed);

        JudulPanel.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        JudulPanel.setText("Table Order");

        javax.swing.GroupLayout pTableOrderLayout = new javax.swing.GroupLayout(pTableOrder);
        pTableOrder.setLayout(pTableOrderLayout);
        pTableOrderLayout.setHorizontalGroup(
            pTableOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pTableOrderLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pTableOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pTableOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pTableOrderLayout.createSequentialGroup()
                            .addComponent(btnOrderList, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnSegarkan, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(JudulPanel))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pTableOrderLayout.setVerticalGroup(
            pTableOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pTableOrderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(JudulPanel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pTableOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnOrderList, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSegarkan, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pProfilOrder.setBackground(new java.awt.Color(255, 255, 255));

        btnSelect.setBackground(new java.awt.Color(15, 40, 84));
        btnSelect.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSelect.setForeground(new java.awt.Color(255, 255, 255));
        btnSelect.setText("Pilih Order Ini Untuk Di bayar");
        btnSelect.addActionListener(this::btnSelectActionPerformed);

        btnResetProfil.setBackground(new java.awt.Color(15, 40, 84));
        btnResetProfil.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnResetProfil.setForeground(new java.awt.Color(255, 255, 255));
        btnResetProfil.setText("Reset Profil");
        btnResetProfil.addActionListener(this::btnResetProfilActionPerformed);

        lProfilOrder.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lProfilOrder.setText("Profil Order EXP-0001");

        lNamaCust.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lNamaCust.setText("Nama     : CustName");

        lCustNumber.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lCustNumber.setText("No Telp. : CustPhoneNumber");

        lSubtotalP.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lSubtotalP.setText("Total      : Subtotal");

        lStatusBayar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lStatusBayar.setText("Status    : Payment Status");

        javax.swing.GroupLayout pProfilOrderLayout = new javax.swing.GroupLayout(pProfilOrder);
        pProfilOrder.setLayout(pProfilOrderLayout);
        pProfilOrderLayout.setHorizontalGroup(
            pProfilOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pProfilOrderLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pProfilOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lProfilOrder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pProfilOrderLayout.createSequentialGroup()
                        .addGroup(pProfilOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pProfilOrderLayout.createSequentialGroup()
                                .addComponent(btnSelect, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnResetProfil, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lNamaCust)
                            .addComponent(lCustNumber)
                            .addComponent(lSubtotalP)
                            .addComponent(lStatusBayar))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pProfilOrderLayout.setVerticalGroup(
            pProfilOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pProfilOrderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lProfilOrder)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lNamaCust)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lCustNumber)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lSubtotalP)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lStatusBayar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 19, Short.MAX_VALUE)
                .addGroup(pProfilOrderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSelect, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnResetProfil, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(judulPanel, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(pTableOrder, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pProfilOrder, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(pRingkasanPembayaran, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(127, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(judulPanel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pTableOrder, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pProfilOrder, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pRingkasanPembayaran, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnOrderListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOrderListActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnOrderListActionPerformed

    private void btnSegarkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSegarkanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSegarkanActionPerformed

    private void checkTunaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkTunaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_checkTunaiActionPerformed

    private void checkTransferActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkTransferActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_checkTransferActionPerformed

    private void btnKonfirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKonfirActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnKonfirActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnSelectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelectActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSelectActionPerformed

    private void btnResetProfilActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetProfilActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnResetProfilActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel JudulPanel;
    private javax.swing.JLabel JudulPanelRingkasan;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnKonfir;
    private javax.swing.JButton btnOrderList;
    private javax.swing.JButton btnResetProfil;
    private javax.swing.JButton btnSegarkan;
    private javax.swing.JButton btnSelect;
    private javax.swing.JCheckBox checkTransfer;
    private javax.swing.JCheckBox checkTunai;
    private javax.swing.JPanel garis;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JToolBar jToolBar1;
    private javax.swing.JLabel judulPanel;
    private javax.swing.JLabel lCurrentOrder;
    private javax.swing.JLabel lCustNumber;
    private javax.swing.JLabel lDiskonR;
    private javax.swing.JLabel lNamaCust;
    private javax.swing.JLabel lProfilOrder;
    private javax.swing.JLabel lStatusBayar;
    private javax.swing.JLabel lStatusPembayaranR;
    private javax.swing.JLabel lSubtotalP;
    private javax.swing.JLabel lSubtotalR;
    private javax.swing.JLabel lTotalFormatHuruf;
    private javax.swing.JLabel lTotalPembayaran;
    private javax.swing.JLabel labelDiskon;
    private javax.swing.JLabel labelMetodePembayaran;
    private javax.swing.JLabel labelSubtotal;
    private javax.swing.JLabel labelTotalPembayaran;
    private javax.swing.JPanel pProfilOrder;
    private javax.swing.JPanel pRingkasanPembayaran;
    private javax.swing.JPanel pTableOrder;
    private javax.swing.JTable tOrder;
    // End of variables declaration//GEN-END:variables
}
