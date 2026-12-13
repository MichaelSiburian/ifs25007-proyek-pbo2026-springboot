package org.delcom.ifs25007springbootdelshare.framework.view;

/** Teks kesalahan bersama untuk alur masuk/daftar dengan Google. */
final class GoogleMessages {

    static final String NOT_CONFIGURED = "Masuk dengan Google belum diaktifkan. Admin perlu mengisi FIREBASE_PROJECT_ID dan FIREBASE_API_KEY.";
    static final String VERIFY_FAILED = "Verifikasi akun Google gagal atau email belum terverifikasi. Coba lagi.";

    private GoogleMessages() {}
}
