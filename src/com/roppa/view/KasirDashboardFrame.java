package com.roppa.view;

import com.roppa.dao.PesananDAO;
import com.roppa.dao.ProdukDAO;
import com.roppa.enums.KategoriProduk;
import com.roppa.enums.StatusPesanan;
import com.roppa.model.DetailPesanan;
import com.roppa.model.Kasir;
import com.roppa.model.Pesanan;
import com.roppa.model.Produk;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class KasirDashboardFrame extends JFrame {
    private final Kasir kasir;
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final PesananDAO pesananDAO = new PesananDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private JButton navInput;
    private JButton navPantau;

    private List<Produk> produkAktif = new ArrayList<>();
    private final JPanel gridProduk = new JPanel(new GridLayout(0, 2, 12, 12));
    private final JTextField txtCariProduk = new JTextField(18);
    private String filterKat = "SEMUA";

    private final JTextField txtMeja = new JTextField();
    private final List<DetailPesanan> keranjang = new ArrayList<>();
    private final JPanel listKeranjang = new JPanel();
    private final JLabel lblItemBadge = RoppaTheme.buatBadge("0 Item", RoppaTheme.PLUM_SOFT, RoppaTheme.PLUM_ACCENT);
    private final JLabel lblTotalPorsi = new JLabel("0 porsi");
    private final JLabel lblTotalBayar = new JLabel("Rp0");

    private List<Pesanan> pesananHariIni = new ArrayList<>();
    private final JTextField txtCariOrder = new JTextField(20);
    private String filterStatus = "SEMUA";
    private final JPanel panelSelesai = new JPanel();
    private final JPanel panelAntrean = new JPanel();
    private final JLabel badgeSiap = RoppaTheme.buatBadge("Siap Diambil: 0", new Color(214, 245, 227), new Color(20, 110, 58));
    private final JLabel badgeProses = RoppaTheme.buatBadge("Diproses: 0", new Color(255, 243, 205), new Color(146, 92, 0));
    private final JLabel badgeBaru = RoppaTheme.buatBadge("Baru: 0", new Color(224, 236, 255), new Color(28, 78, 163));

    public KasirDashboardFrame(Kasir kasir) {
        this.kasir = kasir;
        RoppaTheme.terapkanFontGlobal();
        setTitle("Roppa POS - Kasir (" + kasir.getNama() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        initComponents();
        muatProduk();
        muatPesanan();
        pilihHalaman("INPUT", navInput);
        mulaiAutoRefresh();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(RoppaTheme.BG_CANVAS);

        JPanel menu = new JPanel();
        navInput = RoppaTheme.buatTombolNav("Input Pesanan Kasir", null);
        navPantau = RoppaTheme.buatTombolNav("Pantau Status", 0);
        navInput.addActionListener(e -> pilihHalaman("INPUT", navInput));
        navPantau.addActionListener(e -> {
            muatPesanan();
            pilihHalaman("PANTAU", navPantau);
        });
        menu.add(navInput);
        menu.add(Box.createVerticalStrut(6));
        menu.add(navPantau);

        JPanel sidebar = RoppaTheme.buatSidebar(
                kasir.getNama(), kasir.getUsername(), "KASIR", menu, null,
                () -> {
                    dispose();
                    new LoginFrame().setVisible(true);
                }
        );

        cards.setOpaque(false);
        cards.add(buatHalamanInput(), "INPUT");
        cards.add(buatHalamanPantau(), "PANTAU");

        root.add(sidebar, BorderLayout.WEST);
        root.add(cards, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void pilihHalaman(String key, JButton aktif) {
        RoppaTheme.setNavAktif(navInput, aktif == navInput);
        RoppaTheme.setNavAktif(navPantau, aktif == navPantau);
        cardLayout.show(cards, key);
    }

    private JPanel buatHalamanInput() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(RoppaTheme.BG_CANVAS);
        page.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JPanel tBox = new JPanel();
        tBox.setOpaque(false);
        tBox.setLayout(new BoxLayout(tBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Form Input Pesanan Baru oleh Kasir");
        title.setFont(RoppaTheme.FONT_TITLE);
        title.setForeground(RoppaTheme.TEXT_DARK);
        JLabel sub = new JLabel("Pencatatan transaksi pesanan untuk dikirim langsung ke antrean digital Barista.");
        sub.setFont(RoppaTheme.FONT_BODY);
        sub.setForeground(RoppaTheme.TEXT_MUTED);
        tBox.add(title);
        tBox.add(Box.createVerticalStrut(2));
        tBox.add(sub);

        JPanel kananHead = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananHead.setOpaque(false);
        kananHead.add(RoppaTheme.buatBadge("Status: BARU", new Color(224, 236, 255), new Color(28, 78, 163)));
        JButton btnPantau = RoppaTheme.buatTombolSekunder("Pantau Status");
        btnPantau.addActionListener(e -> {
            muatPesanan();
            pilihHalaman("PANTAU", navPantau);
        });
        kananHead.add(btnPantau);

        head.add(tBox, BorderLayout.WEST);
        head.add(kananHead, BorderLayout.EAST);

        JPanel meta = RoppaTheme.buatCard(12, 16, 12, 16);
        meta.setLayout(new GridLayout(1, 4, 14, 0));
        meta.add(buatBoxMeta("Nomor Pesanan", "Otomatis (RPP-...)", false, null));
        meta.add(buatBoxMeta("Waktu Pemesanan", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) + " WIB", false, null));
        meta.add(buatBoxMeta("Nama / Meja Pelanggan", "Contoh: Meja 04 / Budi", true, txtMeja));
        meta.add(buatBoxMeta("Kasir Bertugas", kasir.getNama() + " (ID #" + kasir.getIdPengguna() + ")", false, null));

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.setOpaque(false);
        atas.add(head, BorderLayout.NORTH);
        atas.add(meta, BorderLayout.CENTER);

        JPanel katalog = RoppaTheme.buatCard(14, 16, 14, 16);
        katalog.setLayout(new BorderLayout(0, 10));

        JPanel barCari = new JPanel(new BorderLayout(8, 0));
        barCari.setOpaque(false);
        txtCariProduk.setPreferredSize(new Dimension(220, 32));
        txtCariProduk.addActionListener(e -> renderProduk());

        JPanel fKat = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        fKat.setOpaque(false);
        JButton bAll = RoppaTheme.buatTombolSekunder("Semua");
        JButton bKue = RoppaTheme.buatTombolSekunder("KUE");
        JButton bMin = RoppaTheme.buatTombolSekunder("MINUMAN");
        bAll.addActionListener(e -> { filterKat = "SEMUA"; renderProduk(); });
        bKue.addActionListener(e -> { filterKat = "KUE"; renderProduk(); });
        bMin.addActionListener(e -> { filterKat = "MINUMAN"; renderProduk(); });
        fKat.add(bAll);
        fKat.add(bKue);
        fKat.add(bMin);

        barCari.add(txtCariProduk, BorderLayout.WEST);
        barCari.add(fKat, BorderLayout.EAST);

        gridProduk.setOpaque(false);
        JScrollPane spProduk = new JScrollPane(gridProduk);
        spProduk.setBorder(null);
        spProduk.setOpaque(false);
        spProduk.getViewport().setOpaque(false);

        katalog.add(barCari, BorderLayout.NORTH);
        katalog.add(spProduk, BorderLayout.CENTER);

        JPanel detail = RoppaTheme.buatCard(14, 16, 14, 16);
        detail.setLayout(new BorderLayout(0, 10));
        detail.setPreferredSize(new Dimension(390, 0));

        JPanel detHead = new JPanel(new BorderLayout());
        detHead.setOpaque(false);
        JLabel detTitle = new JLabel("Detail Pesanan");
        detTitle.setFont(RoppaTheme.FONT_SECTION);
        detHead.add(detTitle, BorderLayout.WEST);
        detHead.add(lblItemBadge, BorderLayout.EAST);

        listKeranjang.setOpaque(false);
        listKeranjang.setLayout(new BoxLayout(listKeranjang, BoxLayout.Y_AXIS));
        JScrollPane spKeranjang = new JScrollPane(listKeranjang);
        spKeranjang.setBorder(null);
        spKeranjang.setOpaque(false);
        spKeranjang.getViewport().setOpaque(false);

        JPanel foot = new JPanel();
        foot.setOpaque(false);
        foot.setLayout(new BoxLayout(foot, BoxLayout.Y_AXIS));

        JPanel r1 = new JPanel(new BorderLayout());
        r1.setOpaque(false);
        JLabel c1 = new JLabel("Total Item");
        c1.setForeground(RoppaTheme.TEXT_MUTED);
        lblTotalPorsi.setFont(RoppaTheme.FONT_BODY);
        r1.add(c1, BorderLayout.WEST);
        r1.add(lblTotalPorsi, BorderLayout.EAST);

        JPanel r2 = new JPanel(new BorderLayout());
        r2.setOpaque(false);
        JLabel c2 = new JLabel("Total Bayar");
        c2.setFont(RoppaTheme.FONT_BODY_BOLD);
        lblTotalBayar.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.BOLD, 19));
        lblTotalBayar.setForeground(RoppaTheme.PLUM_ACCENT);
        r2.add(c2, BorderLayout.WEST);
        r2.add(lblTotalBayar, BorderLayout.EAST);

        JPanel acts = new JPanel(new GridLayout(1, 2, 10, 0));
        acts.setOpaque(false);
        JButton btnReset = RoppaTheme.buatTombolSekunder("Reset");
        btnReset.addActionListener(e -> {
            keranjang.clear();
            txtMeja.setText("");
            refreshKeranjang();
        });
        JButton btnKirim = RoppaTheme.buatTombolPrimer("Konfirmasi Pesanan");
        btnKirim.addActionListener(e -> kirimPesanan());
        acts.add(btnReset);
        acts.add(btnKirim);

        foot.add(r1);
        foot.add(Box.createVerticalStrut(4));
        foot.add(r2);
        foot.add(Box.createVerticalStrut(12));
        foot.add(acts);

        detail.add(detHead, BorderLayout.NORTH);
        detail.add(spKeranjang, BorderLayout.CENTER);
        detail.add(foot, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout(14, 0));
        tengah.setOpaque(false);
        tengah.add(katalog, BorderLayout.CENTER);
        tengah.add(detail, BorderLayout.EAST);

        page.add(atas, BorderLayout.NORTH);
        page.add(tengah, BorderLayout.CENTER);
        return page;
    }

    private JPanel buatBoxMeta(String label, String val, boolean editable, JTextField fieldTarget) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel l = new JLabel(label);
        l.setFont(RoppaTheme.FONT_BADGE);
        l.setForeground(RoppaTheme.TEXT_MUTED);

        JTextField tf = (editable && fieldTarget != null) ? fieldTarget : new JTextField(val);
        if (!editable) {
            tf.setText(val);
            tf.setEditable(false);
            tf.setBackground(RoppaTheme.SURFACE_TINT);
        } else {
            tf.setToolTipText(val);
        }
        tf.setFont(RoppaTheme.FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RoppaTheme.BORDER_LIGHT),
                new EmptyBorder(6, 10, 6, 10)
        ));

        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(tf);
        return p;
    }

    private JPanel buatHalamanPantau() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(RoppaTheme.BG_CANVAS);
        page.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JPanel tBox = new JPanel();
        tBox.setOpaque(false);
        tBox.setLayout(new BoxLayout(tBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Pantau Status Pesanan");
        title.setFont(RoppaTheme.FONT_TITLE);
        title.setForeground(RoppaTheme.TEXT_DARK);
        JLabel sub = new JLabel("Papan pemantauan langsung untuk kasir agar penyerahan pesanan ke pelanggan tertib.");
        sub.setFont(RoppaTheme.FONT_BODY);
        sub.setForeground(RoppaTheme.TEXT_MUTED);
        tBox.add(title);
        tBox.add(Box.createVerticalStrut(2));
        tBox.add(sub);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        JButton bBaru = RoppaTheme.buatTombolPrimer("+ Input Pesanan Baru");
        bBaru.addActionListener(e -> pilihHalaman("INPUT", navInput));
        JButton bRef = RoppaTheme.buatTombolSekunder("Refresh");
        bRef.addActionListener(e -> muatPesanan());
        kanan.add(bBaru);
        kanan.add(bRef);

        head.add(tBox, BorderLayout.WEST);
        head.add(kanan, BorderLayout.EAST);

        JPanel tool = RoppaTheme.buatCard(10, 14, 10, 14);
        tool.setLayout(new BorderLayout());
        txtCariOrder.setPreferredSize(new Dimension(240, 30));
        txtCariOrder.addActionListener(e -> renderPantau());

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        badges.setOpaque(false);
        JButton bSem = RoppaTheme.buatTombolSekunder("Semua");
        bSem.addActionListener(e -> { filterStatus = "SEMUA"; renderPantau(); });
        badges.add(bSem);
        badges.add(badgeSiap);
        badges.add(badgeProses);
        badges.add(badgeBaru);

        tool.add(txtCariOrder, BorderLayout.WEST);
        tool.add(badges, BorderLayout.EAST);

        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.setOpaque(false);
        atas.add(head, BorderLayout.NORTH);
        atas.add(tool, BorderLayout.CENTER);

        JPanel cSelesai = RoppaTheme.buatCard(14, 16, 14, 16);
        cSelesai.setLayout(new BorderLayout(0, 8));
        JLabel lSel = new JLabel("Siap Diambil Pelanggan (SELESAI)");
        lSel.setFont(RoppaTheme.FONT_SECTION);
        panelSelesai.setOpaque(false);
        panelSelesai.setLayout(new BoxLayout(panelSelesai, BoxLayout.Y_AXIS));
        JScrollPane spSel = new JScrollPane(panelSelesai);
        spSel.setBorder(null);
        spSel.setOpaque(false);
        spSel.getViewport().setOpaque(false);
        cSelesai.add(lSel, BorderLayout.NORTH);
        cSelesai.add(spSel, BorderLayout.CENTER);

        JPanel cAntrean = RoppaTheme.buatCard(14, 16, 14, 16);
        cAntrean.setLayout(new BorderLayout(0, 8));
        JLabel lAnt = new JLabel("Dalam Antrean Barista (BARU & DIPROSES)");
        lAnt.setFont(RoppaTheme.FONT_SECTION);
        panelAntrean.setOpaque(false);
        panelAntrean.setLayout(new BoxLayout(panelAntrean, BoxLayout.Y_AXIS));
        JScrollPane spAnt = new JScrollPane(panelAntrean);
        spAnt.setBorder(null);
        spAnt.setOpaque(false);
        spAnt.getViewport().setOpaque(false);
        cAntrean.add(lAnt, BorderLayout.NORTH);
        cAntrean.add(spAnt, BorderLayout.CENTER);

        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 0));
        grid.setOpaque(false);
        grid.add(cSelesai);
        grid.add(cAntrean);

        page.add(atas, BorderLayout.NORTH);
        page.add(grid, BorderLayout.CENTER);
        return page;
    }

    private void muatProduk() {
        try {
            produkAktif = produkDAO.ambilProdukAktif();
            renderProduk();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat produk: " + ex.getMessage());
        }
    }

    private void renderProduk() {
        gridProduk.removeAll();
        String q = txtCariProduk.getText().trim().toLowerCase();

        for (Produk p : produkAktif) {
            boolean okKat = "SEMUA".equals(filterKat) || p.getKategori().name().equals(filterKat);
            boolean okNama = q.isEmpty() || p.getNamaProduk().toLowerCase().contains(q);
            if (!okKat || !okNama) continue;

            JPanel card = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 12, 14, 12, 14);
            card.setLayout(new BorderLayout(0, 8));
            card.setPreferredSize(new Dimension(220, 118));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel id = new JLabel("#" + p.getIdProduk());
            id.setFont(RoppaTheme.FONT_SMALL);
            id.setForeground(RoppaTheme.TEXT_MUTED);

            Color bBg = p.getKategori() == KategoriProduk.KUE ? new Color(255, 237, 224) : new Color(235, 244, 255);
            Color bFg = p.getKategori() == KategoriProduk.KUE ? new Color(168, 72, 18) : new Color(32, 86, 158);
            top.add(id, BorderLayout.WEST);
            top.add(RoppaTheme.buatBadge(p.getKategori().name(), bBg, bFg), BorderLayout.EAST);

            JLabel nama = new JLabel(p.getNamaProduk());
            nama.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.BOLD, 14));
            nama.setForeground(RoppaTheme.TEXT_DARK);

            JPanel bot = new JPanel(new BorderLayout());
            bot.setOpaque(false);
            JLabel harga = new JLabel(RoppaTheme.formatRupiah(p.getHarga()));
            harga.setFont(RoppaTheme.FONT_BODY_BOLD);
            JButton btnAdd = RoppaTheme.buatTombolSekunder("+ Tambah");
            btnAdd.setBorder(new EmptyBorder(4, 10, 4, 10));
            btnAdd.addActionListener(e -> {
                String catatan = txtMeja.getText().trim();
                keranjang.add(new DetailPesanan(p, 1, catatan.isEmpty() ? null : catatan));
                refreshKeranjang();
            });
            bot.add(harga, BorderLayout.WEST);
            bot.add(btnAdd, BorderLayout.EAST);

            card.add(top, BorderLayout.NORTH);
            card.add(nama, BorderLayout.CENTER);
            card.add(bot, BorderLayout.SOUTH);
            gridProduk.add(card);
        }

        gridProduk.revalidate();
        gridProduk.repaint();
    }

    private void refreshKeranjang() {
        listKeranjang.removeAll();
        double total = 0;
        int porsi = 0;

        for (int i = 0; i < keranjang.size(); i++) {
            final int idx = i;
            DetailPesanan d = keranjang.get(i);
            double sub = d.hitungSubtotal();
            total += sub;
            porsi += d.getJumlah();

            JPanel row = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 10, 12, 10, 12);
            row.setLayout(new BorderLayout(0, 6));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 98));

            JPanel rTop = new JPanel(new BorderLayout());
            rTop.setOpaque(false);
            JLabel nm = new JLabel(d.getProduk().getNamaProduk());
            nm.setFont(RoppaTheme.FONT_BODY_BOLD);
            JButton bDel = new JButton("x");
            bDel.setMargin(new Insets(1, 6, 1, 6));
            bDel.setFocusPainted(false);
            bDel.addActionListener(e -> {
                keranjang.remove(idx);
                refreshKeranjang();
            });
            rTop.add(nm, BorderLayout.WEST);
            rTop.add(bDel, BorderLayout.EAST);

            JLabel info = new JLabel(RoppaTheme.formatRupiah(d.getHargaSatuan()) + " / pcs · Subtotal: " + RoppaTheme.formatRupiah(sub));
            info.setFont(RoppaTheme.FONT_SMALL);
            info.setForeground(RoppaTheme.TEXT_MUTED);

            JPanel rBot = new JPanel(new BorderLayout(6, 0));
            rBot.setOpaque(false);
            JTextField note = new JTextField(d.getCatatan() == null ? "" : d.getCatatan());
            note.setFont(RoppaTheme.FONT_SMALL);
            note.addActionListener(e -> {
                String n = note.getText().trim();
                keranjang.set(idx, new DetailPesanan(d.getProduk(), d.getJumlah(), n.isEmpty() ? null : n));
                refreshKeranjang();
            });

            JPanel qty = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
            qty.setOpaque(false);
            JButton bMin = new JButton("-");
            bMin.setMargin(new Insets(1, 6, 1, 6));
            bMin.addActionListener(e -> {
                if (d.getJumlah() > 1) keranjang.set(idx, new DetailPesanan(d.getProduk(), d.getJumlah() - 1, d.getCatatan()));
                else keranjang.remove(idx);
                refreshKeranjang();
            });
            JLabel lQty = new JLabel(String.valueOf(d.getJumlah()));
            lQty.setFont(RoppaTheme.FONT_BODY_BOLD);
            JButton bPlus = new JButton("+");
            bPlus.setMargin(new Insets(1, 6, 1, 6));
            bPlus.addActionListener(e -> {
                keranjang.set(idx, new DetailPesanan(d.getProduk(), d.getJumlah() + 1, d.getCatatan()));
                refreshKeranjang();
            });
            qty.add(bMin);
            qty.add(lQty);
            qty.add(bPlus);

            rBot.add(note, BorderLayout.CENTER);
            rBot.add(qty, BorderLayout.EAST);

            row.add(rTop, BorderLayout.NORTH);
            row.add(info, BorderLayout.CENTER);
            row.add(rBot, BorderLayout.SOUTH);

            listKeranjang.add(row);
            listKeranjang.add(Box.createVerticalStrut(8));
        }

        lblItemBadge.setText(keranjang.size() + " Item");
        lblTotalPorsi.setText(porsi + " porsi");
        lblTotalBayar.setText(RoppaTheme.formatRupiah(total));

        listKeranjang.revalidate();
        listKeranjang.repaint();
    }

    private void kirimPesanan() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu produk sebelum mengirim pesanan.");
            return;
        }
        String no = "RPP-" + System.currentTimeMillis();
        Pesanan pesanan = new Pesanan(no);
        for (DetailPesanan d : keranjang) pesanan.tambahDetail(d);

        try {
            if (pesananDAO.simpanDanKirimPesanan(pesanan, kasir.getIdPengguna())) {
                JOptionPane.showMessageDialog(this, "Pesanan " + no + " berhasil dikirim ke antrean Barista.");
                keranjang.clear();
                txtMeja.setText("");
                refreshKeranjang();
                muatPesanan();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pesanan: " + ex.getMessage());
        }
    }

    private void muatPesanan() {
        try {
            pesananHariIni = pesananDAO.pantauStatusPesananKasir();
            renderPantau();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pesanan: " + ex.getMessage());
        }
    }

    private void renderPantau() {
        panelSelesai.removeAll();
        panelAntrean.removeAll();

        String q = txtCariOrder.getText().trim().toLowerCase();
        int cSel = 0, cPros = 0, cBaru = 0;

        for (Pesanan p : pesananHariIni) {
            StatusPesanan st = p.getStatusPesanan();
            if (st == StatusPesanan.SELESAI) cSel++;
            else if (st == StatusPesanan.DIPROSES) cPros++;
            else cBaru++;

            StringBuilder items = new StringBuilder();
            for (int i = 0; i < p.getDaftarDetail().size(); i++) {
                DetailPesanan d = p.getDaftarDetail().get(i);
                items.append(d.getJumlah()).append("x ").append(d.getProduk().getNamaProduk());
                if (i < p.getDaftarDetail().size() - 1) items.append(", ");
            }

            boolean okQ = q.isEmpty() || p.getNomorPesanan().toLowerCase().contains(q) || items.toString().toLowerCase().contains(q);
            boolean okS = "SEMUA".equals(filterStatus) || st.name().equals(filterStatus);
            if (!okQ || !okS) continue;

            JPanel kartu = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 12, 14, 12, 14);
            kartu.setLayout(new BorderLayout(0, 6));
            kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel no = new JLabel("#" + p.getNomorPesanan());
            no.setFont(RoppaTheme.FONT_BODY_BOLD);

            Color bg = st == StatusPesanan.SELESAI ? new Color(214, 245, 227)
                    : (st == StatusPesanan.DIPROSES ? new Color(255, 243, 205) : new Color(224, 236, 255));
            Color fg = st == StatusPesanan.SELESAI ? new Color(20, 110, 58)
                    : (st == StatusPesanan.DIPROSES ? new Color(146, 92, 0) : new Color(28, 78, 163));
            top.add(no, BorderLayout.WEST);
            top.add(RoppaTheme.buatBadge(st.name(), bg, fg), BorderLayout.EAST);

            JLabel it = new JLabel(items.toString());
            it.setFont(RoppaTheme.FONT_BODY);
            JLabel tot = new JLabel("Total: " + RoppaTheme.formatRupiah(p.hitungTotal()));
            tot.setFont(RoppaTheme.FONT_SMALL);
            tot.setForeground(RoppaTheme.TEXT_MUTED);

            kartu.add(top, BorderLayout.NORTH);
            kartu.add(it, BorderLayout.CENTER);
            kartu.add(tot, BorderLayout.SOUTH);

            if (st == StatusPesanan.SELESAI) {
                panelSelesai.add(kartu);
                panelSelesai.add(Box.createVerticalStrut(8));
            } else {
                panelAntrean.add(kartu);
                panelAntrean.add(Box.createVerticalStrut(8));
            }
        }

        badgeSiap.setText("Siap Diambil: " + cSel);
        badgeProses.setText("Diproses: " + cPros);
        badgeBaru.setText("Baru: " + cBaru);
        RoppaTheme.updateNavBadge(navPantau, cPros + cBaru);

        panelSelesai.revalidate();
        panelSelesai.repaint();
        panelAntrean.revalidate();
        panelAntrean.repaint();
    }

    private void mulaiAutoRefresh() {
        new Timer(5000, e -> {
            if (isDisplayable()) muatPesanan();
        }).start();
    }
}