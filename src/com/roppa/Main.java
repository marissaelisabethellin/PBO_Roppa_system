package com.roppa;

import com.roppa.dao.PenggunaDAO;
import com.roppa.view.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            try {
                PenggunaDAO penggunaDAO = new PenggunaDAO();
                boolean dibuat = penggunaDAO.pastikanOwnerAwal("Owner Roppa", "owner", "admin123");
                if (dibuat) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Akun awal Owner dibuat otomatis:\nUsername: owner\nPassword: admin123\nSilakan ganti password setelah login.",
                            "Inisialisasi Akun Owner",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal memeriksa/membuat akun awal: " + ex.getMessage(),
                        "Peringatan Database",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            new LoginFrame().setVisible(true);
        });
    }
}