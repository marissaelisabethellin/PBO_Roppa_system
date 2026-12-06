package com.roppa.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;

public final class RoppaTheme {
    public static final Color BG_CANVAS = new Color(251, 245, 248);
    public static final Color PLUM_DARK = new Color(58, 22, 49);
    public static final Color PLUM_MID = new Color(76, 31, 65);
    public static final Color PLUM_ACCENT = new Color(61, 21, 52);
    public static final Color PLUM_SOFT = new Color(246, 238, 244);
    public static final Color SURFACE_TINT = new Color(252, 248, 251);
    public static final Color BORDER_LIGHT = new Color(233, 221, 230);
    public static final Color TEXT_DARK = new Color(28, 23, 27);
    public static final Color TEXT_MUTED = new Color(118, 108, 116);

    public static final String FONT_FAMILY = "SansSerif";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 21);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_BADGE = new Font(FONT_FAMILY, Font.BOLD, 10);

    private RoppaTheme() {
    }

    public static void terapkanFontGlobal() {
        for (Object key : UIManager.getDefaults().keySet()) {
            Object val = UIManager.getDefaults().get(key);
            if (val instanceof Font f) {
                UIManager.put(key, new Font(FONT_FAMILY, f.getStyle(), f.getSize()));
            }
        }
    }

    public static Image muatGambarAset(String namaFile) {
        String[] kandidatPath = {
                "assets" + File.separator + namaFile,
                "D:\\SistemPengelolaanRoppa\\assets\\" + namaFile
        };
        for (String path : kandidatPath) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                if (icon.getIconWidth() > 0) {
                    return icon.getImage();
                }
            }
        }
        URL res = RoppaTheme.class.getResource("/assets/" + namaFile);
        if (res != null) {
            ImageIcon icon = new ImageIcon(res);
            if (icon.getIconWidth() > 0) {
                return icon.getImage();
            }
        }
        return null;
    }

    public static void gambarCover(Graphics2D g2, Image img, int x, int y, int width, int height) {
        if (img == null || width <= 0 || height <= 0) return;
        int iw = img.getWidth(null);
        int ih = img.getHeight(null);
        if (iw <= 0 || ih <= 0) return;

        double scale = Math.max((double) width / iw, (double) height / ih);
        int drawW = (int) Math.ceil(iw * scale);
        int drawH = (int) Math.ceil(ih * scale);
        int drawX = x + (width - drawW) / 2;
        int drawY = y + (height - drawH) / 2;

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(img, drawX, drawY, drawW, drawH, null);
    }

    public static JPanel buatLogoBulat(int ukuran, boolean borderPutih) {
        final Image logoImg = muatGambarAset("logo_brand.jpeg");
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int pad = 1;
                int d = ukuran - 2;
                Shape clip = new Ellipse2D.Float(pad, pad, d, d);
                g2.setClip(clip);
                if (logoImg != null) {
                    gambarCover(g2, logoImg, pad, pad, d, d);
                } else {
                    g2.setColor(new Color(245, 236, 243));
                    g2.fill(clip);
                    g2.setColor(PLUM_DARK);
                    g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 9));
                    FontMetrics fm = g2.getFontMetrics();
                    String t = "ROPPA";
                    g2.drawString(t, (ukuran - fm.stringWidth(t)) / 2, (ukuran + fm.getAscent()) / 2 - 2);
                }
                g2.setClip(null);
                g2.setColor(borderPutih ? new Color(255, 255, 255, 190) : BORDER_LIGHT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(pad, pad, d, d);
                g2.dispose();
            }
        };
        p.setPreferredSize(new Dimension(ukuran, ukuran));
        p.setMinimumSize(new Dimension(ukuran, ukuran));
        p.setMaximumSize(new Dimension(ukuran, ukuran));
        p.setOpaque(false);
        return p;
    }

    public static JPanel buatCard(int top, int left, int bottom, int right) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 16, 16));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(top, left, bottom, right));
        return p;
    }

    public static JPanel buatSubCard(Color bg, int top, int left, int bottom, int right) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(top, left, bottom, right));
        return p;
    }

    public static JButton buatTombolPrimer(String teks) {
        JButton btn = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = !isEnabled()
                        ? new Color(175, 155, 170)
                        : (getModel().isPressed() ? PLUM_DARK : (getModel().isRollover() ? PLUM_MID : PLUM_ACCENT));
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton buatTombolSekunder(String teks) {
        JButton btn = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? PLUM_SOFT : Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(TEXT_DARK);
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton buatTombolNav(String teks, Integer badgeAngka) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                boolean aktif = Boolean.TRUE.equals(getClientProperty("aktif"));
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (aktif) {
                    g2.setColor(PLUM_ACCENT);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                } else if (getModel().isRollover()) {
                    g2.setColor(PLUM_SOFT);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setLayout(new BorderLayout(8, 0));
        JLabel lbl = new JLabel(teks);
        lbl.setFont(FONT_BODY_BOLD);
        btn.putClientProperty("navLabel", lbl);
        btn.add(lbl, BorderLayout.CENTER);

        if (badgeAngka != null) {
            JLabel b = new JLabel(String.valueOf(badgeAngka), SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(224, 236, 255));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            b.setFont(FONT_BADGE);
            b.setForeground(new Color(28, 78, 163));
            b.setPreferredSize(new Dimension(22, 20));
            btn.putClientProperty("navBadge", b);
            btn.add(b, BorderLayout.EAST);
        }

        btn.setBorder(new EmptyBorder(10, 12, 10, 12));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(200, 40));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void setNavAktif(JButton btn, boolean aktif) {
        btn.putClientProperty("aktif", aktif);
        Object lblObj = btn.getClientProperty("navLabel");
        if (lblObj instanceof JLabel lbl) {
            lbl.setForeground(aktif ? Color.WHITE : TEXT_DARK);
        }
        btn.repaint();
    }

    public static void updateNavBadge(JButton btn, int nilai) {
        Object bObj = btn.getClientProperty("navBadge");
        if (bObj instanceof JLabel b) {
            b.setText(String.valueOf(nilai));
            b.repaint();
        }
    }

    public static JPanel buatSidebar(String namaTampil, String username, String peranLabel,
                                     JPanel menuPanel, JPanel infoCard, Runnable onLogout) {
        terapkanFontGlobal();

        JPanel sidebar = new JPanel(new BorderLayout(0, 12));
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(242, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_LIGHT),
                new EmptyBorder(18, 16, 14, 16)
        ));

        JPanel topBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topBrand.setOpaque(false);
        topBrand.add(buatLogoBulat(42, false));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel lblTitle = new JLabel("ROPPA");
        lblTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 17));
        lblTitle.setForeground(TEXT_DARK);
        JLabel lblSub = new JLabel("Lombok 21 · Order & Queue");
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(TEXT_MUTED);
        brandText.add(lblTitle);
        brandText.add(lblSub);
        topBrand.add(brandText);

        menuPanel.setOpaque(false);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));

        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.setOpaque(false);
        tengah.add(menuPanel, BorderLayout.NORTH);
        if (infoCard != null) {
            tengah.add(infoCard, BorderLayout.SOUTH);
        }

        JPanel bottomUser = new JPanel(new BorderLayout(8, 0));
        bottomUser.setOpaque(false);
        bottomUser.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_LIGHT),
                new EmptyBorder(12, 2, 0, 2)
        ));

        String inisial = namaTampil == null || namaTampil.isBlank()
                ? "RP"
                : namaTampil.trim().substring(0, Math.min(2, namaTampil.trim().length())).toUpperCase();
        JLabel avatar = new JLabel(inisial, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PLUM_ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(FONT_SMALL);
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(32, 32));

        JPanel userText = new JPanel();
        userText.setOpaque(false);
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        JLabel lblNama = new JLabel(namaTampil + " (" + peranLabel + ")");
        lblNama.setFont(FONT_BODY_BOLD);
        lblNama.setForeground(TEXT_DARK);
        JLabel lblHandle = new JLabel("@" + username + " · aktif");
        lblHandle.setFont(new Font(FONT_FAMILY, Font.PLAIN, 10));
        lblHandle.setForeground(TEXT_MUTED);
        userText.add(lblNama);
        userText.add(lblHandle);

        JButton btnLogout = buatTombolSekunder("Keluar");
        btnLogout.setBorder(new EmptyBorder(5, 9, 5, 9));
        btnLogout.addActionListener(e -> onLogout.run());

        bottomUser.add(avatar, BorderLayout.WEST);
        bottomUser.add(userText, BorderLayout.CENTER);
        bottomUser.add(btnLogout, BorderLayout.EAST);

        sidebar.add(topBrand, BorderLayout.NORTH);
        sidebar.add(tengah, BorderLayout.CENTER);
        sidebar.add(bottomUser, BorderLayout.SOUTH);
        return sidebar;
    }

    public static JPanel buatKartuStrukturSidebar(String judul, String ringkasanHtml) {
        JPanel box = buatSubCard(SURFACE_TINT, 12, 12, 12, 12);
        box.setLayout(new BorderLayout(0, 6));
        JLabel lbl = new JLabel(judul);
        lbl.setFont(FONT_BODY_BOLD);
        lbl.setForeground(TEXT_DARK);
        JLabel isi = new JLabel("<html>" + ringkasanHtml + "</html>");
        isi.setFont(FONT_SMALL);
        isi.setForeground(TEXT_MUTED);
        box.add(lbl, BorderLayout.NORTH);
        box.add(isi, BorderLayout.CENTER);
        return box;
    }

    public static void gayaTabel(JTable table, int rowHeight) {
        table.setRowHeight(rowHeight);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(PLUM_SOFT);
        table.setSelectionForeground(TEXT_DARK);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setBackground(PLUM_SOFT);
        header.setForeground(TEXT_MUTED);
        header.setFont(FONT_BADGE);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT));

        DefaultTableCellRenderer cellPad = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                c.setFont(FONT_BODY);
                if (c instanceof JComponent jc) {
                    jc.setBorder(new EmptyBorder(4, 10, 4, 10));
                }
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellPad);
        }
    }

    public static void pasangBadgeRenderer(JTable table, int kolom) {
        table.getColumnModel().getColumn(kolom).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(FONT_BADGE);
                lbl.setOpaque(true);
                lbl.setBorder(new EmptyBorder(3, 8, 3, 8));

                String t = val == null ? "" : String.valueOf(val).trim();
                if ("BARU".equalsIgnoreCase(t)) {
                    lbl.setBackground(new Color(224, 236, 255));
                    lbl.setForeground(new Color(28, 78, 163));
                } else if ("DIPROSES".equalsIgnoreCase(t)) {
                    lbl.setBackground(new Color(255, 243, 205));
                    lbl.setForeground(new Color(146, 92, 0));
                } else if ("SELESAI".equalsIgnoreCase(t) || "Aktif".equalsIgnoreCase(t) || "true".equalsIgnoreCase(t)) {
                    lbl.setBackground(new Color(214, 245, 227));
                    lbl.setForeground(new Color(20, 110, 58));
                } else if ("KUE".equalsIgnoreCase(t)) {
                    lbl.setBackground(new Color(255, 237, 224));
                    lbl.setForeground(new Color(168, 72, 18));
                } else if ("MINUMAN".equalsIgnoreCase(t)) {
                    lbl.setBackground(new Color(235, 244, 255));
                    lbl.setForeground(new Color(32, 86, 158));
                } else if ("OWNER".equalsIgnoreCase(t)) {
                    lbl.setBackground(PLUM_SOFT);
                    lbl.setForeground(PLUM_ACCENT);
                } else if ("KASIR".equalsIgnoreCase(t)) {
                    lbl.setBackground(new Color(235, 244, 255));
                    lbl.setForeground(new Color(32, 86, 158));
                } else if ("BARISTA".equalsIgnoreCase(t)) {
                    lbl.setBackground(new Color(243, 236, 255));
                    lbl.setForeground(new Color(98, 45, 158));
                } else {
                    lbl.setBackground(new Color(242, 242, 246));
                    lbl.setForeground(TEXT_MUTED);
                }
                return lbl;
            }
        });
    }

    public static JLabel buatBadge(String teks, Color bg, Color fg) {
        JLabel lbl = new JLabel(teks);
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setFont(FONT_BADGE);
        lbl.setBorder(new EmptyBorder(4, 10, 4, 10));
        return lbl;
    }

    public static String formatRupiah(double nilai) {
        return "Rp" + String.format("%,.0f", nilai);
    }
}