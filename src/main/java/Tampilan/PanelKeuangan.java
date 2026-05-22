/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Tampilan;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import java.io.*;

/**
 *
 * @author ACER
 */
public class PanelKeuangan extends javax.swing.JPanel {
    
    private final java.sql.Connection conn;
    private javax.swing.table.DefaultTableModel modelPemasukan;
    private javax.swing.table.DefaultTableModel modelPengeluaran;
    /**
     * Creates new form Dashboard
     */
    public PanelKeuangan() {
        initComponents();
        javax.swing.JScrollPane[] scrollPanes = {jScrollPane1, jScrollPane2, jScrollPane3};
        for (javax.swing.JScrollPane sp : scrollPanes) {
            sp.getViewport().setOpaque(false);
            sp.setOpaque(false);
            sp.setBorder(null);
            sp.getVerticalScrollBar().setUI(new CustomScrollBarUI());
            sp.getVerticalScrollBar().setPreferredSize(new java.awt.Dimension(8, 0));
            sp.getHorizontalScrollBar().setUI(new CustomScrollBarUI());
            sp.getHorizontalScrollBar().setPreferredSize(new java.awt.Dimension(0, 8));
        }
        for (javax.swing.JScrollPane sp : scrollPanes) {
            sp.getVerticalScrollBar().setUnitIncrement(16);
            sp.getVerticalScrollBar().setBlockIncrement(60);
        }
        
        conn = Koneksi.Koneksi.getKoneksi();
        setupTable();
        loadPemasukan();
        loadPengeluaran();

        cbFilterStatusIn.addActionListener(e -> loadPemasukan());
        cbFilterWaktuIn.addActionListener(e -> loadPemasukan());
        cbFilterJenisOut.addActionListener(e -> loadPengeluaran());
        cbFIlterWaktuOut.addActionListener(e -> loadPengeluaran());
        btnSegarkan.addActionListener(e -> {
            loadPemasukan();
            loadPengeluaran();
        });
        btnSimpan.addActionListener(e -> simpanData());
        btnEdit.addActionListener(e -> editData());
        btnHapus.addActionListener(e -> hapusData());
        btnCetakLaporan.addActionListener(e -> cetakPDF());
        tPengeluaran.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                pilihPengeluaran();
            }
        });
    }
    
    private void setupTable() {
        modelPemasukan = new javax.swing.table.DefaultTableModel(
            new String[]{"ID Order", "Nama", "No. Telp", "Jenis", "Jumlah Kg", "Total", "StatusPembayaran", "Metode", "Tanggal"}, 0
        ) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tPemasukan.setModel(modelPemasukan);

        modelPengeluaran = new javax.swing.table.DefaultTableModel(
            new String[]{"ID Cost", "Nama Barang", "Tipe Barang", "Harga", "Jumlah Barang", "Total", "Tanggal"}, 0
        ) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tPengeluaran.setModel(modelPengeluaran);
    }

    private String getWaktuQuery(String filterWaktu, String kolomTanggal) {
        switch (filterWaktu) {
            case "Hari Ini": return " AND " + kolomTanggal + "=CURDATE()";
            case "Minggu Ini": return " AND YEARWEEK(" + kolomTanggal + ")=YEARWEEK(CURDATE())";
            case "Bulan Ini": return " AND MONTH(" + kolomTanggal + ")=MONTH(CURDATE()) AND YEAR(" + kolomTanggal + ")=YEAR(CURDATE())";
            case "Tahun Ini": return " AND YEAR(" + kolomTanggal + ")=YEAR(CURDATE())";
            default: return "";
        }
    }

    private void loadPemasukan() {
        if (modelPemasukan == null) setupTable();
        modelPemasukan.setRowCount(0);
        try {
            String filterStatus = cbFilterStatusIn.getSelectedItem().toString();
            String filterWaktu = cbFilterWaktuIn.getSelectedItem().toString();

            String sql = "SELECT * FROM orders WHERE 1=1";
            if (!filterStatus.equals("Semua")) sql += " AND status='" + filterStatus + "'";
            sql += getWaktuQuery(filterWaktu, "order_date");

            java.sql.Statement st = conn.createStatement();
            java.sql.ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                modelPemasukan.addRow(new Object[]{
                    rs.getString("id_order"),
                    rs.getString("nama"),
                    rs.getString("no_telp"),
                    rs.getString("jenis"),
                    rs.getDouble("jumlah_kg"),
                    rs.getLong("total"),
                    rs.getString("status_bayar"),
                    rs.getString("metode_bayar"),
                    rs.getDate("order_date")
                });
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal load pemasukan: " + e.getMessage());
        }
    }

    private void loadPengeluaran() {
        if (modelPengeluaran == null) setupTable();
        modelPengeluaran.setRowCount(0);
        try {
            String filterJenis = cbFilterJenisOut.getSelectedItem().toString();
            String filterWaktu = cbFIlterWaktuOut.getSelectedItem().toString();

            String sql = "SELECT * FROM pengeluaran WHERE 1=1";
            if (!filterJenis.equals("Semua")) sql += " AND tipe_barang='" + filterJenis + "'";
            sql += getWaktuQuery(filterWaktu, "tanggal");

            java.sql.Statement st = conn.createStatement();
            java.sql.ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                modelPengeluaran.addRow(new Object[]{
                    rs.getString("id_cost"),
                    rs.getString("nama_barang"),
                    rs.getString("tipe_barang"),
                    rs.getLong("harga"),
                    rs.getInt("jumlah"),
                    rs.getLong("total"),
                    rs.getDate("tanggal")
                });
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal load pengeluaran: " + e.getMessage());
        }
    }

    private String generateIdCost(String tipe) {
        String prefix = tipe.equals("Oprasional") ? "OPS" : "SUP";
        try {
            String sql = "SELECT COUNT(*) FROM pengeluaran WHERE id_cost LIKE ?";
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

    private void simpanData() {
        String nama = tfNamaBarang.getText();
        String tipe = cbTipeBarang.getSelectedItem().toString();
        String harga = tfHargaBarang.getText();
        String jumlah = tfJumlahBarang.getText();

        if (nama.isEmpty() || tipe.isEmpty() || harga.isEmpty() || jumlah.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Semua field harus diisi!");
            return;
        }

        try {
            long hargaVal = Long.parseLong(harga);
            int jumlahVal = Integer.parseInt(jumlah);
            long total = hargaVal * jumlahVal;
            String id = generateIdCost(tipe);

            String sql = "INSERT INTO pengeluaran (id_cost, nama_barang, tipe_barang, harga, jumlah, total, tanggal) VALUES (?,?,?,?,?,?,?)";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, tipe);
            ps.setLong(4, hargaVal);
            ps.setInt(5, jumlahVal);
            ps.setLong(6, total);
            ps.setDate(7, java.sql.Date.valueOf(java.time.LocalDate.now()));
            ps.executeUpdate();
            javax.swing.JOptionPane.showMessageDialog(this, "Data berhasil disimpan! Total: Rp" + total);
            clearField();
            loadPengeluaran();
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage());
        }
    }

    private void editData() {
        int row = tPengeluaran.getSelectedRow();
        if (row == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih data yang ingin diedit!");
            return;
        }

        String id = modelPengeluaran.getValueAt(row, 0).toString();
        String nama = tfNamaBarang.getText();
        String tipe = cbTipeBarang.getSelectedItem().toString();
        String harga = tfHargaBarang.getText();
        String jumlah = tfJumlahBarang.getText();

        try {
            long hargaVal = Long.parseLong(harga);
            int jumlahVal = Integer.parseInt(jumlah);
            long total = hargaVal * jumlahVal;

            String sql = "UPDATE pengeluaran SET nama_barang=?, tipe_barang=?, harga=?, jumlah=?, total=? WHERE id_cost=?";
            java.sql.PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setString(2, tipe);
            ps.setLong(3, hargaVal);
            ps.setInt(4, jumlahVal);
            ps.setLong(5, total);
            ps.setString(6, id);
            ps.executeUpdate();
            javax.swing.JOptionPane.showMessageDialog(this, "Data berhasil diedit!");
            clearField();
            loadPengeluaran();
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal edit: " + e.getMessage());
        }
    }

    private void hapusData() {
        int row = tPengeluaran.getSelectedRow();
        if (row == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!");
            return;
        }

        String id = modelPengeluaran.getValueAt(row, 0).toString();
        int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?");
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM pengeluaran WHERE id_cost=?";
                java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, id);
                ps.executeUpdate();
                javax.swing.JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                clearField();
                loadPengeluaran();
            } catch (java.sql.SQLException e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage());
            }
        }
    }

    private void cetakPDF() {
        String opsiReport = cbOpsiReport.getSelectedItem().toString();
        String opsiWaktu = cbOpsiWaktuReport.getSelectedItem().toString();

        // Dialog input nama
        String namaPenandatangan = javax.swing.JOptionPane.showInputDialog(
            this, 
            "Masukkan nama penandatangan:", 
            "M. Aji Pameling"
        );
        if (namaPenandatangan == null) return;

        String namaFile = "Laporan_" + opsiReport.replace(" ", "_") + "_" + opsiWaktu.replace(" ", "_") + "_" + java.time.LocalDate.now() + ".pdf";
        String path = "C:\\Users\\ACER\\Downloads\\OutputProjek\\" + namaFile;

        try {
            new java.io.File("C:\\Users\\ACER\\Downloads\\OutputProjek").mkdirs();

            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(path));
            doc.open();

            // Font
            Font fontJudul = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
            Font fontSub = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
            Font fontNormal = new Font(Font.FontFamily.HELVETICA, 9);
            Font fontKecil = new Font(Font.FontFamily.HELVETICA, 8);

            // ===== HEADER =====
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{1, 4});

            // Logo
            try {
                java.net.URL logoUrl = getClass().getResource("/logoiWash.png");
                Image logo = Image.getInstance(logoUrl);
                logo.scaleToFit(70, 70);
                PdfPCell logoCell = new PdfPCell(logo);
                logoCell.setBorder(Rectangle.NO_BORDER);
                logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                headerTable.addCell(logoCell);
            } catch (Exception ex) {
                PdfPCell emptyCell = new PdfPCell(new Phrase(""));
                emptyCell.setBorder(Rectangle.NO_BORDER);
                headerTable.addCell(emptyCell);
            }

            // Judul
            PdfPCell judulCell = new PdfPCell();
            judulCell.setBorder(Rectangle.NO_BORDER);
            judulCell.addElement(new Paragraph("iWash Loundry", fontJudul));
            judulCell.addElement(new Paragraph("Laporan " + opsiReport, fontSub));
            judulCell.addElement(new Paragraph("Periode: " + opsiWaktu, fontNormal));
            judulCell.addElement(new Paragraph("Tanggal Cetak: " + java.time.LocalDate.now(), fontNormal));
            headerTable.addCell(judulCell);

            doc.add(headerTable);

            // Garis pemisah
            LineSeparator line = new LineSeparator();
            line.setLineColor(new BaseColor(26, 42, 86));
            doc.add(new Chunk(line));
            doc.add(new Paragraph(" "));

            // ===== TABEL DATA =====
            if (opsiReport.equals("Pemasukan")) {
                doc.add(new Paragraph("Data Pemasukan", fontSub));
                doc.add(new Paragraph(" "));

                PdfPTable table = new PdfPTable(8);
                table.setWidthPercentage(100);
                table.setWidths(new float[]{2, 2.5f, 2, 2, 1.5f, 2, 1.5f, 2});

                String[] headers = {"ID Order", "Nama", "No. Telp", "Jenis", "Jumlah Kg", "Total", "Metode", "Tanggal"};
                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE)));
                    cell.setBackgroundColor(new BaseColor(26, 42, 86));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    table.addCell(cell);
                }

                long totalPemasukan = 0;
                for (int i = 0; i < modelPemasukan.getRowCount(); i++) {
                    // Skip kalau belum lunas
                    if (!modelPemasukan.getValueAt(i, 6).toString().equals("Lunas")) continue;

                    // Cetak kolom 0-5, 7 (Metode), 8 (Tanggal) — skip kolom 6 status pembayaran
                    int[] kolomCetak = {0, 1, 2, 3, 4, 5, 7, 8};
                    for (int j : kolomCetak) {
                        PdfPCell cell = new PdfPCell(new Phrase(modelPemasukan.getValueAt(i, j).toString(), fontKecil));
                        cell.setPadding(4);
                        cell.setHorizontalAlignment(j == 5 ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
                        table.addCell(cell);
                    }
                    totalPemasukan += Long.parseLong(modelPemasukan.getValueAt(i, 5).toString());
                }

                // Row total
                PdfPCell totalLabel = new PdfPCell(new Phrase("TOTAL", fontSub));
                totalLabel.setColspan(6);
                totalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totalLabel.setPadding(5);
                totalLabel.setBackgroundColor(new BaseColor(240, 240, 240));
                table.addCell(totalLabel);

                PdfPCell totalValue = new PdfPCell(new Phrase("Rp " + String.format("%,d", totalPemasukan), fontSub));
                totalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totalValue.setPadding(5);
                totalValue.setBackgroundColor(new BaseColor(240, 240, 240));
                table.addCell(totalValue);

                PdfPCell emptyCell = new PdfPCell(new Phrase(""));
                emptyCell.setBackgroundColor(new BaseColor(240, 240, 240));
                table.addCell(emptyCell);

                doc.add(table);

            } else {
                doc.add(new Paragraph("Data Pengeluaran", fontSub));
                doc.add(new Paragraph(" "));

                PdfPTable table = new PdfPTable(7);
                table.setWidthPercentage(100);
                table.setWidths(new float[]{2, 2.5f, 2, 2, 1.5f, 2, 2});

                String[] headers = {"ID Cost", "Nama Barang", "Tipe", "Harga", "Jumlah", "Total", "Tanggal"};
                for (String h : headers) {
                    PdfPCell cell = new PdfPCell(new Phrase(h, new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE)));
                    cell.setBackgroundColor(new BaseColor(26, 42, 86));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    table.addCell(cell);
                }

                long totalPengeluaran = 0;
                for (int i = 0; i < modelPengeluaran.getRowCount(); i++) {
                    for (int j = 0; j < 7; j++) {
                        PdfPCell cell = new PdfPCell(new Phrase(modelPengeluaran.getValueAt(i, j).toString(), fontKecil));
                        cell.setPadding(4);
                        cell.setHorizontalAlignment(j == 5 ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
                        table.addCell(cell);
                    }
                    totalPengeluaran += Long.parseLong(modelPengeluaran.getValueAt(i, 5).toString());
                }

                // Row total
                PdfPCell totalLabel = new PdfPCell(new Phrase("TOTAL", fontSub));
                totalLabel.setColspan(5);
                totalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totalLabel.setPadding(5);
                totalLabel.setBackgroundColor(new BaseColor(240, 240, 240));
                table.addCell(totalLabel);

                PdfPCell totalValue = new PdfPCell(new Phrase("Rp " + String.format("%,d", totalPengeluaran), fontSub));
                totalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totalValue.setPadding(5);
                totalValue.setBackgroundColor(new BaseColor(240, 240, 240));
                table.addCell(totalValue);

                PdfPCell emptyCell = new PdfPCell(new Phrase(""));
                emptyCell.setBackgroundColor(new BaseColor(240, 240, 240));
                table.addCell(emptyCell);

                doc.add(table);
            }

            // ===== FOOTER TANDA TANGAN =====
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph(" "));

            PdfPTable footerTable = new PdfPTable(2);
            footerTable.setWidthPercentage(100);
            footerTable.setWidths(new float[]{3, 2});

            // Kiri kosong
            PdfPCell kiriCell = new PdfPCell(new Phrase(""));
            kiriCell.setBorder(Rectangle.NO_BORDER);
            footerTable.addCell(kiriCell);

            // Kanan - tanda tangan
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy", new java.util.Locale("id", "ID"));
            String tanggalFooter = java.time.LocalDate.now().format(fmt);

            PdfPCell ttdCell = new PdfPCell();
            ttdCell.setBorder(Rectangle.NO_BORDER);
            ttdCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            ttdCell.addElement(new Paragraph("Jakarta, " + tanggalFooter, fontNormal));
            ttdCell.addElement(new Paragraph("Mengetahui,", fontNormal));
            ttdCell.addElement(new Paragraph(" "));
            ttdCell.addElement(new Paragraph(" "));
            ttdCell.addElement(new Paragraph(" "));
            ttdCell.addElement(new Paragraph(" "));
            ttdCell.addElement(new Paragraph("( " + namaPenandatangan + " )", fontSub));
            footerTable.addCell(ttdCell);

            doc.add(footerTable);
            doc.close();

            javax.swing.JOptionPane.showMessageDialog(this, "PDF berhasil disimpan di:\n" + path);
            java.awt.Desktop.getDesktop().open(new java.io.File(path));

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal cetak PDF: " + e.getMessage());
        }
    }

    private void pilihPengeluaran() {
        int row = tPengeluaran.getSelectedRow();
        if (row != -1) {
            tfNamaBarang.setText(modelPengeluaran.getValueAt(row, 1).toString());
            cbTipeBarang.setSelectedItem(modelPengeluaran.getValueAt(row, 2).toString());
            tfHargaBarang.setText(modelPengeluaran.getValueAt(row, 3).toString());
            tfJumlahBarang.setText(modelPengeluaran.getValueAt(row, 4).toString());
        }
    }

    private void clearField() {
        tfNamaBarang.setText("");
        cbTipeBarang.setSelectedIndex(0);
        tfHargaBarang.setText("");
        tfJumlahBarang.setText("");
    }

    @Override
    public void addNotify() {
        super.addNotify();
        loadPemasukan();
        loadPengeluaran();
    }
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel20 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tPemasukan = new javax.swing.JTable();
        btnCetakLaporan = new javax.swing.JButton();
        btnSegarkan = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        cbFilterStatusIn = new javax.swing.JComboBox<>();
        cbFilterWaktuIn = new javax.swing.JComboBox<>();
        cbOpsiWaktuReport = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tPengeluaran = new javax.swing.JTable();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        tfNamaBarang = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        tfHargaBarang = new javax.swing.JTextField();
        btnSimpan = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        tfJumlahBarang = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cbFilterJenisOut = new javax.swing.JComboBox<>();
        cbFIlterWaktuOut = new javax.swing.JComboBox<>();
        cbOpsiReport = new javax.swing.JComboBox<>();
        cbTipeBarang = new javax.swing.JComboBox<>();

        setForeground(new java.awt.Color(255, 255, 255));
        setMaximumSize(new java.awt.Dimension(1104, 965));
        setMinimumSize(new java.awt.Dimension(1104, 720));
        setPreferredSize(new java.awt.Dimension(1104, 720));

        jLabel20.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jLabel20.setText("Keuangan");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        tPemasukan.setBackground(new java.awt.Color(15, 40, 84));
        tPemasukan.setForeground(new java.awt.Color(255, 255, 255));
        tPemasukan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"EXP-0001", "Alfa", "0812345678", "Cuci Express",  new Float(4.0),  new Float(40000.0), "Lunas", "23/04/2026"},
                {"SET-0001", "Arifin", "08512345678", "Cuci Setrika",  new Float(5.0),  new Float(40000.0), "Belum Bayar", "30/04/2026"},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Order", "Nama", "No. Telp", "Jenis", "Jumlah Kg", "Total", "StatusPembayaran", "Tanggal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Float.class, java.lang.Float.class, java.lang.Object.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tPemasukan);

        btnCetakLaporan.setBackground(new java.awt.Color(15, 40, 84));
        btnCetakLaporan.setForeground(new java.awt.Color(255, 255, 255));
        btnCetakLaporan.setText("Cetak Laporan");

        btnSegarkan.setBackground(new java.awt.Color(15, 40, 84));
        btnSegarkan.setForeground(new java.awt.Color(255, 255, 255));
        btnSegarkan.setText("Segarkan");

        jLabel1.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel1.setText("Filter");

        cbFilterStatusIn.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Antrian", "Proses", "Kemas", "Selesai", "Semua" }));
        cbFilterStatusIn.setSelectedIndex(4);

        cbFilterWaktuIn.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hari Ini", "Bulan Ini", "Tahun Ini", "Semua" }));

        cbOpsiWaktuReport.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hari Ini", "Bulan Ini", "Tahun Ini", "Semua" }));

        tPengeluaran.setBackground(new java.awt.Color(15, 40, 84));
        tPengeluaran.setForeground(new java.awt.Color(255, 255, 255));
        tPengeluaran.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"OPS-0001", "Listrik", "Oprasional",  new Float(500000.0),  new Integer(1),  new Float(500000.0), "23/04/2026"},
                {"SUP-0001", "SO - Clearn", "Supply",  new Float(30000.0),  new Integer(4),  new Float(120000.0), "23/04/2026"},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID Cost", "Nama Barang", "Tipe Barang", "Harga", "Jumlah Barang", "Total", "Tanggal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Float.class, java.lang.Integer.class, java.lang.Float.class, java.lang.Object.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tPengeluaran);

        jLabel21.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel21.setText("Pemasukan");

        jLabel22.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel22.setText("Pengeluaran");

        jLabel3.setText("Nama Barang");

        jLabel4.setText("Tipe Barang");

        jLabel5.setText("Harga Barang");

        btnSimpan.setBackground(new java.awt.Color(15, 40, 84));
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("SImpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnEdit.setBackground(new java.awt.Color(15, 40, 84));
        btnEdit.setForeground(new java.awt.Color(255, 255, 255));
        btnEdit.setText("Edit");
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnHapus.setBackground(new java.awt.Color(15, 40, 84));
        btnHapus.setForeground(new java.awt.Color(255, 255, 255));
        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        jLabel6.setText("Jumlah Barang");

        jLabel23.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel23.setText("Form Pengeluaran");

        jLabel2.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel2.setText("Filter");

        cbFilterJenisOut.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Oprasional", "Supply", "Semua" }));
        cbFilterJenisOut.setSelectedIndex(2);
        cbFilterJenisOut.addActionListener(this::cbFilterJenisOutActionPerformed);

        cbFIlterWaktuOut.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hari Ini", "Bulan Ini", "Tahun Ini", "Semua" }));

        cbOpsiReport.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pemasukan", "Pengeluaran" }));
        cbOpsiReport.addActionListener(this::cbOpsiReportActionPerformed);

        cbTipeBarang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Supply", "Oprasional", " " }));
        cbTipeBarang.setSelectedIndex(2);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(tfHargaBarang)
                                    .addComponent(tfNamaBarang)
                                    .addComponent(tfJumlahBarang)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel4)
                                            .addComponent(jLabel3)
                                            .addComponent(jLabel5)
                                            .addComponent(jLabel6))
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addComponent(cbTipeBarang, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cbFilterStatusIn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cbFilterWaktuIn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(btnCetakLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cbOpsiWaktuReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cbOpsiReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(203, 203, 203)
                                .addComponent(btnSegarkan, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbFilterJenisOut, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cbFIlterWaktuOut, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 348, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel21)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cbFilterStatusIn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbFilterWaktuIn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(11, 11, 11)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cbFilterJenisOut, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbFIlterWaktuOut, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnCetakLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cbOpsiWaktuReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnSegarkan, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cbOpsiReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tfNamaBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbTipeBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tfHargaBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfJumlahBarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22))
        );

        jScrollPane3.setViewportView(jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 648, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(38, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnHapusActionPerformed

    private void cbFilterJenisOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbFilterJenisOutActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbFilterJenisOutActionPerformed

    private void cbOpsiReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbOpsiReportActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbOpsiReportActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCetakLaporan;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSegarkan;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cbFIlterWaktuOut;
    private javax.swing.JComboBox<String> cbFilterJenisOut;
    private javax.swing.JComboBox<String> cbFilterStatusIn;
    private javax.swing.JComboBox<String> cbFilterWaktuIn;
    private javax.swing.JComboBox<String> cbOpsiReport;
    private javax.swing.JComboBox<String> cbOpsiWaktuReport;
    private javax.swing.JComboBox<String> cbTipeBarang;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable tPemasukan;
    private javax.swing.JTable tPengeluaran;
    private javax.swing.JTextField tfHargaBarang;
    private javax.swing.JTextField tfJumlahBarang;
    private javax.swing.JTextField tfNamaBarang;
    // End of variables declaration//GEN-END:variables
    static class CustomScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new java.awt.Color(102,102,102); // warna bar terang
            trackColor = new java.awt.Color(30, 40, 70);    // warna jalur gelap
        }


        @Override
        protected javax.swing.JButton createDecreaseButton(int orientation) {
            return invisibleButton();
        }

        @Override
        protected javax.swing.JButton createIncreaseButton(int orientation) {
            return invisibleButton();
        }

        private javax.swing.JButton invisibleButton() {
            javax.swing.JButton btn = new javax.swing.JButton();
            btn.setPreferredSize(new java.awt.Dimension(5, 5));
            btn.setMinimumSize(new java.awt.Dimension(5, 5));
            btn.setMaximumSize(new java.awt.Dimension(5, 5));
            return btn;
        }

        @Override
        protected void paintThumb(java.awt.Graphics g, javax.swing.JComponent c, java.awt.Rectangle thumbBounds) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, 
                thumbBounds.width - 4, thumbBounds.height - 4, 10, 10);
            g2.dispose();
        }

        @Override
        protected void paintTrack(java.awt.Graphics g, javax.swing.JComponent c, java.awt.Rectangle trackBounds) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setColor(new java.awt.Color(242,242,242));    // warna jalur gelap
            g2.fillRoundRect(trackBounds.x + 2, trackBounds.y + 2,
                trackBounds.width - 4, trackBounds.height - 4, 10, 10);
            g2.dispose();
        }
    }
}
