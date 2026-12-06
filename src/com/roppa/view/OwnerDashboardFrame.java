package com.roppa.view;

import com.roppa.dao.PenggunaDAO;
import com.roppa.dao.PesananDAO;
import com.roppa.dao.ProdukDAO;
import com.roppa.enums.KategoriProduk;
import com.roppa.enums.Peran;
import com.roppa.enums.StatusPesanan;
import com.roppa.model.DetailPesanan;
import com.roppa.model.Kasir;
import com.roppa.model.Owner;
import com.roppa.model.Pengguna;
import com.roppa.model.Pesanan;
import com.roppa.model.Produk;
import com.roppa.model.RiwayatStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OwnerDashboardFrame extends JFrame {
    private final Owner owner;
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final PesananDAO pesananDAO = new PesananDAO();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private JButton navDashboard;
    private JButton navManajemen;
    private JButton navRiwayat;
    private JButton navBukaKasir;

    private final JLabel lblKpiPenjualan = new JLabel("Rp0");
    private final JLabel lblKpiPenjualanSub = new JLabel("0 transaksi tercatat");
    private final JLabel lblKpiBerjalan = new JLabel("0 Pesanan");
    private final JLabel lblKpiBerjalanSub = new JLabel("0 BARU · 0 DIPROSES");
    private final JLabel lblKpiTerlaris = new JLabel("-");
    private final JLabel lblKpiTerlarisSub = new JLabel("Belum ada penjualan");
    private final JLabel lblKpiStaf = new JLabel("0 Pengguna");
    private final JLabel lblKpiStafSub = new JLabel("0 akun aktif");

    private final DefaultTableModel ringkasPesananModel = new DefaultTableModel(
            new Object[]{"ID", "No. Pesanan", "Detail Item", "Total", "StatusPesanan"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRingkasPesanan = new JTable(ringkasPesananModel);

    private final DefaultTableModel ringkasRiwayatModel = new DefaultTableModel(
            new Object[]{"Pesanan", "Transisi", "Waktu"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRingkasRiwayat = new JTable(ringkasRiwayatModel);

    private final DefaultTableModel produkModel = new DefaultTableModel(
            new Object[]{"ID", "Nama Produk", "Kategori", "Harga", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRingkasProduk = new JTable(produkModel);
    private final JTable tblManProduk = new JTable(produkModel);

    private final DefaultTableModel penggunaModel = new DefaultTableModel(
            new Object[]{"ID", "Nama & Username", "Peran", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRingkasPengguna = new JTable(penggunaModel);
    private final JTable tblManPengguna = new JTable(penggunaModel);

    private final JPanel panelRingkasJual = new JPanel();
    private final JComboBox<String> cmbPeriodeJual = new JComboBox<>(new String[]{"Hari Ini", "7 Hari Terakhir", "Bulan Ini", "Semua Tanggal"});

    private final JTextField txtCariRiwayat = new JTextField(18);
    private final JComboBox<String> cmbPeriodeRiwayat = new JComboBox<>(new String[]{"Hari Ini", "7 Hari Terakhir", "Bulan Ini", "Semua Tanggal"});
    private String filterStatusRiwayat = "SEMUA";

    private final DefaultTableModel auditPesananModel = new DefaultTableModel(
            new Object[]{"ID", "Nomor & Waktu", "Kasir", "Total", "StatusPesanan"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblAuditPesanan = new JTable(auditPesananModel);
    private final JLabel lblCountAudit = new JLabel("0 transaksi");

    private final JLabel lblAuditNo = new JLabel("-");
    private final JLabel lblAuditTotal = new JLabel("Rp0");
    private final JLabel lblAuditBadge = RoppaTheme.buatBadge("-", RoppaTheme.PLUM_SOFT, RoppaTheme.PLUM_ACCENT);
    private final JPanel panelAuditItems = new JPanel();
    private final JPanel panelAuditTimeline = new JPanel();

    private List<Pesanan> semuaPesanan = new ArrayList<>();
    private List<Pengguna> semuaPengguna = new ArrayList<>();
    private List<Produk> semuaProduk = new ArrayList<>();

    public OwnerDashboardFrame(Owner owner) {
        this.owner = owner;
        RoppaTheme.terapkanFontGlobal();
        setTitle("Roppa Lombok 21 - Dashboard Owner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 800);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);

        initComponents();
        muatSemuaData();
        pilihHalaman("DASHBOARD", navDashboard);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(RoppaTheme.BG_CANVAS);

        JPanel menuPanel = new JPanel();
        navDashboard = RoppaTheme.buatTombolNav("Dashboard Owner", null);
        navManajemen = RoppaTheme.buatTombolNav("Manajemen Owner", null);
        navRiwayat = RoppaTheme.buatTombolNav("Riwayat & Audit", null);
        navBukaKasir = RoppaTheme.buatTombolNav("Kasir & Input Pesanan", 0);

        navDashboard.addActionListener(e -> pilihHalaman("DASHBOARD", navDashboard));
        navManajemen.addActionListener(e -> pilihHalaman("MANAJEMEN", navManajemen));
        navRiwayat.addActionListener(e -> pilihHalaman("RIWAYAT", navRiwayat));
        navBukaKasir.addActionListener(e -> bukaFrameKasir());

        menuPanel.add(navDashboard);
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(navManajemen);
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(navRiwayat);
        menuPanel.add(Box.createVerticalStrut(6));
        menuPanel.add(navBukaKasir);

        JPanel sidebar = RoppaTheme.buatSidebar(
                owner.getNama(), owner.getUsername(), "OWNER", menuPanel, null,
                () -> {
                    dispose();
                    new LoginFrame().setVisible(true);
                }
        );

        cards.setOpaque(false);
        cards.add(buatHalamanDashboard(), "DASHBOARD");
        cards.add(buatHalamanManajemen(), "MANAJEMEN");
        cards.add(buatHalamanRiwayat(), "RIWAYAT");

        root.add(sidebar, BorderLayout.WEST);
        root.add(cards, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void pilihHalaman(String key, JButton aktif) {
        JButton[] navs = {navDashboard, navManajemen, navRiwayat};
        for (JButton b : navs) {
            RoppaTheme.setNavAktif(b, b == aktif);
        }
        cardLayout.show(cards, key);
    }

    private void bukaFrameKasir() {
        Kasir kasirSementara = new Kasir(owner.getIdPengguna(), owner.getNama(), owner.getUsername(), "owner-pos", true);
        dispose();
        new KasirDashboardFrame(kasirSementara).setVisible(true);
    }

    private JPanel buatHalamanDashboard() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(RoppaTheme.BG_CANVAS);
        page.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JPanel tBox = new JPanel();
        tBox.setOpaque(false);
        tBox.setLayout(new BoxLayout(tBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Dashboard Operasional Roppa");
        title.setFont(RoppaTheme.FONT_TITLE);
        title.setForeground(RoppaTheme.TEXT_DARK);
        JLabel sub = new JLabel("Pemantauan pesanan berjalan, ringkasan penjualan, katalog produk, dan hak akses pengguna.");
        sub.setFont(RoppaTheme.FONT_BODY);
        sub.setForeground(RoppaTheme.TEXT_MUTED);
        tBox.add(title);
        tBox.add(Box.createVerticalStrut(2));
        tBox.add(sub);

        JPanel kananHead = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kananHead.setOpaque(false);
        JButton btnRef = RoppaTheme.buatTombolSekunder("Refresh");
        btnRef.addActionListener(e -> muatSemuaData());
        JButton btnKelola = RoppaTheme.buatTombolPrimer("Manajemen Produk & Akun");
        btnKelola.addActionListener(e -> pilihHalaman("MANAJEMEN", navManajemen));
        kananHead.add(btnRef);
        kananHead.add(btnKelola);

        head.add(tBox, BorderLayout.WEST);
        head.add(kananHead, BorderLayout.EAST);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(0, 108));
        kpiGrid.add(buatKartuKpi("Ringkas Penjualan", lblKpiPenjualan, lblKpiPenjualanSub));
        kpiGrid.add(buatKartuKpi("Pesanan Berjalan", lblKpiBerjalan, lblKpiBerjalanSub));
        kpiGrid.add(buatKartuKpi("Produk Terlaris", lblKpiTerlaris, lblKpiTerlarisSub));
        kpiGrid.add(buatKartuKpi("Akun Staf Aktif", lblKpiStaf, lblKpiStafSub));

        JPanel gridUtama = new JPanel(new GridLayout(2, 2, 14, 14));
        gridUtama.setOpaque(false);

        JPanel cardPantau = RoppaTheme.buatCard(14, 16, 14, 16);
        cardPantau.setLayout(new BorderLayout(0, 10));
        JPanel pHead = new JPanel(new BorderLayout());
        pHead.setOpaque(false);
        JPanel pTitleBox = new JPanel();
        pTitleBox.setOpaque(false);
        pTitleBox.setLayout(new BoxLayout(pTitleBox, BoxLayout.Y_AXIS));
        JLabel pTitle = new JLabel("Pantau Pesanan Berjalan");
        pTitle.setFont(RoppaTheme.FONT_SECTION);
        JLabel pSub = new JLabel("Sinkronisasi pesanan antara Kasir dan Barista");
        pSub.setFont(RoppaTheme.FONT_SMALL);
        pSub.setForeground(RoppaTheme.TEXT_MUTED);
        pTitleBox.add(pTitle);
        pTitleBox.add(pSub);
        JButton btnBukaKasir = RoppaTheme.buatTombolSekunder("+ Buka Kasir");
        btnBukaKasir.addActionListener(e -> bukaFrameKasir());
        pHead.add(pTitleBox, BorderLayout.WEST);
        pHead.add(btnBukaKasir, BorderLayout.EAST);

        RoppaTheme.gayaTabel(tblRingkasPesanan, 34);
        RoppaTheme.pasangBadgeRenderer(tblRingkasPesanan, 4);
        tblRingkasPesanan.getColumnModel().getColumn(0).setMaxWidth(48);
        cardPantau.add(pHead, BorderLayout.NORTH);
        cardPantau.add(new JScrollPane(tblRingkasPesanan), BorderLayout.CENTER);

        JPanel cardRiwayat = RoppaTheme.buatCard(14, 16, 14, 16);
        cardRiwayat.setLayout(new BorderLayout(0, 10));
        JPanel rHead = new JPanel(new BorderLayout());
        rHead.setOpaque(false);
        JLabel rTitle = new JLabel("Riwayat Perubahan Status");
        rTitle.setFont(RoppaTheme.FONT_SECTION);
        JButton btnSemuaRiwayat = RoppaTheme.buatTombolSekunder("Lihat Semua");
        btnSemuaRiwayat.addActionListener(e -> pilihHalaman("RIWAYAT", navRiwayat));
        rHead.add(rTitle, BorderLayout.WEST);
        rHead.add(btnSemuaRiwayat, BorderLayout.EAST);

        RoppaTheme.gayaTabel(tblRingkasRiwayat, 32);
        cardRiwayat.add(rHead, BorderLayout.NORTH);
        cardRiwayat.add(new JScrollPane(tblRingkasRiwayat), BorderLayout.CENTER);

        JPanel cardProduk = RoppaTheme.buatCard(14, 16, 14, 16);
        cardProduk.setLayout(new BorderLayout(0, 10));
        JPanel kHead = new JPanel(new BorderLayout());
        kHead.setOpaque(false);
        JLabel kTitle = new JLabel("Kelola Produk");
        kTitle.setFont(RoppaTheme.FONT_SECTION);
        JButton btnTambahCepat = RoppaTheme.buatTombolPrimer("+ Kelola Produk");
        btnTambahCepat.addActionListener(e -> pilihHalaman("MANAJEMEN", navManajemen));
        kHead.add(kTitle, BorderLayout.WEST);
        kHead.add(btnTambahCepat, BorderLayout.EAST);

        RoppaTheme.gayaTabel(tblRingkasProduk, 30);
        RoppaTheme.pasangBadgeRenderer(tblRingkasProduk, 2);
        RoppaTheme.pasangBadgeRenderer(tblRingkasProduk, 4);
        tblRingkasProduk.getColumnModel().getColumn(0).setMaxWidth(50);
        cardProduk.add(kHead, BorderLayout.NORTH);
        cardProduk.add(new JScrollPane(tblRingkasProduk), BorderLayout.CENTER);

        JPanel cardAkun = RoppaTheme.buatCard(14, 16, 14, 16);
        cardAkun.setLayout(new BorderLayout(0, 10));
        JPanel aHead = new JPanel(new BorderLayout());
        aHead.setOpaque(false);
        JLabel aTitle = new JLabel("Kelola Akun & Hak Akses");
        aTitle.setFont(RoppaTheme.FONT_SECTION);
        JButton btnKelolaAkun = RoppaTheme.buatTombolSekunder("+ Kelola Akun");
        btnKelolaAkun.addActionListener(e -> pilihHalaman("MANAJEMEN", navManajemen));
        aHead.add(aTitle, BorderLayout.WEST);
        aHead.add(btnKelolaAkun, BorderLayout.EAST);

        RoppaTheme.gayaTabel(tblRingkasPengguna, 30);
        RoppaTheme.pasangBadgeRenderer(tblRingkasPengguna, 2);
        RoppaTheme.pasangBadgeRenderer(tblRingkasPengguna, 3);
        tblRingkasPengguna.getColumnModel().getColumn(0).setMaxWidth(50);
        cardAkun.add(aHead, BorderLayout.NORTH);
        cardAkun.add(new JScrollPane(tblRingkasPengguna), BorderLayout.CENTER);

        gridUtama.add(cardPantau);
        gridUtama.add(cardRiwayat);
        gridUtama.add(cardProduk);
        gridUtama.add(cardAkun);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(head, BorderLayout.NORTH);
        atas.add(kpiGrid, BorderLayout.CENTER);

        page.add(atas, BorderLayout.NORTH);
        page.add(gridUtama, BorderLayout.CENTER);
        return page;
    }

    private JPanel buatKartuKpi(String judul, JLabel nilai, JLabel sub) {
        JPanel card = RoppaTheme.buatCard(14, 16, 14, 16);
        card.setLayout(new BorderLayout(0, 6));

        JLabel lblJ = new JLabel(judul);
        lblJ.setFont(RoppaTheme.FONT_SMALL);
        lblJ.setForeground(RoppaTheme.TEXT_MUTED);

        nilai.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.BOLD, 19));
        nilai.setForeground(RoppaTheme.TEXT_DARK);

        sub.setFont(RoppaTheme.FONT_SMALL);
        sub.setForeground(RoppaTheme.TEXT_MUTED);

        card.add(lblJ, BorderLayout.NORTH);
        card.add(nilai, BorderLayout.CENTER);
        card.add(sub, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatHalamanManajemen() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(RoppaTheme.BG_CANVAS);
        page.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel tBox = new JPanel();
        tBox.setOpaque(false);
        tBox.setLayout(new BoxLayout(tBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Manajemen Produk & Hak Akses");
        title.setFont(RoppaTheme.FONT_TITLE);
        JLabel sub = new JLabel("Kelola katalog produk, akun pengguna beserta peran, dan ringkasan penjualan periode.");
        sub.setFont(RoppaTheme.FONT_BODY);
        sub.setForeground(RoppaTheme.TEXT_MUTED);
        tBox.add(title);
        tBox.add(sub);

        JButton btnKembali = RoppaTheme.buatTombolSekunder("<- Kembali ke Dashboard");
        btnKembali.addActionListener(e -> pilihHalaman("DASHBOARD", navDashboard));
        head.add(tBox, BorderLayout.WEST);
        head.add(btnKembali, BorderLayout.EAST);

        JPanel formGrid = new JPanel(new GridLayout(1, 2, 14, 0));
        formGrid.setOpaque(false);

        JTextField txtPName = new JTextField(12);
        JComboBox<KategoriProduk> cmbPKat = new JComboBox<>(KategoriProduk.values());
        JTextField txtPHarga = new JTextField(8);
        JCheckBox chkPAktif = new JCheckBox("Aktif", true);
        chkPAktif.setOpaque(false);

        JButton btnPTambah = RoppaTheme.buatTombolPrimer("Tambah");
        JButton btnPUbah = RoppaTheme.buatTombolSekunder("Simpan");
        JButton btnPNon = RoppaTheme.buatTombolSekunder("Nonaktif");
        JButton btnPHapus = RoppaTheme.buatTombolSekunder("Hapus");

        JPanel fProd = RoppaTheme.buatCard(12, 14, 12, 14);
        fProd.setLayout(new GridLayout(2, 1, 0, 6));
        JPanel rP1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rP1.setOpaque(false);
        rP1.add(new JLabel("Nama:"));
        rP1.add(txtPName);
        rP1.add(cmbPKat);
        rP1.add(new JLabel("Harga:"));
        rP1.add(txtPHarga);
        rP1.add(chkPAktif);
        JPanel rP2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rP2.setOpaque(false);
        rP2.add(btnPTambah);
        rP2.add(btnPUbah);
        rP2.add(btnPNon);
        rP2.add(btnPHapus);
        fProd.add(rP1);
        fProd.add(rP2);

        JTextField txtUName = new JTextField(10);
        JTextField txtUUser = new JTextField(9);
        JPasswordField txtUPass = new JPasswordField(8);
        JComboBox<Peran> cmbUPeran = new JComboBox<>(Peran.values());
        JCheckBox chkUAktif = new JCheckBox("Aktif", true);
        chkUAktif.setOpaque(false);

        JButton btnUTambah = RoppaTheme.buatTombolPrimer("Tambah");
        JButton btnUSimpan = RoppaTheme.buatTombolSekunder("Simpan");
        JButton btnUNon = RoppaTheme.buatTombolSekunder("Nonaktif");
        JButton btnUHapus = RoppaTheme.buatTombolSekunder("Hapus");

        JPanel fUser = RoppaTheme.buatCard(12, 14, 12, 14);
        fUser.setLayout(new GridLayout(2, 1, 0, 6));
        JPanel rU1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rU1.setOpaque(false);
        rU1.add(new JLabel("Nama:"));
        rU1.add(txtUName);
        rU1.add(new JLabel("User:"));
        rU1.add(txtUUser);
        rU1.add(new JLabel("Pass:"));
        rU1.add(txtUPass);
        rU1.add(cmbUPeran);
        rU1.add(chkUAktif);
        JPanel rU2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rU2.setOpaque(false);
        rU2.add(btnUTambah);
        rU2.add(btnUSimpan);
        rU2.add(btnUNon);
        rU2.add(btnUHapus);
        fUser.add(rU1);
        fUser.add(rU2);

        formGrid.add(fProd);
        formGrid.add(fUser);

        JPanel bawah = new JPanel(new GridLayout(1, 2, 14, 0));
        bawah.setOpaque(false);

        RoppaTheme.gayaTabel(tblManProduk, 30);
        RoppaTheme.pasangBadgeRenderer(tblManProduk, 2);
        RoppaTheme.pasangBadgeRenderer(tblManProduk, 4);
        tblManProduk.getColumnModel().getColumn(0).setMaxWidth(50);

        JPanel cardKatalog = RoppaTheme.buatCard(14, 16, 14, 16);
        cardKatalog.setLayout(new BorderLayout(0, 8));
        JLabel lKat = new JLabel("Katalog Produk");
        lKat.setFont(RoppaTheme.FONT_SECTION);
        cardKatalog.add(lKat, BorderLayout.NORTH);
        cardKatalog.add(new JScrollPane(tblManProduk), BorderLayout.CENTER);

        JPanel kananStack = new JPanel(new GridLayout(2, 1, 0, 14));
        kananStack.setOpaque(false);

        RoppaTheme.gayaTabel(tblManPengguna, 30);
        RoppaTheme.pasangBadgeRenderer(tblManPengguna, 2);
        RoppaTheme.pasangBadgeRenderer(tblManPengguna, 3);
        tblManPengguna.getColumnModel().getColumn(0).setMaxWidth(50);

        JPanel cardAkunMan = RoppaTheme.buatCard(14, 16, 14, 16);
        cardAkunMan.setLayout(new BorderLayout(0, 8));
        JLabel lAkun = new JLabel("Akun & Hak Akses");
        lAkun.setFont(RoppaTheme.FONT_SECTION);
        cardAkunMan.add(lAkun, BorderLayout.NORTH);
        cardAkunMan.add(new JScrollPane(tblManPengguna), BorderLayout.CENTER);

        JPanel cardJual = RoppaTheme.buatCard(14, 16, 14, 16);
        cardJual.setLayout(new BorderLayout(0, 8));
        JPanel jHead = new JPanel(new BorderLayout());
        jHead.setOpaque(false);
        JLabel lJual = new JLabel("Ringkas Penjualan");
        lJual.setFont(RoppaTheme.FONT_SECTION);
        cmbPeriodeJual.addActionListener(e -> renderRingkasPenjualan());
        jHead.add(lJual, BorderLayout.WEST);
        jHead.add(cmbPeriodeJual, BorderLayout.EAST);

        panelRingkasJual.setOpaque(false);
        panelRingkasJual.setLayout(new BoxLayout(panelRingkasJual, BoxLayout.Y_AXIS));
        JScrollPane spJual = new JScrollPane(panelRingkasJual);
        spJual.setBorder(null);
        spJual.setOpaque(false);
        spJual.getViewport().setOpaque(false);

        cardJual.add(jHead, BorderLayout.NORTH);
        cardJual.add(spJual, BorderLayout.CENTER);

        kananStack.add(cardAkunMan);
        kananStack.add(cardJual);

        bawah.add(cardKatalog);
        bawah.add(kananStack);

        tblManProduk.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = tblManProduk.getSelectedRow();
                if (r >= 0) {
                    txtPName.setText(String.valueOf(produkModel.getValueAt(r, 1)));
                    cmbPKat.setSelectedItem(KategoriProduk.valueOf(String.valueOf(produkModel.getValueAt(r, 2))));
                    txtPHarga.setText(String.valueOf(produkModel.getValueAt(r, 3)).replaceAll("[^0-9]", ""));
                    chkPAktif.setSelected("Aktif".equals(String.valueOf(produkModel.getValueAt(r, 4))));
                }
            }
        });

        btnPTambah.addActionListener(e -> {
            try {
                String n = txtPName.getText().trim();
                KategoriProduk k = (KategoriProduk) cmbPKat.getSelectedItem();
                double h = Double.parseDouble(txtPHarga.getText().trim());
                if (n.isEmpty() || h <= 0) return;
                if (produkDAO.tambahProduk(n, k, h)) {
                    txtPName.setText("");
                    txtPHarga.setText("");
                    muatProduk();
                    perbaruiKpi();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal tambah produk: " + ex.getMessage());
            }
        });

        btnPUbah.addActionListener(e -> {
            int r = tblManProduk.getSelectedRow();
            if (r < 0) return;
            try {
                int id = (int) produkModel.getValueAt(r, 0);
                String n = txtPName.getText().trim();
                KategoriProduk k = (KategoriProduk) cmbPKat.getSelectedItem();
                double h = Double.parseDouble(txtPHarga.getText().trim());
                if (produkDAO.ubahProduk(id, n, k, h, chkPAktif.isSelected())) {
                    muatProduk();
                    perbaruiKpi();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal ubah produk: " + ex.getMessage());
            }
        });

        btnPNon.addActionListener(e -> {
            int r = tblManProduk.getSelectedRow();
            if (r < 0) return;
            try {
                if (produkDAO.nonaktifkanProduk((int) produkModel.getValueAt(r, 0))) {
                    muatProduk();
                    perbaruiKpi();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal nonaktifkan produk: " + ex.getMessage());
            }
        });

        btnPHapus.addActionListener(e -> {
            int r = tblManProduk.getSelectedRow();
            if (r < 0) return;
            try {
                if (produkDAO.hapusProduk((int) produkModel.getValueAt(r, 0))) {
                    muatProduk();
                    perbaruiKpi();
                }
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(this, "Produk sudah dipakai di pesanan. Gunakan Nonaktif.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus produk: " + ex.getMessage());
            }
        });

        tblManPengguna.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = tblManPengguna.getSelectedRow();
                if (r >= 0 && r < semuaPengguna.size()) {
                    Pengguna u = semuaPengguna.get(r);
                    txtUName.setText(u.getNama());
                    txtUUser.setText(u.getUsername());
                    cmbUPeran.setSelectedItem(u.getPeran());
                    chkUAktif.setSelected(u.isAktif());
                }
            }
        });

        btnUTambah.addActionListener(e -> {
            try {
                String n = txtUName.getText().trim();
                String u = txtUUser.getText().trim();
                String p = new String(txtUPass.getPassword());
                if (n.isEmpty() || u.isEmpty() || p.isEmpty()) return;
                if (penggunaDAO.tambahPengguna(n, u, p, (Peran) cmbUPeran.getSelectedItem())) {
                    txtUName.setText("");
                    txtUUser.setText("");
                    txtUPass.setText("");
                    muatPengguna();
                    perbaruiKpi();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal tambah akun: " + ex.getMessage());
            }
        });

        btnUSimpan.addActionListener(e -> {
            int r = tblManPengguna.getSelectedRow();
            if (r < 0 || r >= semuaPengguna.size()) return;
            Pengguna target = semuaPengguna.get(r);
            if (target.getIdPengguna() == owner.getIdPengguna() && !chkUAktif.isSelected()) {
                JOptionPane.showMessageDialog(this, "Akun aktif tidak bisa dinonaktifkan.");
                return;
            }
            try {
                if (penggunaDAO.perbaruiPengguna(target.getIdPengguna(), txtUName.getText().trim(), (Peran) cmbUPeran.getSelectedItem(), chkUAktif.isSelected())) {
                    muatPengguna();
                    perbaruiKpi();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal simpan akun: " + ex.getMessage());
            }
        });

        btnUNon.addActionListener(e -> {
            int r = tblManPengguna.getSelectedRow();
            if (r < 0 || r >= semuaPengguna.size()) return;
            Pengguna target = semuaPengguna.get(r);
            if (target.getIdPengguna() == owner.getIdPengguna()) return;
            try {
                if (penggunaDAO.nonaktifkanPengguna(target.getIdPengguna())) {
                    muatPengguna();
                    perbaruiKpi();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal nonaktifkan akun: " + ex.getMessage());
            }
        });

        btnUHapus.addActionListener(e -> {
            int r = tblManPengguna.getSelectedRow();
            if (r < 0 || r >= semuaPengguna.size()) return;
            Pengguna target = semuaPengguna.get(r);
            if (target.getIdPengguna() == owner.getIdPengguna()) return;
            try {
                if (penggunaDAO.hapusPengguna(target.getIdPengguna())) {
                    muatPengguna();
                    perbaruiKpi();
                }
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(this, "Akun terkait data pesanan. Gunakan Nonaktif.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus akun: " + ex.getMessage());
            }
        });

        JPanel atasMan = new JPanel(new BorderLayout(0, 12));
        atasMan.setOpaque(false);
        atasMan.add(head, BorderLayout.NORTH);
        atasMan.add(formGrid, BorderLayout.CENTER);

        page.add(atasMan, BorderLayout.NORTH);
        page.add(bawah, BorderLayout.CENTER);
        return page;
    }

    private JPanel buatHalamanRiwayat() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setBackground(RoppaTheme.BG_CANVAS);
        page.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel tBox = new JPanel();
        tBox.setOpaque(false);
        tBox.setLayout(new BoxLayout(tBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Riwayat Pesanan & Audit Status");
        title.setFont(RoppaTheme.FONT_TITLE);
        JLabel sub = new JLabel("Telusuri riwayat pesanan dan timeline perubahan status per transaksi.");
        sub.setFont(RoppaTheme.FONT_BODY);
        sub.setForeground(RoppaTheme.TEXT_MUTED);
        tBox.add(title);
        tBox.add(sub);

        JButton btnBack = RoppaTheme.buatTombolSekunder("<- Kembali ke Dashboard");
        btnBack.addActionListener(e -> pilihHalaman("DASHBOARD", navDashboard));
        head.add(tBox, BorderLayout.WEST);
        head.add(btnBack, BorderLayout.EAST);

        JPanel barFilter = RoppaTheme.buatCard(10, 14, 10, 14);
        barFilter.setLayout(new BorderLayout(8, 0));
        JPanel kiriF = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiriF.setOpaque(false);
        txtCariRiwayat.addActionListener(e -> renderAudit());
        cmbPeriodeRiwayat.addActionListener(e -> renderAudit());
        kiriF.add(new JLabel("Cari:"));
        kiriF.add(txtCariRiwayat);
        kiriF.add(cmbPeriodeRiwayat);

        JPanel kananF = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kananF.setOpaque(false);
        JButton bAll = RoppaTheme.buatTombolSekunder("Semua");
        JButton bBaru = RoppaTheme.buatTombolSekunder("BARU");
        JButton bPros = RoppaTheme.buatTombolSekunder("DIPROSES");
        JButton bSel = RoppaTheme.buatTombolSekunder("SELESAI");
        bAll.addActionListener(e -> { filterStatusRiwayat = "SEMUA"; renderAudit(); });
        bBaru.addActionListener(e -> { filterStatusRiwayat = "BARU"; renderAudit(); });
        bPros.addActionListener(e -> { filterStatusRiwayat = "DIPROSES"; renderAudit(); });
        bSel.addActionListener(e -> { filterStatusRiwayat = "SELESAI"; renderAudit(); });
        kananF.add(bAll);
        kananF.add(bBaru);
        kananF.add(bPros);
        kananF.add(bSel);

        barFilter.add(kiriF, BorderLayout.WEST);
        barFilter.add(kananF, BorderLayout.EAST);

        JPanel atasR = new JPanel(new BorderLayout(0, 10));
        atasR.setOpaque(false);
        atasR.add(head, BorderLayout.NORTH);
        atasR.add(barFilter, BorderLayout.CENTER);

        JPanel cardDaftar = RoppaTheme.buatCard(14, 16, 14, 16);
        cardDaftar.setLayout(new BorderLayout(0, 8));
        JPanel dHead = new JPanel(new BorderLayout());
        dHead.setOpaque(false);
        JLabel lD = new JLabel("Daftar Pesanan");
        lD.setFont(RoppaTheme.FONT_SECTION);
        lblCountAudit.setFont(RoppaTheme.FONT_SMALL);
        lblCountAudit.setForeground(RoppaTheme.TEXT_MUTED);
        dHead.add(lD, BorderLayout.WEST);
        dHead.add(lblCountAudit, BorderLayout.EAST);

        RoppaTheme.gayaTabel(tblAuditPesanan, 36);
        RoppaTheme.pasangBadgeRenderer(tblAuditPesanan, 4);
        tblAuditPesanan.getColumnModel().getColumn(0).setMaxWidth(48);
        cardDaftar.add(dHead, BorderLayout.NORTH);
        cardDaftar.add(new JScrollPane(tblAuditPesanan), BorderLayout.CENTER);

        JPanel cardAudit = RoppaTheme.buatCard(14, 16, 14, 16);
        cardAudit.setLayout(new BorderLayout(0, 10));
        cardAudit.setPreferredSize(new Dimension(410, 0));

        JPanel aTop = new JPanel(new BorderLayout());
        aTop.setOpaque(false);
        JLabel lA = new JLabel("Audit Transaksi");
        lA.setFont(RoppaTheme.FONT_SECTION);
        aTop.add(lA, BorderLayout.WEST);
        aTop.add(lblAuditBadge, BorderLayout.EAST);

        JPanel ringkasBox = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 10, 12, 10, 12);
        ringkasBox.setLayout(new GridLayout(1, 2, 10, 0));
        lblAuditNo.setFont(RoppaTheme.FONT_BODY_BOLD);
        lblAuditTotal.setFont(new Font(RoppaTheme.FONT_FAMILY, Font.BOLD, 16));
        lblAuditTotal.setForeground(RoppaTheme.PLUM_ACCENT);
        ringkasBox.add(lblAuditNo);
        ringkasBox.add(lblAuditTotal);

        panelAuditItems.setOpaque(false);
        panelAuditItems.setLayout(new BoxLayout(panelAuditItems, BoxLayout.Y_AXIS));

        panelAuditTimeline.setOpaque(false);
        panelAuditTimeline.setLayout(new BoxLayout(panelAuditTimeline, BoxLayout.Y_AXIS));

        JPanel isiAudit = new JPanel(new GridLayout(2, 1, 0, 8));
        isiAudit.setOpaque(false);
        isiAudit.add(new JScrollPane(panelAuditItems));
        isiAudit.add(new JScrollPane(panelAuditTimeline));

        JPanel tengahAudit = new JPanel(new BorderLayout(0, 8));
        tengahAudit.setOpaque(false);
        tengahAudit.add(ringkasBox, BorderLayout.NORTH);
        tengahAudit.add(isiAudit, BorderLayout.CENTER);

        cardAudit.add(aTop, BorderLayout.NORTH);
        cardAudit.add(tengahAudit, BorderLayout.CENTER);

        tblAuditPesanan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                muatDetailAuditTerpilih();
            }
        });

        JPanel splitR = new JPanel(new BorderLayout(14, 0));
        splitR.setOpaque(false);
        splitR.add(cardDaftar, BorderLayout.CENTER);
        splitR.add(cardAudit, BorderLayout.EAST);

        page.add(atasR, BorderLayout.NORTH);
        page.add(splitR, BorderLayout.CENTER);
        return page;
    }

    private void muatSemuaData() {
        muatProduk();
        muatPengguna();
        muatPesanan();
        perbaruiKpi();
        renderRingkasPenjualan();
    }

    private void muatProduk() {
        produkModel.setRowCount(0);
        try {
            semuaProduk = produkDAO.ambilSemuaProduk();
            for (Produk p : semuaProduk) {
                produkModel.addRow(new Object[]{
                        p.getIdProduk(),
                        p.getNamaProduk(),
                        p.getKategori().name(),
                        RoppaTheme.formatRupiah(p.getHarga()),
                        p.isAktif() ? "Aktif" : "Nonaktif"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat produk: " + ex.getMessage());
        }
    }

    private void muatPengguna() {
        penggunaModel.setRowCount(0);
        try {
            semuaPengguna = penggunaDAO.ambilSemuaPengguna();
            for (Pengguna u : semuaPengguna) {
                penggunaModel.addRow(new Object[]{
                        u.getIdPengguna(),
                        u.getNama() + " (@" + u.getUsername() + ")",
                        u.getPeran().name(),
                        u.isAktif() ? "Aktif" : "Nonaktif"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pengguna: " + ex.getMessage());
        }
    }

    private void muatPesanan() {
        try {
            semuaPesanan = pesananDAO.pantauStatusPesananKasir();
            ringkasPesananModel.setRowCount(0);
            ringkasRiwayatModel.setRowCount(0);

            int antreanCount = 0;
            for (Pesanan p : semuaPesanan) {
                if (p.getStatusPesanan() != StatusPesanan.SELESAI) antreanCount++;

                StringBuilder items = new StringBuilder();
                for (int i = 0; i < p.getDaftarDetail().size(); i++) {
                    DetailPesanan d = p.getDaftarDetail().get(i);
                    items.append(d.getJumlah()).append("x ").append(d.getProduk().getNamaProduk());
                    if (i < p.getDaftarDetail().size() - 1) items.append(", ");
                }

                ringkasPesananModel.addRow(new Object[]{
                        p.getIdPesanan(),
                        p.getNomorPesanan(),
                        items.toString(),
                        RoppaTheme.formatRupiah(p.hitungTotal()),
                        p.getStatusPesanan().name()
                });

                List<RiwayatStatus> logs = pesananDAO.ambilRiwayatStatus(p.getIdPesanan());
                for (RiwayatStatus rs : logs) {
                    ringkasRiwayatModel.addRow(new Object[]{
                            "#" + p.getNomorPesanan(),
                            rs.getStatusLama().name() + " -> " + rs.getStatusBaru().name(),
                            rs.getWaktuPerubahan().format(DateTimeFormatter.ofPattern("HH:mm")) + " WIB"
                    });
                }
            }
            RoppaTheme.updateNavBadge(navBukaKasir, antreanCount);
            renderAudit();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pesanan: " + ex.getMessage());
        }
    }

    private void renderAudit() {
        auditPesananModel.setRowCount(0);
        String q = txtCariRiwayat.getText().trim().toLowerCase();
        String periode = (String) cmbPeriodeRiwayat.getSelectedItem();
        LocalDate hariIni = LocalDate.now();
        int count = 0;

        for (Pesanan p : semuaPesanan) {
            LocalDate tgl = p.getWaktuPemesanan().toLocalDate();
            boolean okPeriode = switch (periode) {
                case "Semua Tanggal" -> true;
                case "7 Hari Terakhir" -> !tgl.isBefore(hariIni.minusDays(6)) && !tgl.isAfter(hariIni);
                case "Bulan Ini" -> tgl.getYear() == hariIni.getYear() && tgl.getMonth() == hariIni.getMonth();
                default -> tgl.equals(hariIni);
            };
            boolean okSt = "SEMUA".equals(filterStatusRiwayat) || p.getStatusPesanan().name().equals(filterStatusRiwayat);
            boolean okQ = q.isEmpty() || p.getNomorPesanan().toLowerCase().contains(q);
            if (!okPeriode || !okSt || !okQ) continue;

            count++;
            auditPesananModel.addRow(new Object[]{
                    p.getIdPesanan(),
                    "#" + p.getNomorPesanan() + " · " + p.getWaktuPemesanan().format(DateTimeFormatter.ofPattern("HH:mm")) + " WIB",
                    "Kasir POS",
                    RoppaTheme.formatRupiah(p.hitungTotal()),
                    p.getStatusPesanan().name()
            });
        }
        lblCountAudit.setText(count + " transaksi");
        if (auditPesananModel.getRowCount() > 0) {
            tblAuditPesanan.setRowSelectionInterval(0, 0);
            muatDetailAuditTerpilih();
        }
    }

    private void muatDetailAuditTerpilih() {
        panelAuditItems.removeAll();
        panelAuditTimeline.removeAll();
        int r = tblAuditPesanan.getSelectedRow();
        if (r < 0) return;

        int idPesanan = (int) auditPesananModel.getValueAt(r, 0);
        for (Pesanan p : semuaPesanan) {
            if (p.getIdPesanan() == idPesanan) {
                lblAuditNo.setText("#" + p.getNomorPesanan());
                lblAuditTotal.setText(RoppaTheme.formatRupiah(p.hitungTotal()));
                lblAuditBadge.setText(p.getStatusPesanan().name());

                for (DetailPesanan d : p.getDaftarDetail()) {
                    JPanel itemCard = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 8, 10, 8, 10);
                    itemCard.setLayout(new BorderLayout());
                    itemCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
                    itemCard.add(new JLabel(d.getJumlah() + "x " + d.getProduk().getNamaProduk()), BorderLayout.WEST);
                    itemCard.add(new JLabel(RoppaTheme.formatRupiah(d.hitungSubtotal())), BorderLayout.EAST);
                    panelAuditItems.add(itemCard);
                    panelAuditItems.add(Box.createVerticalStrut(6));
                }

                try {
                    for (RiwayatStatus rs : pesananDAO.ambilRiwayatStatus(idPesanan)) {
                        JPanel logCard = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 8, 10, 8, 10);
                        logCard.setLayout(new BorderLayout());
                        logCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
                        logCard.add(new JLabel(rs.getStatusLama().name() + " -> " + rs.getStatusBaru().name()), BorderLayout.WEST);
                        logCard.add(new JLabel(rs.getWaktuPerubahan().format(DateTimeFormatter.ofPattern("HH:mm")) + " WIB"), BorderLayout.EAST);
                        panelAuditTimeline.add(logCard);
                        panelAuditTimeline.add(Box.createVerticalStrut(6));
                    }
                } catch (SQLException ignored) {
                }
                break;
            }
        }
        panelAuditItems.revalidate();
        panelAuditItems.repaint();
        panelAuditTimeline.revalidate();
        panelAuditTimeline.repaint();
    }

    private void renderRingkasPenjualan() {
        panelRingkasJual.removeAll();
        String periode = (String) cmbPeriodeJual.getSelectedItem();
        LocalDate hariIni = LocalDate.now();
        Map<String, Double> omzetProduk = new LinkedHashMap<>();
        Map<String, Integer> porsiProduk = new LinkedHashMap<>();

        for (Pesanan p : semuaPesanan) {
            LocalDate tgl = p.getWaktuPemesanan().toLocalDate();
            boolean cocok = switch (periode) {
                case "Semua Tanggal" -> true;
                case "7 Hari Terakhir" -> !tgl.isBefore(hariIni.minusDays(6)) && !tgl.isAfter(hariIni);
                case "Bulan Ini" -> tgl.getYear() == hariIni.getYear() && tgl.getMonth() == hariIni.getMonth();
                default -> tgl.equals(hariIni);
            };
            if (!cocok) continue;

            for (DetailPesanan d : p.getDaftarDetail()) {
                String n = d.getProduk().getNamaProduk();
                omzetProduk.put(n, omzetProduk.getOrDefault(n, 0.0) + d.hitungSubtotal());
                porsiProduk.put(n, porsiProduk.getOrDefault(n, 0) + d.getJumlah());
            }
        }

        for (Map.Entry<String, Double> e : omzetProduk.entrySet()) {
            JPanel row = RoppaTheme.buatSubCard(RoppaTheme.SURFACE_TINT, 8, 12, 8, 12);
            row.setLayout(new BorderLayout());
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

            JPanel left = new JPanel();
            left.setOpaque(false);
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            JLabel nm = new JLabel(e.getKey());
            nm.setFont(RoppaTheme.FONT_BODY_BOLD);
            JLabel ps = new JLabel(porsiProduk.getOrDefault(e.getKey(), 0) + " porsi terjual");
            ps.setFont(RoppaTheme.FONT_SMALL);
            ps.setForeground(RoppaTheme.TEXT_MUTED);
            left.add(nm);
            left.add(ps);

            JLabel val = new JLabel(RoppaTheme.formatRupiah(e.getValue()));
            val.setFont(RoppaTheme.FONT_BODY_BOLD);

            row.add(left, BorderLayout.WEST);
            row.add(val, BorderLayout.EAST);
            panelRingkasJual.add(row);
            panelRingkasJual.add(Box.createVerticalStrut(6));
        }

        panelRingkasJual.revalidate();
        panelRingkasJual.repaint();
    }

    private void perbaruiKpi() {
        double omzet = 0;
        int berjalan = 0, baru = 0, diproses = 0;
        Map<String, Integer> porsi = new LinkedHashMap<>();

        for (Pesanan p : semuaPesanan) {
            omzet += p.hitungTotal();
            if (p.getStatusPesanan() == StatusPesanan.BARU) {
                baru++;
                berjalan++;
            } else if (p.getStatusPesanan() == StatusPesanan.DIPROSES) {
                diproses++;
                berjalan++;
            }
            for (DetailPesanan d : p.getDaftarDetail()) {
                String n = d.getProduk().getNamaProduk();
                porsi.put(n, porsi.getOrDefault(n, 0) + d.getJumlah());
            }
        }

        lblKpiPenjualan.setText(RoppaTheme.formatRupiah(omzet));
        lblKpiPenjualanSub.setText(semuaPesanan.size() + " transaksi tercatat");
        lblKpiBerjalan.setText(berjalan + " Pesanan");
        lblKpiBerjalanSub.setText(baru + " BARU · " + diproses + " DIPROSES");

        String topNama = "-";
        int topQty = 0;
        for (Map.Entry<String, Integer> e : porsi.entrySet()) {
            if (e.getValue() > topQty) {
                topQty = e.getValue();
                topNama = e.getKey();
            }
        }
        lblKpiTerlaris.setText(topNama);
        lblKpiTerlarisSub.setText(topQty > 0 ? topQty + " porsi terjual" : "Belum ada penjualan");

        int aktif = 0;
        for (Pengguna u : semuaPengguna) {
            if (u.isAktif()) aktif++;
        }
        lblKpiStaf.setText(semuaPengguna.size() + " Pengguna");
        lblKpiStafSub.setText(aktif + " akun aktif");
    }
}