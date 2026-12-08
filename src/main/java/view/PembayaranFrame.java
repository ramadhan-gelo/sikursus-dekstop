package view;

import dao.PembayaranDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

public class PembayaranFrame extends JFrame {

    private JTable tblPembayaran;
    private DefaultTableModel tableModel;
    private JButton btnCetakKuitansi;
    private JButton btnRefresh;
    private final PembayaranDAO pembayaranDAO = new PembayaranDAO();

    public PembayaranFrame() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setTitle("Data Pembayaran Kursus");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("DAFTAR TRANSAKSI PEMBAYARAN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 14, 4, 14));
        add(lblTitle, BorderLayout.NORTH);

        String[] columns = {
            "ID", "Nama Peserta", "NIM", "Kursus", "Kelas",
            "Tanggal", "Nominal", "Metode", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPembayaran = new JTable(tableModel);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.setRowHeight(24);
        add(new JScrollPane(tblPembayaran), BorderLayout.CENTER);

        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnRefresh = new JButton("Refresh");
        btnCetakKuitansi = new JButton("Cetak Kuitansi");

        btnRefresh.addActionListener(e -> loadData());
        btnCetakKuitansi.addActionListener(e -> cetakKuitansiTerpilih());

        panelButton.add(btnRefresh);
        panelButton.add(btnCetakKuitansi);
        add(panelButton, BorderLayout.SOUTH);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Object[]> rows = pembayaranDAO.getAllPembayaran();
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat data pembayaran: " + ex.getMessage());
        }
    }

    private void cetakKuitansiTerpilih() {
        int selectedRow = tblPembayaran.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu pembayaran pada tabel terlebih dahulu!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idPembayaran = Integer.parseInt(tblPembayaran.getValueAt(selectedRow, 0).toString());
        ReportService.cetakKuitansiPembayaran(idPembayaran);
    }
}