# Latihan / Case Study: Thread dan Database pada Java (5C)

Aplikasi **Habit Tracker** berbasis Java Swing GUI yang terintegrasi dengan database **MySQL** menggunakan pola **DAO (Data Access Object)** dan **Multithreading (`Thread` + `SwingUtilities.invokeLater`)**.

## Identitas Mahasiswa
* **NIM:** F1D02410146
* **Nama:** Revano Januar Adiguna Prawira
* **Kelas:** 5C

---

## Implementasi Ketentuan Tugas

### 1. Database & Connector
* Menggunakan database MySQL (`db_habit_tracker`, tabel `habits`).
* Library `mysql-connector-j.jar` ditempatkan di folder `lib/` dan diimpor melalui **VS Code -> JAVA PROJECTS -> Referenced Libraries**.

### 2. CRUD & DAO Pattern (`HabitDAO.java`)
* **`Connection`**: Dikelola secara terpusat melalui class `DatabaseConnection`.
* **`PreparedStatement`**: Digunakan pada seluruh query `INSERT`, `SELECT`, `UPDATE`, dan `DELETE` untuk keamanan dari *SQL Injection*.
* **Transaction Management**: Menerapkan `conn.setAutoCommit(false)`, `conn.commit()` saat operasi berhasil, dan `conn.rollback()` di dalam blok `catch` apabila terjadi kegagalan SQL.
* **`ResultSet`**: Digunakan pada method `ambilSemuaHabit()` untuk memetakan baris data dari database menjadi objek `Habit`.

### 3. Penerapan Pattern: `DB on a Thread > invokeLater > UI/GUI`
Seluruh operasi database dijalankan di luar *Event Dispatch Thread* (EDT) agar tampilan aplikasi tidak membeku (*not responding*):
1. **Click Handler (`ActionListener`)**: Menonaktifkan seluruh tombol (`setTombolAktif(false)`) untuk mencegah *double-submit* dan menampilkan teks status `"Status: Saving..."` / `"Loading..."`.
2. **Background Thread (`new Thread(() -> { ... }).start()`)**: Mengeksekusi method pada `HabitDAO` secara asinkron.
3. **`SwingUtilities.invokeLater(() -> { ... })`**: Mengembalikan hasil query ke EDT untuk memperbarui baris `JTable`, mengubah teks status menjadi selesai, dan mengaktifkan kembali tombol.

---

## Screenshot Aplikasi

![Screenshot Aplikasi](image.png)