package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

    public static void tampilkanLaporanPeserta() {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_peserta.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException("File /report/laporan_peserta.jasper tidak ditemukan");
            }

            JasperPrint print = JasperFillManager.fillReport(reportStream, null, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data laporan peserta tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal mencetak laporan peserta: " + ex.getMessage());
        }
    }

    public static void cetakPendaftaran(int idPendaftaran) {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pendaftaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException("File /report/laporan_pendaftaran.jasper tidak ditemukan");
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PENDAFTARAN", idPendaftaran);

            JasperPrint print = JasperFillManager.fillReport(reportStream, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data laporan tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal mencetak laporan: " + ex.getMessage());
        }
    }

    public static void cetakLaporanPembayaran(Date tanggalAwal, Date tanggalAkhir) {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pembayaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException("File /report/laporan_pembayaran.jasper tidak ditemukan");
            }

            if (tanggalAwal == null || tanggalAkhir == null) {
                JOptionPane.showMessageDialog(null, "Tanggal awal dan tanggal akhir wajib diisi.");
                return;
            }

            if (tanggalAwal.after(tanggalAkhir)) {
                JOptionPane.showMessageDialog(null, "Tanggal awal tidak boleh lebih besar dari tanggal akhir.");
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_TANGGAL_AWAL", tanggalAwal);
            params.put("P_TANGGAL_AKHIR", tanggalAkhir);

            JasperPrint print = JasperFillManager.fillReport(reportStream, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data laporan pembayaran tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal mencetak laporan pembayaran: " + ex.getMessage());
        }
    }

    public static void cetakKuitansiPembayaran(int idPembayaran) {
        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/kuitansi_pembayaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException("File /report/kuitansi_pembayaran.jasper tidak ditemukan");
            }

            Map<String, Object> params = new HashMap<>();
            params.put("P_ID_PEMBAYARAN", idPembayaran);

            JasperPrint print = JasperFillManager.fillReport(reportStream, params, conn);

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Data kuitansi pembayaran tidak ditemukan.");
                return;
            }

            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Gagal mencetak kuitansi: " + ex.getMessage());
        }
    }
}