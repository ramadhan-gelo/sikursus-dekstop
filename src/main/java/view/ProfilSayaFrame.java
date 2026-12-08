package view;

import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import model.User;
import util.ThemeBurgundy;
import util.UserSession;
import util.WindowManager;

/**
 * Halaman Profil Saya (Edit Profil & Ganti Password) untuk UAS I SIKURSUS Desktop.
 */
public class ProfilSayaFrame extends JFrame {

    private final User currentUser;
    private final JFrame parentDashboard;
    private final UserDAO userDAO = new UserDAO();

    private JLabel lblUsername;
    private JLabel lblRole;
    private JLabel lblStatusAkun;

    private JLabel lblFotoPreview;
    private JButton btnPilihFoto;
    private String selectedPhotoPath;

    private JTextField txtNamaLengkap;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JButton btnSimpanProfil;

    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasiPassword;
    private JButton btnGantiPassword;

    private JButton btnLogout;
    private JButton btnTutup;

    public ProfilSayaFrame() {
        this(UserSession.getCurrentUser(), null);
    }

    public ProfilSayaFrame(JFrame parentDashboard) {
        this(UserSession.getCurrentUser(), parentDashboard);
    }

    public ProfilSayaFrame(User loggedInUser, JFrame parentDashboard) {
        if (loggedInUser == null) {
            throw new IllegalArgumentException("Session user tidak ditemukan. Silakan login terlebih dahulu.");
        }
        this.currentUser = loggedInUser;
        this.parentDashboard = parentDashboard;

        setTitle("Profil Saya - SIKURSUS Desktop");
        setSize(760, 680);
        setMinimumSize(new Dimension(680, 600));
        setLocationRelativeTo(parentDashboard);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadProfileFromSessionOrDb();
    }

    private void initComponents() {
        JPanel rootPanel = new JPanel(new BorderLayout(12, 12));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        rootPanel.setBackground(ThemeBurgundy.BG_MAIN);

        JLabel lblHeader = new JLabel("PROFIL SAYA");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblHeader.setForeground(ThemeBurgundy.TEXT_PRIMARY);
        rootPanel.add(lblHeader, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(ThemeBurgundy.BG_MAIN);

        contentPanel.add(createAccountAndPhotoPanel());
        contentPanel.add(Box.createVerticalStrut(12));
        contentPanel.add(createEditProfilePanel());
        contentPanel.add(Box.createVerticalStrut(12));
        contentPanel.add(createChangePasswordPanel());

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        rootPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footerPanel.setBackground(ThemeBurgundy.BG_MAIN);

        btnLogout = new JButton("Logout");
        styleButton(btnLogout, new Color(153, 27, 27), Color.WHITE);
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });

