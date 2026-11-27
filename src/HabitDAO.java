import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HabitDAO {

    // 1. CREATE (Menggunakan PreparedStatement & Transaction)
    public void tambahHabit(Habit habit) throws SQLException {
        String sql = "INSERT INTO habits (nama_kebiasaan, kategori, selesai) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Mulai Transaction

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, habit.getNamaKebiasaan());
            pstmt.setString(2, habit.getKategori());
            pstmt.setBoolean(3, habit.isSelesai());
            pstmt.executeUpdate();

            conn.commit(); // Simpan permanen jika tidak ada error
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Batalkan perubahan jika terjadi error
            }
            throw e;
        } finally {
            if (pstmt != null) pstmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // 2. READ (Menggunakan PreparedStatement & ResultSet)
    public List<Habit> ambilSemuaHabit() throws SQLException {
        List<Habit> daftarHabit = new ArrayList<>();
        String sql = "SELECT id, nama_kebiasaan, kategori, selesai FROM habits ORDER BY id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Habit h = new Habit(
                    rs.getInt("id"),
                    rs.getString("nama_kebiasaan"),
                    rs.getString("kategori"),
                    rs.getBoolean("selesai")
                );
                daftarHabit.add(h);
            }
        }
        return daftarHabit;
    }

    // 3. UPDATE (Menggunakan PreparedStatement & Transaction)
    public void ubahStatusSelesai(int id, boolean statusBaru) throws SQLException {
        String sql = "UPDATE habits SET selesai = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Mulai Transaction

            pstmt = conn.prepareStatement(sql);
            pstmt.setBoolean(1, statusBaru);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();

            conn.commit(); // Commit Transaction
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Rollback jika gagal
            }
            throw e;
        } finally {
            if (pstmt != null) pstmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // 4. DELETE (Menggunakan PreparedStatement & Transaction)
    public void hapusHabit(int id) throws SQLException {
        String sql = "DELETE FROM habits WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            pstmt.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (pstmt != null) pstmt.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}