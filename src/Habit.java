public class Habit {
    private int id;
    private String namaKebiasaan;
    private String kategori;
    private boolean selesai;
    public Habit(String namaKebiasaan, String kategori, boolean selesai) {
        this.namaKebiasaan = namaKebiasaan;
        this.kategori = kategori;
        this.selesai = selesai;
    }
    public Habit(int id, String namaKebiasaan, String kategori, boolean selesai) {
        this.id = id;
        this.namaKebiasaan = namaKebiasaan;
        this.kategori = kategori;
        this.selesai = selesai;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNamaKebiasaan() {
        return namaKebiasaan;
    }
    public void setNamaKebiasaan(String namaKebiasaan) {
        this.namaKebiasaan = namaKebiasaan;
    }
    public String getKategori() {
        return kategori;
    }
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }
    public boolean isSelesai() {
        return selesai;
    }
    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }
}