        btnTutup = new JButton("Kembali");
        styleButton(btnTutup, ThemeBurgundy.BG_WHITE, ThemeBurgundy.TEXT_PRIMARY);
        btnTutup.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        footerPanel.add(btnLogout);
        footerPanel.add(btnTutup);
        rootPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);
    }

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setUI(new BasicButtonUI());
        button.setFont(ThemeBurgundy.FONT_BODY_BOLD);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));
    }

    private JPanel createAccountAndPhotoPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 12));
        panel.setBackground(ThemeBurgundy.BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeBurgundy.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(ThemeBurgundy.BG_WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 12);
        gbc.anchor = GridBagConstraints.WEST;

        lblUsername = new JLabel("-");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUsername.setForeground(ThemeBurgundy.TEXT_PRIMARY);

        lblRole = new JLabel("-");
        lblRole.setOpaque(true);
        lblRole.setBackground(ThemeBurgundy.BURGUNDY_SOFT_BG);
        lblRole.setForeground(ThemeBurgundy.BURGUNDY_PRIMARY);
        lblRole.setFont(ThemeBurgundy.FONT_BADGE);
        lblRole.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        lblStatusAkun = new JLabel("-");
        lblStatusAkun.setFont(ThemeBurgundy.FONT_BODY_BOLD);

        addRow(infoPanel, gbc, 0, "Username", lblUsername);
        addRow(infoPanel, gbc, 1, "Role", lblRole);
        addRow(infoPanel, gbc, 2, "Status Akun", lblStatusAkun);

        JPanel photoPanel = new JPanel(new BorderLayout(6, 6));
        photoPanel.setBackground(ThemeBurgundy.BG_WHITE);

        lblFotoPreview = new JLabel("Tidak ada foto", SwingConstants.CENTER);
        lblFotoPreview.setPreferredSize(new Dimension(112, 112));
        lblFotoPreview.setBorder(BorderFactory.createLineBorder(ThemeBurgundy.BORDER_LIGHT));
        lblFotoPreview.setFont(ThemeBurgundy.FONT_SMALL);
        lblFotoPreview.setForeground(ThemeBurgundy.TEXT_SECONDARY);

        btnPilihFoto = new JButton("Pilih Foto Profil");
        styleButton(btnPilihFoto, ThemeBurgundy.BURGUNDY_SOFT_BG, ThemeBurgundy.BURGUNDY_PRIMARY);
        btnPilihFoto.setFont(ThemeBurgundy.FONT_SMALL);
        btnPilihFoto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePilihFoto();
            }
        });

        photoPanel.add(lblFotoPreview, BorderLayout.CENTER);
        photoPanel.add(btnPilihFoto, BorderLayout.SOUTH);

        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(photoPanel, BorderLayout.EAST);
        return panel;
    }

    private JPanel createEditProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeBurgundy.BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(ThemeBurgundy.BORDER_LIGHT),
                        "Edit Profil"
                ),
                BorderFactory.createEmptyBorder(10, 14, 14, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNamaLengkap = new JTextField(26);
        txtEmail = new JTextField(26);
        txtNoHp = new JTextField(26);

        addFieldRow(panel, gbc, 0, "Nama Lengkap", txtNamaLengkap);
        addFieldRow(panel, gbc, 1, "Email", txtEmail);
        addFieldRow(panel, gbc, 2, "Nomor HP", txtNoHp);

        btnSimpanProfil = new JButton("Simpan Perubahan");
        styleButton(btnSimpanProfil, ThemeBurgundy.BURGUNDY_PRIMARY, Color.WHITE);
        btnSimpanProfil.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSimpanProfil();
            }
        });

        GridBagConstraints btnGbc = new GridBagConstraints();
        btnGbc.gridx = 1;
        btnGbc.gridy = 3;
        btnGbc.anchor = GridBagConstraints.EAST;
        btnGbc.insets = new Insets(10, 4, 0, 0);
        panel.add(btnSimpanProfil, btnGbc);

        return panel;
    }

    private JPanel createChangePasswordPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeBurgundy.BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(ThemeBurgundy.BORDER_LIGHT),
                        "Ganti Password"
                ),
                BorderFactory.createEmptyBorder(10, 14, 14, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtPasswordLama = new JPasswordField(26);
        txtPasswordBaru = new JPasswordField(26);
        txtKonfirmasiPassword = new JPasswordField(26);

        addFieldRow(panel, gbc, 0, "Password Lama", txtPasswordLama);
        addFieldRow(panel, gbc, 1, "Password Baru", txtPasswordBaru);
        addFieldRow(panel, gbc, 2, "Konfirmasi Password Baru", txtKonfirmasiPassword);

        btnGantiPassword = new JButton("Ganti Password");
        styleButton(btnGantiPassword, ThemeBurgundy.BURGUNDY_ACCENT, Color.WHITE);
        btnGantiPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleGantiPassword();
            }
        });

        GridBagConstraints btnGbc = new GridBagConstraints();
        btnGbc.gridx = 1;
        btnGbc.gridy = 3;
        btnGbc.anchor = GridBagConstraints.EAST;
        btnGbc.insets = new Insets(10, 4, 0, 0);
        panel.add(btnGantiPassword, btnGbc);

        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints base, int row, String label, JLabel valueLabel) {
        GridBagConstraints c1 = (GridBagConstraints) base.clone();
        c1.gridx = 0;
        c1.gridy = row;
        c1.weightx = 0;

        JLabel lbl = new JLabel(label + " :");
        lbl.setFont(ThemeBurgundy.FONT_SMALL);
        lbl.setForeground(ThemeBurgundy.TEXT_SECONDARY);
        panel.add(lbl, c1);

        GridBagConstraints c2 = (GridBagConstraints) base.clone();
        c2.gridx = 1;
        c2.gridy = row;
        c2.weightx = 1;
        panel.add(valueLabel, c2);
    }

    private void addFieldRow(JPanel panel, GridBagConstraints base, int row, String label, JTextField field) {
        GridBagConstraints c1 = (GridBagConstraints) base.clone();
        c1.gridx = 0;
        c1.gridy = row;
        c1.weightx = 0.25;

        JLabel lbl = new JLabel(label);
        lbl.setFont(ThemeBurgundy.FONT_SMALL);
        lbl.setForeground(ThemeBurgundy.TEXT_PRIMARY);
        panel.add(lbl, c1);

        GridBagConstraints c2 = (GridBagConstraints) base.clone();
        c2.gridx = 1;
        c2.gridy = row;
        c2.weightx = 0.75;
        panel.add(field, c2);
    }

    private void loadProfileFromSessionOrDb() {
        try {
            User fresh = userDAO.findById(currentUser.getIdUser());
            if (fresh != null) {
                currentUser.setNamaLengkap(fresh.getNamaLengkap());
                currentUser.setEmail(fresh.getEmail());
                currentUser.setNoHp(fresh.getNoHp());
                currentUser.setFotoProfil(fresh.getFotoProfil());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data profil dari database: " + ex.getMessage(),
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        }

        lblUsername.setText(currentUser.getUsername());
        lblRole.setText(" " + currentUser.getRole() + " ");
        lblStatusAkun.setText(currentUser.isAktif() ? "AKTIF" : "NONAKTIF");
        lblStatusAkun.setForeground(currentUser.isAktif()
                ? new Color(21, 128, 61) : new Color(185, 28, 28));

        txtNamaLengkap.setText(nullToEmpty(currentUser.getNamaLengkap()));
        txtEmail.setText(nullToEmpty(currentUser.getEmail()));
        txtNoHp.setText(nullToEmpty(currentUser.getNoHp()));
        selectedPhotoPath = currentUser.getFotoProfil();
        renderFotoPreview(selectedPhotoPath);
    }

    private void handlePilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                Path targetDir = Paths.get("uploads", "profile");
                Files.createDirectories(targetDir);

                String fileName = "user_" + currentUser.getIdUser() + "_" + selectedFile.getName();
                Path targetPath = targetDir.resolve(fileName);
                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                selectedPhotoPath = targetPath.toString().replace("\\", "/");
                renderFotoPreview(selectedPhotoPath);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyalin foto profil: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void renderFotoPreview(String pathStr) {
        if (pathStr == null || pathStr.trim().isEmpty()) {
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("Tidak ada foto");
            return;
        }
        File file = new File(pathStr);
        if (!file.exists()) {
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("File tidak ada");
            return;
        }
        ImageIcon icon = new ImageIcon(file.getAbsolutePath());
        Image scaled = icon.getImage().getScaledInstance(108, 108, Image.SCALE_SMOOTH);
        lblFotoPreview.setText(null);
        lblFotoPreview.setIcon(new ImageIcon(scaled));
    }

    private void handleSimpanProfil() {
        String nama = txtNamaLengkap.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama lengkap tidak boleh kosong.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtNamaLengkap.requestFocus();
            return;
        }

        currentUser.setNamaLengkap(nama);
        currentUser.setEmail(email);
        currentUser.setNoHp(noHp);
        currentUser.setFotoProfil(selectedPhotoPath);

        try {
            boolean updated = userDAO.updateProfile(currentUser);
            if (updated) {
                UserSession.setCurrentUser(currentUser);
                JOptionPane.showMessageDialog(this,
                        "Profil berhasil disimpan ke database.",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadProfileFromSessionOrDb();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Data profil tidak berubah.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan profil: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleGantiPassword() {
        char[] oldPass = txtPasswordLama.getPassword();
        char[] newPass = txtPasswordBaru.getPassword();
        char[] confirmPass = txtKonfirmasiPassword.getPassword();

        try {
            if (oldPass.length == 0) {
                JOptionPane.showMessageDialog(this,
                        "Password lama wajib diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                txtPasswordLama.requestFocus();
                return;
            }
            if (newPass.length == 0) {
                JOptionPane.showMessageDialog(this,
                        "Password baru tidak boleh kosong.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                txtPasswordBaru.requestFocus();
                return;
            }
            if (!Arrays.equals(newPass, confirmPass)) {
                JOptionPane.showMessageDialog(this,
                        "Konfirmasi password baru tidak sama.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                txtKonfirmasiPassword.requestFocus();
                return;
            }
            if (Arrays.equals(oldPass, newPass)) {
                JOptionPane.showMessageDialog(this,
                        "Password baru tidak boleh sama dengan password lama.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                txtPasswordBaru.requestFocus();
                return;
            }

            boolean validOld = userDAO.verifyPasswordById(currentUser.getIdUser(), oldPass);
            if (!validOld) {
                JOptionPane.showMessageDialog(this,
                        "Password lama salah.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                txtPasswordLama.requestFocus();
                return;
            }

            boolean updated = userDAO.updatePassword(currentUser.getIdUser(), newPass);
            if (updated) {
                clearPasswordFields();
                JOptionPane.showMessageDialog(this,
                        "Password berhasil diperbarui. Silakan Logout lalu login kembali dengan password baru.",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal memperbarui password.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Kesalahan database saat ganti password: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(oldPass, '\0');
            Arrays.fill(newPass, '\0');
            Arrays.fill(confirmPass, '\0');
        }
    }

    private void clearPasswordFields() {
        txtPasswordLama.setText("");
        txtPasswordBaru.setText("");
        txtKonfirmasiPassword.setText("");
    }

    private void handleLogout() {
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Logout dari aplikasi?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (pilihan == JOptionPane.YES_OPTION) {
            WindowManager.closeAll();
            UserSession.clear();
            dispose();
            if (parentDashboard != null) {
                parentDashboard.dispose();
            }
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    new LoginFrame().setVisible(true);
                }
            });
        }
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}