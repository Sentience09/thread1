import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class HabitThreadFrame extends JFrame {
    private JTextField txtNamaHabit;
    private JComboBox<String> cbKategori;
    private JButton btnSimpan, btnTandaiSelesai, btnHapus, btnRefresh;
    private JLabel lblStatus;
    private JTable tabelHabit;
    private DefaultTableModel tableModel;

    private final HabitDAO habitDAO;

    public HabitThreadFrame() {
        this.habitDAO = new HabitDAO();
        initComponents();
        muatDataAsync();
    }

    private void initComponents() {
        setTitle("Habit Tracker CRUD - Thread & JDBC MySQL (5C)");
        setSize(620, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(3, 2, 8, 8));
        panelForm.setBorder(new EmptyBorder(15, 15, 5, 15));

        panelForm.add(new JLabel("Nama Kebiasaan:"));
        txtNamaHabit = new JTextField();
        panelForm.add(txtNamaHabit);

        panelForm.add(new JLabel("Kategori:"));
        cbKategori = new JComboBox<>(new String[]{"Kesehatan", "Belajar", "Ibadah", "Produktivitas"});
        panelForm.add(cbKategori);

        btnSimpan = new JButton("Simpan ke Database");
        btnRefresh = new JButton("Refresh Data");
        panelForm.add(btnSimpan);
        panelForm.add(btnRefresh);

        add(panelForm, BorderLayout.NORTH);

        // PANEL TENGAH: JTable untuk menampilkan data dari ResultSet
        String[] kolom = {"ID", "Nama Kebiasaan", "Kategori", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelHabit = new JTable(tableModel);
        tabelHabit.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tabelHabit);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Kebiasaan (Database MySQL)"));

        add(scrollPane, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(5, 8));
        panelBawah.setBorder(new EmptyBorder(5, 15, 15, 15));

        JPanel panelAksiTabel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnTandaiSelesai = new JButton("Ubah Status (Selesai / Belum)");
        btnHapus = new JButton("Hapus Terpilih");
        panelAksiTabel.add(btnTandaiSelesai);
        panelAksiTabel.add(btnHapus);

        lblStatus = new JLabel("Status: Siap.");
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatus.setForeground(new Color(0, 102, 204));

        panelBawah.add(panelAksiTabel, BorderLayout.NORTH);
        panelBawah.add(lblStatus, BorderLayout.SOUTH);

        add(panelBawah, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e -> prosesSimpanHabit());
        btnRefresh.addActionListener(e -> muatDataAsync());
        btnTandaiSelesai.addActionListener(e -> prosesUbahStatus());
        btnHapus.addActionListener(e -> prosesHapusHabit());
    }

    // Mengatur status aktif/nonaktif semua tombol saat proses background berjalan
    private void setTombolAktif(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
        btnTandaiSelesai.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
    }

    // POLA: Click Handler -> Disable Button -> Show "Saving..." -> Thread -> invokeLater
    private void prosesSimpanHabit() {
        String nama = txtNamaHabit.getText().trim();
        String kategori = (String) cbKategori.getSelectedItem();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kebiasaan tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        setTombolAktif(false);
        lblStatus.setText("Status: Saving...");

        Habit habitBaru = new Habit(nama, kategori, false);
        new Thread(() -> {
            try {
                Thread.sleep(600);
                
                habitDAO.tambahHabit(habitBaru);
                List<Habit> dataTerbaru = habitDAO.ambilSemuaHabit();
                SwingUtilities.invokeLater(() -> {
                    perbaruiTabel(dataTerbaru);
                    txtNamaHabit.setText("");
                    txtNamaHabit.requestFocus();
                    lblStatus.setText("Status: Data berhasil disimpan!");
                    setTombolAktif(true);
                });
            } catch (SQLException | InterruptedException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal menyimpan data!");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
    private void muatDataAsync() {
        setTombolAktif(false);
        lblStatus.setText("Status: Loading data from database...");

        new Thread(() -> {
            try {
                List<Habit> daftarHabit = habitDAO.ambilSemuaHabit();

                SwingUtilities.invokeLater(() -> {
                    perbaruiTabel(daftarHabit);
                    lblStatus.setText("Status: Data dimuat (" + daftarHabit.size() + " item).");
                    setTombolAktif(true);
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal memuat data.");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Koneksi DB Gagal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
    private void prosesUbahStatus() {
        int baris = tabelHabit.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris kebiasaan pada tabel terlebih dahulu!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(baris, 0);
        String statusSaatIni = (String) tableModel.getValueAt(baris, 3);
        boolean statusBaru = !statusSaatIni.equals("Selesai");

        setTombolAktif(false);
        lblStatus.setText("Status: Updating...");

        new Thread(() -> {
            try {
                Thread.sleep(400);
                habitDAO.ubahStatusSelesai(id, statusBaru);
                List<Habit> dataTerbaru = habitDAO.ambilSemuaHabit();

                SwingUtilities.invokeLater(() -> {
                    perbaruiTabel(dataTerbaru);
                    lblStatus.setText("Status: Status kebiasaan berhasil diperbarui!");
                    setTombolAktif(true);
                });
            } catch (SQLException | InterruptedException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal memperbarui status.");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Error Update: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
    private void prosesHapusHabit() {
        int baris = tabelHabit.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris kebiasaan yang ingin dihapus!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(baris, 0);
        setTombolAktif(false);
        lblStatus.setText("Status: Deleting...");

        new Thread(() -> {
            try {
                Thread.sleep(400);
                habitDAO.hapusHabit(id);
                List<Habit> dataTerbaru = habitDAO.ambilSemuaHabit();

                SwingUtilities.invokeLater(() -> {
                    perbaruiTabel(dataTerbaru);
                    lblStatus.setText("Status: Kebiasaan berhasil dihapus.");
                    setTombolAktif(true);
                });
            } catch (SQLException | InterruptedException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Status: Gagal menghapus data.");
                    setTombolAktif(true);
                    JOptionPane.showMessageDialog(this, "Error Delete: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
    private void perbaruiTabel(List<Habit> daftarHabit) {
        tableModel.setRowCount(0);
        for (Habit h : daftarHabit) {
            tableModel.addRow(new Object[]{
                h.getId(),
                h.getNamaKebiasaan(),
                h.getKategori(),
                h.isSelesai() ? "Selesai" : "Belum Dikerjakan"
            });
        }
    }
}