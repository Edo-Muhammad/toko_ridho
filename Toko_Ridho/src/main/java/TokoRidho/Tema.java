package TokoRidho;

import java.awt.Color;

/**
 * Tema warna terpusat untuk aplikasi Toko Ridho.
 * Semua form sebaiknya mengambil warna dari sini, bukan menulis
 * new Color(r,g,b) langsung, supaya tampilan konsisten dan
 * gampang diganti temanya di satu tempat saja.
 */
public class Tema {
    // Warna utama (dipakai di semua header form, tombol utama)
    public static final Color PRIMARY = new Color(27, 79, 114);

    // Aksen netral untuk tombol "lihat/cari" dan header tabel sekunder
    public static final Color ACCENT = new Color(46, 134, 193);

    // Latar belakang konten (bukan putih polos, biar tidak flat)
    public static final Color BG = new Color(244, 246, 248);

    // Warna semantik aksi (dipakai konsisten di semua form)
    public static final Color SUKSES = new Color(39, 174, 96);   // simpan / tambah / bayar
    public static final Color EDIT   = new Color(211, 84, 0);    // edit / update
    public static final Color BAHAYA = new Color(192, 57, 43);   // hapus / keluar
    public static final Color NETRAL = Color.GRAY;               // batal / refresh

    public static final Color TEKS_TERANG = Color.WHITE;

    private Tema() {}
}