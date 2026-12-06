package com.roppa.view;

import com.roppa.dao.PenggunaDAO;
import com.roppa.model.Barista;
import com.roppa.model.Kasir;
import com.roppa.model.Owner;
import com.roppa.model.Pengguna;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnLogin = RoppaTheme.buatTombolPrimer("Masuk");
    private final JLabel lblStatus = new JLabel(" ");
    private final Image fasadImg = RoppaTheme.muatGambarAset("fasad_roppa.jpeg");
    private boolean tampilPass = false;

    public LoginFrame() {
        RoppaTheme.terapkanFontGlobal();
        setTitle("Roppa Cafe & Bakery - Login Pengguna");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 620);
        setMinimumSize(new Dimension(860, 540));
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel bg = new JPanel(new GridBagLayout());
        bg.setBackground(RoppaTheme.BG_CANVAS);
        bg.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel shell = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 24, 24));
                g2.setColor(RoppaTheme.BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 24, 24));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        shell.setOpaque(false);
        shell.setPreferredSize(new Dimension(920, 520));

        JPanel panelKiri = new JPanel(new BorderLayout(0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                Shape clip = new RoundRectangle2D.Float(0, 0, w + 24, h, 24, 24);
                g2.setClip(clip);
                g2.setColor(RoppaTheme.PLUM_DARK);
                g2.fillRect(0, 0, w, h);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panelKiri.setOpaque(false);
        panelKiri.setBorder(new EmptyBorder(28, 28, 22, 28));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandRow.setOpaque(false);
        brandRow.add(RoppaTheme.buatLogoBulat(46, true));

        JPanel brandTxt = new JPanel();
        brandTxt.setOpaque(false);
        brandTxt.setLayout(new BoxLayout(brandTxt, BoxLayout.Y_AXIS));
        JLabel lblBrand = new JLabel("ROPPA");
        lblBrand.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.BOLD, 17));
        lblBrand.setForeground(Color.WHITE);
        JLabel lblLoc = new JLabel("Lombok 21 · Cafe & Bakery");
        lblLoc.setFont(RoppaTheme.FONT_SMALL);
        lblLoc.setForeground(new Color(224, 206, 220));
        brandTxt.add(lblBrand);
        brandTxt.add(lblLoc);
        brandRow.add(brandTxt);

        JPanel fotoFasad = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                Shape rr = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 18, 18);
                g2.setClip(rr);
                if (fasadImg != null) {
                    RoppaTheme.gambarCover(g2, fasadImg, 0, 0, w, h);
                } else {
                    g2.setColor(RoppaTheme.PLUM_MID);
                    g2.fill(rr);
                }
                g2.setClip(null);
                g2.setColor(new Color(255, 255, 255, 55));
                g2.draw(rr);
                g2.dispose();
            }
        };
        fotoFasad.setOpaque(false);
        fotoFasad.setPreferredSize(new Dimension(320, 195));

        JPanel bawahKiri = new JPanel();
        bawahKiri.setOpaque(false);
        bawahKiri.setLayout(new BoxLayout(bawahKiri, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Sistem Pengelolaan Pesanan");
        judul.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.BOLD, 18));
        judul.setForeground(Color.WHITE);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel deskripsi = new JLabel(
                "<html>Masuk sesuai peran operasional untuk mencatat transaksi kasir, " +
                        "menyusun antrean produksi barista, dan memantau riwayat pesanan.</html>"
        );
        deskripsi.setFont(RoppaTheme.FONT_SMALL);
        deskripsi.setForeground(new Color(228, 212, 224));
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 45));
        sep.setBackground(new Color(255, 255, 255, 45));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JPanel footRow = new JPanel(new BorderLayout());
        footRow.setOpaque(false);
        footRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel fL = new JLabel("Roppa Cafe & Bakery");
        fL.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.PLAIN, 10));
        fL.setForeground(new Color(212, 194, 208));
        JLabel fR = new JLabel("Lombok 21");
        fR.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.PLAIN, 10));
        fR.setForeground(new Color(212, 194, 208));
        footRow.add(fL, BorderLayout.WEST);
        footRow.add(fR, BorderLayout.EAST);

        bawahKiri.add(judul);
        bawahKiri.add(Box.createVerticalStrut(6));
        bawahKiri.add(deskripsi);
        bawahKiri.add(Box.createVerticalStrut(14));
        bawahKiri.add(sep);
        bawahKiri.add(Box.createVerticalStrut(8));
        bawahKiri.add(footRow);

        panelKiri.add(brandRow, BorderLayout.NORTH);
        panelKiri.add(fotoFasad, BorderLayout.CENTER);
        panelKiri.add(bawahKiri, BorderLayout.SOUTH);

        JPanel panelKanan = new JPanel(new GridBagLayout());
        panelKanan.setOpaque(false);
        panelKanan.setBorder(new EmptyBorder(32, 42, 32, 42));

        JPanel formBox = new JPanel();
        formBox.setOpaque(false);
        formBox.setLayout(new BoxLayout(formBox, BoxLayout.Y_AXIS));
        formBox.setPreferredSize(new Dimension(410, 320));

        JLabel lblMasuk = new JLabel("Login Pengguna");
        lblMasuk.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.BOLD, 24));
        lblMasuk.setForeground(RoppaTheme.TEXT_DARK);
        lblMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Masukkan username dan kata sandi Anda untuk melanjutkan.");
        lblSub.setFont(RoppaTheme.FONT_BODY);
        lblSub.setForeground(RoppaTheme.TEXT_MUTED);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(RoppaTheme.FONT_BODY_BOLD);
        lblUser.setForeground(RoppaTheme.TEXT_DARK);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel wrapUser = buatInputContainer(txtUsername, null);
        wrapUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("Kata Sandi");
        lblPass.setFont(RoppaTheme.FONT_BODY_BOLD);
        lblPass.setForeground(RoppaTheme.TEXT_DARK);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        char defaultEcho = txtPassword.getEchoChar();
        JButton btnEye = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int cx = w / 2, cy = h / 2;
                int ew = 18, eh = 10;

                g2.setColor(getModel().isRollover() ? RoppaTheme.TEXT_DARK : RoppaTheme.TEXT_MUTED);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                // Kelopak mata atas dan bawah
                g2.drawArc(cx - ew / 2, cy - eh / 2, ew, eh, 0, 180);
                g2.drawArc(cx - ew / 2, cy - eh / 2, ew, eh, 180, 180);
                // Pupil
                g2.fill(new Ellipse2D.Float(cx - 2.3f, cy - 2.3f, 4.6f, 4.6f));

                // Garis silang saat kata sandi terlihat
                if (tampilPass) {
                    g2.drawLine(cx - 8, cy + 7, cx + 8, cy - 7);
                }
                g2.dispose();
            }
        };
        btnEye.setPreferredSize(new Dimension(36, 36));
        btnEye.setToolTipText("Tampilkan / sembunyikan kata sandi");
        btnEye.setContentAreaFilled(false);
        btnEye.setBorderPainted(false);
        btnEye.setFocusPainted(false);
        btnEye.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEye.addActionListener(e -> {
            tampilPass = !tampilPass;
            txtPassword.setEchoChar(tampilPass ? (char) 0 : defaultEcho);
            btnEye.repaint();
        });

        JPanel wrapPass = buatInputContainer(txtPassword, btnEye);
        wrapPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setPreferredSize(new Dimension(410, 42));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblStatus.setFont(RoppaTheme.FONT_SMALL);
        lblStatus.setForeground(new Color(176, 38, 38));
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        formBox.add(lblMasuk);
        formBox.add(Box.createVerticalStrut(4));
        formBox.add(lblSub);
        formBox.add(Box.createVerticalStrut(22));
        formBox.add(lblUser);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(wrapUser);
        formBox.add(Box.createVerticalStrut(14));
        formBox.add(lblPass);
        formBox.add(Box.createVerticalStrut(6));
        formBox.add(wrapPass);
        formBox.add(Box.createVerticalStrut(20));
        formBox.add(btnLogin);
        formBox.add(Box.createVerticalStrut(10));
        formBox.add(lblStatus);

        panelKanan.add(formBox);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.42;
        shell.add(panelKiri, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.58;
        shell.add(panelKanan, gbc);

        bg.add(shell);
        setContentPane(bg);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
    }

    private JPanel buatInputContainer(JTextField field, JButton rightBtn) {
        field.setFont(RoppaTheme.FONT_BODY);
        field.setOpaque(false);
        field.setForeground(RoppaTheme.TEXT_DARK);
        field.setBorder(new EmptyBorder(8, 12, 8, 8));

        JPanel box = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(RoppaTheme.SURFACE_TINT);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(RoppaTheme.BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        box.setOpaque(false);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        box.setPreferredSize(new Dimension(410, 40));
        box.add(field, BorderLayout.CENTER);
        if (rightBtn != null) {
            box.add(rightBtn, BorderLayout.EAST);
        }
        return box;
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Username dan kata sandi wajib diisi.");
            return;
        }

        btnLogin.setEnabled(false);
        lblStatus.setForeground(RoppaTheme.TEXT_MUTED);
        lblStatus.setText("Memverifikasi akun...");

        try {
            Pengguna pengguna = penggunaDAO.login(username, password);
            if (pengguna == null) {
                lblStatus.setForeground(new Color(176, 38, 38));
                lblStatus.setText("Username/kata sandi salah atau akun nonaktif.");
                btnLogin.setEnabled(true);
                return;
            }

            dispose();
            if (pengguna instanceof Owner owner) {
                new OwnerDashboardFrame(owner).setVisible(true);
            } else if (pengguna instanceof Kasir kasir) {
                new KasirDashboardFrame(kasir).setVisible(true);
            } else if (pengguna instanceof Barista barista) {
                new BaristaDashboardFrame(barista).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null, "Peran tidak dikenali: " + pengguna.getPeran());
            }
        } catch (SQLException ex) {
            lblStatus.setForeground(new Color(176, 38, 38));
            lblStatus.setText("Gagal koneksi database.");
            btnLogin.setEnabled(true);
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}