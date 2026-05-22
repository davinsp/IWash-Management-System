/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Tampilan;

import javax.swing.*;

/**
 *
 * @author ACER
 */
public class MenuUtama extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MenuUtama.class.getName());
    private java.awt.CardLayout cardLayout;
    
    public MenuUtama() {
        initComponents();
        
        //this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        cardLayout = new java.awt.CardLayout();
        PContainer.setLayout(cardLayout);

        PContainer.add(new PanelDashboard(), "dashboard");
        PContainer.add(new PanelPelanggan(), "pelanggan");
        PContainer.add(new PanelListOrder(), "listorder");
        PContainer.add(new PanelLayanan(), "layanan");
        PContainer.add(new PanelKaryawan(), "karyawan");
        PContainer.add(new PanelKeuangan(), "keuangan");
        PContainer.add(new PanelPembayaran(), "pembayaran");

        cardLayout.show(PContainer, "dashboard");

        btnDashboard.addActionListener(e -> cardLayout.show(PContainer, "dashboard"));
        btnPelanggan.addActionListener(e -> cardLayout.show(PContainer, "pelanggan"));
        btnListOrder.addActionListener(e -> cardLayout.show(PContainer, "listorder"));
        btnLayanan.addActionListener(e -> cardLayout.show(PContainer, "layanan"));
        btnKaryawan.addActionListener(e -> cardLayout.show(PContainer, "karyawan"));
        btnKeuangan.addActionListener(e -> cardLayout.show(PContainer, "keuangan"));
        btnPembayaran.addActionListener(e -> cardLayout.show(PContainer, "pembayaran"));
        btnLogout.addActionListener(e -> {
            int confirm = javax.swing.JOptionPane.showConfirmDialog(this, "Yakin ingin logout?");
            if (confirm == javax.swing.JOptionPane.YES_OPTION) {
                new Login().setVisible(true);
                this.dispose();
            }
        });
                
        javax.swing.JButton[] buttons = {btnDashboard, btnPelanggan, btnListOrder, btnLayanan, btnKaryawan, btnKeuangan, btnPembayaran, btnLogout};
        for (javax.swing.JButton btn : buttons) {
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            java.awt.Color normalColor = btn.getForeground();
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
                    btn.setForeground(new java.awt.Color(150, 200, 255));
                }
                public void mouseExited(java.awt.event.MouseEvent e) {
                    btn.setForeground(normalColor);
                }
            });
        }
    }

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        PSidebar = new javax.swing.JPanel();
        LogoAtasKiri = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        LKatergoriUtama = new javax.swing.JLabel();
        btnPelanggan = new javax.swing.JButton();
        btnListOrder = new javax.swing.JButton();
        LKategoriManagemen = new javax.swing.JLabel();
        btnKaryawan = new javax.swing.JButton();
        btnKeuangan = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        btnLayanan = new javax.swing.JButton();
        btnPembayaran = new javax.swing.JButton();
        PContainer = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        PSidebar.setBackground(new java.awt.Color(15, 40, 84));
        PSidebar.setMaximumSize(new java.awt.Dimension(150, 100));
        PSidebar.setMinimumSize(new java.awt.Dimension(150, 100));

        LogoAtasKiri.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        LogoAtasKiri.setForeground(new java.awt.Color(255, 255, 255));
        LogoAtasKiri.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LogoAtasKiri.setText("iWash Loundry");

        btnDashboard.setBackground(new java.awt.Color(15, 40, 84));
        btnDashboard.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnDashboard.setForeground(new java.awt.Color(255, 255, 255));
        btnDashboard.setText("Dashboard");
        btnDashboard.setBorder(null);

        LKatergoriUtama.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        LKatergoriUtama.setForeground(new java.awt.Color(255, 255, 255));
        LKatergoriUtama.setText("UTAMA");

        btnPelanggan.setBackground(new java.awt.Color(15, 40, 84));
        btnPelanggan.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnPelanggan.setForeground(new java.awt.Color(255, 255, 255));
        btnPelanggan.setText("Pelanggan");
        btnPelanggan.setBorder(null);

        btnListOrder.setBackground(new java.awt.Color(15, 40, 84));
        btnListOrder.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnListOrder.setForeground(new java.awt.Color(255, 255, 255));
        btnListOrder.setText("List Order");
        btnListOrder.setBorder(null);

        LKategoriManagemen.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        LKategoriManagemen.setForeground(new java.awt.Color(255, 255, 255));
        LKategoriManagemen.setText("Managemen");

        btnKaryawan.setBackground(new java.awt.Color(15, 40, 84));
        btnKaryawan.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnKaryawan.setForeground(new java.awt.Color(255, 255, 255));
        btnKaryawan.setText("Karyawan");
        btnKaryawan.setBorder(null);
        btnKaryawan.addActionListener(this::btnKaryawanActionPerformed);

        btnKeuangan.setBackground(new java.awt.Color(15, 40, 84));
        btnKeuangan.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnKeuangan.setForeground(new java.awt.Color(255, 255, 255));
        btnKeuangan.setText("Keuangan");
        btnKeuangan.setBorder(null);

        btnLogout.setBackground(new java.awt.Color(15, 40, 84));
        btnLogout.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("LogOut");
        btnLogout.setBorder(null);
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        btnLayanan.setBackground(new java.awt.Color(15, 40, 84));
        btnLayanan.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnLayanan.setForeground(new java.awt.Color(255, 255, 255));
        btnLayanan.setText("Layanan");
        btnLayanan.setBorder(null);
        btnLayanan.addActionListener(this::btnLayananActionPerformed);

        btnPembayaran.setBackground(new java.awt.Color(15, 40, 84));
        btnPembayaran.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        btnPembayaran.setForeground(new java.awt.Color(255, 255, 255));
        btnPembayaran.setText("Pembayaran");
        btnPembayaran.setBorder(null);
        btnPembayaran.addActionListener(this::btnPembayaranActionPerformed);

        javax.swing.GroupLayout PSidebarLayout = new javax.swing.GroupLayout(PSidebar);
        PSidebar.setLayout(PSidebarLayout);
        PSidebarLayout.setHorizontalGroup(
            PSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PSidebarLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(PSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(LKatergoriUtama)
                    .addComponent(LKategoriManagemen)
                    .addComponent(LogoAtasKiri, javax.swing.GroupLayout.DEFAULT_SIZE, 134, Short.MAX_VALUE)
                    .addComponent(btnDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnPelanggan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLayanan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnKaryawan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnKeuangan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnListOrder, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnPembayaran, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        PSidebarLayout.setVerticalGroup(
            PSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(PSidebarLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(LogoAtasKiri)
                .addGap(18, 18, 18)
                .addComponent(LKatergoriUtama)
                .addGap(8, 8, 8)
                .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnListOrder, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnPembayaran, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(LKategoriManagemen)
                .addGap(8, 8, 8)
                .addComponent(btnKaryawan, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnKeuangan, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 339, Short.MAX_VALUE)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        getContentPane().add(PSidebar, java.awt.BorderLayout.LINE_START);

        javax.swing.GroupLayout PContainerLayout = new javax.swing.GroupLayout(PContainer);
        PContainer.setLayout(PContainerLayout);
        PContainerLayout.setHorizontalGroup(
            PContainerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1104, Short.MAX_VALUE)
        );
        PContainerLayout.setVerticalGroup(
            PContainerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 720, Short.MAX_VALUE)
        );

        getContentPane().add(PContainer, java.awt.BorderLayout.CENTER);

        setSize(new java.awt.Dimension(1296, 729));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnKaryawanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKaryawanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnKaryawanActionPerformed

    private void btnLayananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLayananActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLayananActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
   
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnPembayaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPembayaranActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPembayaranActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MenuUtama().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel LKategoriManagemen;
    private javax.swing.JLabel LKatergoriUtama;
    private javax.swing.JLabel LogoAtasKiri;
    private javax.swing.JPanel PContainer;
    private javax.swing.JPanel PSidebar;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnKaryawan;
    private javax.swing.JButton btnKeuangan;
    private javax.swing.JButton btnLayanan;
    private javax.swing.JButton btnListOrder;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPelanggan;
    private javax.swing.JButton btnPembayaran;
    // End of variables declaration//GEN-END:variables
}
