package com.roppa.view;

import com.roppa.dao.PesananDAO;
import com.roppa.enums.StatusPesanan;
import com.roppa.model.Barista;
import com.roppa.model.DetailPesanan;
import com.roppa.model.Pesanan;
import com.roppa.model.RiwayatStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BaristaDashboardFrame extends JFrame {
    private final Barista barista;
    private final PesananDAO pesananDAO = new PesananDAO();

    private List<Pesanan> antrean = new ArrayList<>();
    private Pesanan terpilih;

    private final KolomListPanel colBaru = new KolomListPanel();
    private final KolomListPanel colProses = new KolomListPanel();
    private final KolomListPanel colSelesai = new KolomListPanel();

    private final JLabel bBaru = RoppaTheme.buatBadge("BARU: 0", new Color(224, 236, 255), new Color(28, 78, 163));
    private final JLabel bProses = RoppaTheme.buatBadge("DIPROSES: 0", new Color(255, 243, 205), new Color(146, 92, 0));
    private final JLabel bSelesai = RoppaTheme.buatBadge("SELESAI: 0", new Color(214, 245, 227), new Color(20, 110, 58));

    private final JLabel lblNo = new JLabel("-");
    private final JLabel lblWaktu = new JLabel("-");
    private final JLabel lblStatus = RoppaTheme.buatBadge("-", RoppaTheme.PLUM_SOFT, RoppaTheme.PLUM_ACCENT);
    private final JPanel panelItem = new JPanel();
    private final JPanel panelLog = new JPanel();
    private JButton btnAksiDetail;
    private JButton navAntrean;

    public BaristaDashboardFrame(Barista barista) {
        this.barista = barista;
        RoppaTheme.terapkanFontGlobal();
        setTitle("Roppa Kitchen - Antrean Barista (" + barista.getNama() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1340, 800);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);

        initComponents();
        muatAntrean();
        mulaiAutoRefresh();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(RoppaTheme.BG_CANVAS);

        JPanel menu = new JPanel();
        navAntrean = RoppaTheme.buatTombolNav("Antrean Barista", 0);
        RoppaTheme.setNavAktif(navAntrean, true);
        menu.add(navAntrean);

        JPanel sidebar = RoppaTheme.buatSidebar(
                barista.getNama(), barista.getUsername(), "BARISTA", menu, null,
                () -> {
                    dispose();
                    new LoginFrame().setVisible(true);
                }
        );

        JPanel main = new JPanel(new BorderLayout(0, 14));
        main.setBackground(RoppaTheme.BG_CANVAS);
        main.setBorder(new EmptyBorder(18, 22, 18, 22));
        main.add(buatHeader(), BorderLayout.NORTH);
        main.add(buatKonten(), BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buatHeader() {
        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);

        JPanel tBox = new JPanel();
        tBox.setOpaque(false);
        tBox.setLayout(new BoxLayout(tBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Antrean Pesanan Barista");
        title.setFont(RoppaTheme.FONT_TITLE);
        title.setForeground(RoppaTheme.TEXT_DARK);
        JLabel sub = new JLabel("Urutan antrean digital kronologis untuk memastikan pesanan tidak tertukar saat jam ramai.");
        sub.setFont(RoppaTheme.FONT_BODY);
        sub.setForeground(RoppaTheme.TEXT_MUTED);
        tBox.add(title);
        tBox.add(Box.createVerticalStrut(2));
        tBox.add(sub);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        JButton bRef = RoppaTheme.buatTombolSekunder("Refresh");
        bRef.addActionListener(e -> muatAntrean());
        kanan.add(bBaru);
        kanan.add(bProses);
        kanan.add(bSelesai);
        kanan.add(bRef);

        head.add(tBox, BorderLayout.WEST);
        head.add(kanan, BorderLayout.EAST);
        return head;
    }

    private JPanel buatKonten() {
        JPanel board = new JPanel(new BorderLayout(14, 0));
        board.setOpaque(false);

        JPanel tigaKolom = new JPanel(new GridLayout(1, 3, 12, 0));
        tigaKolom.setOpaque(false);
        tigaKolom.add(buatKolom("BARU", new Color(28, 78, 163), colBaru));
        tigaKolom.add(buatKolom("DIPROSES", new Color(180, 100, 15), colProses));
        tigaKolom.add(buatKolom("SELESAI", new Color(20, 110, 58), colSelesai));

        JPanel kanan = new JPanel(new BorderLayout(0, 12));
        kanan.setOpaque(false);
        kanan.setPreferredSize(new Dimension(320, 0));
        kanan.add(buatRincian(), BorderLayout.CENTER);
        kanan.add(buatLog(), BorderLayout.SOUTH);

        board.add(tigaKolom, BorderLayout.CENTER);
        board.add(kanan, BorderLayout.EAST);
        return board;
    }

    private JPanel buatKolom(String judul, Color dotColor, KolomListPanel listPanel) {
        JPanel card = RoppaTheme.buatCard(14, 12, 14, 12);
        card.setLayout(new BorderLayout(0, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(0, 2, 0, 2));
        JLabel lbl = new JLabel(judul);
        lbl.setFont(RoppaTheme.FONT_SECTION);
        lbl.setForeground(RoppaTheme.TEXT_DARK);

        JLabel dot = new JLabel("●");
        dot.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.BOLD, 12));
        dot.setForeground(dotColor);

        top.add(lbl, BorderLayout.WEST);
        top.add(dot, BorderLayout.EAST);

        listPanel.setOpaque(false);
        listPanel.setBorder(new EmptyBorder(0, 0, 4, 0));

        JScrollPane sp = new JScrollPane(listPanel);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(14);

        card.add(top, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatRincian() {
        JPanel card = RoppaTheme.buatCard(14, 16, 14, 16);
        card.setLayout(new BorderLayout(0, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel t = new JLabel("Rincian Pesanan");
        t.setFont(RoppaTheme.FONT_SECTION);
        top.add(t, BorderLayout.WEST);
        top.add(lblStatus, BorderLayout.EAST);

        JPanel meta = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 10, 12, 10, 12);
        meta.setLayout(new GridLayout(2, 2, 6, 4));
        JLabel l1 = new JLabel("Nomor Pesanan");
        l1.setFont(RoppaTheme.FONT_SMALL);
        l1.setForeground(RoppaTheme.TEXT_MUTED);
        JLabel l2 = new JLabel("Waktu Masuk");
        l2.setFont(RoppaTheme.FONT_SMALL);
        l2.setForeground(RoppaTheme.TEXT_MUTED);
        lblNo.setFont(RoppaTheme.FONT_BODY_BOLD);
        lblWaktu.setFont(RoppaTheme.FONT_BODY_BOLD);
        meta.add(l1);
        meta.add(l2);
        meta.add(lblNo);
        meta.add(lblWaktu);

        panelItem.setOpaque(false);
        panelItem.setLayout(new BoxLayout(panelItem, BoxLayout.Y_AXIS));
        JScrollPane sp = new JScrollPane(panelItem);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel mid = new JPanel(new BorderLayout(0, 8));
        mid.setOpaque(false);
        mid.add(meta, BorderLayout.NORTH);
        mid.add(sp, BorderLayout.CENTER);

        btnAksiDetail = RoppaTheme.buatTombolPrimer("Perbarui Status");
        btnAksiDetail.setEnabled(false);
        btnAksiDetail.addActionListener(e -> {
            if (terpilih == null) return;
            if (terpilih.getStatusPesanan() == StatusPesanan.BARU) ubahStatus(terpilih, StatusPesanan.DIPROSES);
            else if (terpilih.getStatusPesanan() == StatusPesanan.DIPROSES) ubahStatus(terpilih, StatusPesanan.SELESAI);
        });

        card.add(top, BorderLayout.NORTH);
        card.add(mid, BorderLayout.CENTER);
        card.add(btnAksiDetail, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatLog() {
        JPanel card = RoppaTheme.buatCard(12, 16, 12, 16);
        card.setLayout(new BorderLayout(0, 6));
        card.setPreferredSize(new Dimension(0, 175));

        JLabel t = new JLabel("Log RiwayatStatus");
        t.setFont(RoppaTheme.FONT_BODY_BOLD);

        panelLog.setOpaque(false);
        panelLog.setLayout(new BoxLayout(panelLog, BoxLayout.Y_AXIS));
        JScrollPane sp = new JScrollPane(panelLog);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);

        card.add(t, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private void muatAntrean() {
        try {
            antrean = pesananDAO.pantauStatusPesananKasir();
            renderBoard();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat antrean: " + ex.getMessage());
        }
    }

    private void renderBoard() {
        colBaru.resetItems();
        colProses.resetItems();
        colSelesai.resetItems();

        int cBaru = 0, cProses = 0, cSelesai = 0;

        for (Pesanan p : antrean) {
            StatusPesanan st = p.getStatusPesanan();
            if (st == StatusPesanan.BARU) cBaru++;
            else if (st == StatusPesanan.DIPROSES) cProses++;
            else cSelesai++;

            JPanel kartu = buatKartuPesanan(p, st);
            if (st == StatusPesanan.BARU) {
                colBaru.addKartu(kartu);
            } else if (st == StatusPesanan.DIPROSES) {
                colProses.addKartu(kartu);
            } else {
                colSelesai.addKartu(kartu);
            }
        }

        colBaru.selesaiTambah();
        colProses.selesaiTambah();
        colSelesai.selesaiTambah();

        bBaru.setText("BARU: " + cBaru);
        bProses.setText("DIPROSES: " + cProses);
        bSelesai.setText("SELESAI: " + cSelesai);
        RoppaTheme.updateNavBadge(navAntrean, cBaru + cProses);

        if (terpilih != null) {
            for (Pesanan p : antrean) {
                if (p.getIdPesanan() == terpilih.getIdPesanan()) {
                    pilihPesanan(p);
                    break;
                }
            }
        } else if (!antrean.isEmpty()) {
            pilihPesanan(antrean.get(0));
        }
    }

    private JPanel buatKartuPesanan(Pesanan p, StatusPesanan st) {
        JPanel kartu = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 11, 11, 11, 11);
        kartu.setLayout(new BorderLayout(0, 8));

        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.setOpaque(false);

        JLabel no = new JLabel("#" + p.getNomorPesanan());
        no.setFont(RoppaTheme.FONT_SMALL);
        no.setForeground(RoppaTheme.TEXT_DARK);

        Color bBg = st == StatusPesanan.SELESAI ? new Color(214, 245, 227)
                : (st == StatusPesanan.DIPROSES ? new Color(255, 243, 205) : new Color(224, 236, 255));
        Color bFg = st == StatusPesanan.SELESAI ? new Color(20, 110, 58)
                : (st == StatusPesanan.DIPROSES ? new Color(146, 92, 0) : new Color(28, 78, 163));
        JLabel badge = RoppaTheme.buatBadge(st.name(), bBg, bFg);
        badge.setBorder(new EmptyBorder(2, 6, 2, 6));

        top.add(no, BorderLayout.CENTER);
        top.add(badge, BorderLayout.EAST);

        JPanel itemsBox = new JPanel();
        itemsBox.setOpaque(false);
        itemsBox.setLayout(new BoxLayout(itemsBox, BoxLayout.Y_AXIS));

        for (DetailPesanan d : p.getDaftarDetail()) {
            JPanel barisItem = new JPanel(new BorderLayout());
            barisItem.setOpaque(false);
            barisItem.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblQtyNama = new JLabel(d.getJumlah() + "x " + d.getProduk().getNamaProduk());
            lblQtyNama.setFont(RoppaTheme.FONT_BODY_BOLD);
            lblQtyNama.setForeground(RoppaTheme.TEXT_DARK);
            barisItem.add(lblQtyNama, BorderLayout.WEST);

            itemsBox.add(barisItem);

            if (d.getCatatan() != null && !d.getCatatan().isBlank()) {
                JLabel lblNote = new JLabel("Catatan: " + d.getCatatan());
                lblNote.setFont(RoppaTheme.FONT_SMALL);
                lblNote.setForeground(RoppaTheme.TEXT_MUTED);
                lblNote.setAlignmentX(Component.LEFT_ALIGNMENT);
                itemsBox.add(lblNote);
            }
            itemsBox.add(Box.createVerticalStrut(3));
        }

        JButton bAct = st == StatusPesanan.SELESAI
                ? RoppaTheme.buatTombolSekunder("Lihat Rincian")
                : RoppaTheme.buatTombolPrimer(st == StatusPesanan.BARU ? "Mulai Proses" : "Tandai Selesai");
        bAct.setBorder(new EmptyBorder(6, 10, 6, 10));
        bAct.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        bAct.addActionListener(e -> {
            pilihPesanan(p);
            if (st == StatusPesanan.BARU) ubahStatus(p, StatusPesanan.DIPROSES);
            else if (st == StatusPesanan.DIPROSES) ubahStatus(p, StatusPesanan.SELESAI);
        });

        kartu.add(top, BorderLayout.NORTH);
        kartu.add(itemsBox, BorderLayout.CENTER);
        kartu.add(bAct, BorderLayout.SOUTH);
        return kartu;
    }

    private void pilihPesanan(Pesanan p) {
        this.terpilih = p;
        lblNo.setText("#" + p.getNomorPesanan());
        lblWaktu.setText(p.getWaktuPemesanan().format(DateTimeFormatter.ofPattern("HH:mm")) + " WIB");
        lblStatus.setText(p.getStatusPesanan().name());

        panelItem.removeAll();
        for (DetailPesanan d : p.getDaftarDetail()) {
            String note = (d.getCatatan() != null && !d.getCatatan().isBlank()) ? " · " + d.getCatatan() : "";
            JPanel itemRow = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 7, 10, 7, 10);
            itemRow.setLayout(new BorderLayout(6, 0));
            itemRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            itemRow.add(new JLabel(d.getJumlah() + "x " + d.getProduk().getNamaProduk() + note), BorderLayout.CENTER);
            itemRow.add(RoppaTheme.buatBadge(d.getProduk().getKategori().name(), RoppaTheme.PLUM_SOFT, RoppaTheme.PLUM_ACCENT), BorderLayout.EAST);
            panelItem.add(itemRow);
            panelItem.add(Box.createVerticalStrut(5));
        }
        panelItem.revalidate();
        panelItem.repaint();

        if (p.getStatusPesanan() == StatusPesanan.BARU) {
            btnAksiDetail.setText("Mulai Proses Pesanan Ini");
            btnAksiDetail.setEnabled(true);
        } else if (p.getStatusPesanan() == StatusPesanan.DIPROSES) {
            btnAksiDetail.setText("Tandai Selesai");
            btnAksiDetail.setEnabled(true);
        } else {
            btnAksiDetail.setText("Pesanan Selesai");
            btnAksiDetail.setEnabled(false);
        }

        muatLog(p.getIdPesanan());
    }

    private void ubahStatus(Pesanan p, StatusPesanan statusBaru) {
        try {
            if (pesananDAO.perbaruiStatusPesanan(p.getIdPesanan(), statusBaru, barista.getIdPengguna())) {
                muatAntrean();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah status: " + ex.getMessage());
        }
    }

    private void muatLog(int idPesanan) {
        panelLog.removeAll();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        try {
            for (RiwayatStatus r : pesananDAO.ambilRiwayatStatus(idPesanan)) {
                JLabel l = new JLabel(r.getStatusLama().name() + " -> " + r.getStatusBaru().name()
                        + " · " + r.getWaktuPerubahan().format(fmt) + " WIB");
                l.setFont(RoppaTheme.FONT_SMALL);
                panelLog.add(l);
                panelLog.add(Box.createVerticalStrut(4));
            }
        } catch (SQLException ex) {
            panelLog.add(new JLabel("Gagal memuat riwayat."));
        }
        panelLog.revalidate();
        panelLog.repaint();
    }

    private void mulaiAutoRefresh() {
        new Timer(5000, e -> {
            if (isDisplayable()) muatAntrean();
        }).start();
    }

    private static class KolomListPanel extends JPanel implements Scrollable {
        private final JPanel stack = new JPanel();

        KolomListPanel() {
            setLayout(new BorderLayout());
            stack.setOpaque(false);
            stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
            add(stack, BorderLayout.NORTH);
        }

        void resetItems() {
            stack.removeAll();
        }

        void addKartu(JPanel kartu) {
            kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
            kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, kartu.getPreferredSize().height));
            stack.add(kartu);
            stack.add(Box.createVerticalStrut(10));
        }

        void selesaiTambah() {
            stack.revalidate();
            stack.repaint();
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}