package org.delcom.ifs25007springbootdelshare.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.*;
import org.delcom.ifs25007springbootdelshare.usecase.AuthUseCase.GoogleRegisterCommand;
import org.delcom.ifs25007springbootdelshare.usecase.AuthUseCase.RegisterCommand;
import org.delcom.ifs25007springbootdelshare.usecase.ProfileUseCase.InfoCommand;
import org.junit.jupiter.api.Test;

class AuthProfileTest {

    private final Fx fx = new Fx();

    private RegisterCommand cmd(String username, String nim, String email, String pw, String confirm, boolean ok) {
        return new RegisterCommand(username, "Budi Santoso", nim, "2025", "S1 Informatika", email, "0812 3456 7890",
                pw, confirm, ok);
    }

    @Test
    void registerSuccessCreatesUserAndWelcomeNotification() {
        User u = fx.auth.register(cmd("budi.s", "11S25099", "Budi@Del.ac.id", "password1", "password1", true));
        assertNotNull(u.id());
        assertEquals("budi@del.ac.id", u.email());
        assertEquals("081234567890", u.whatsapp());
        assertEquals(Role.USER, u.role());
        assertEquals("h:password1", u.passwordHash());
        assertEquals("Budi", u.firstName());
        assertEquals(1, fx.notes(u).size());
    }

    @Test
    void registerValidations() {
        assertMessage("Semua kolom bertanda * wajib diisi.",
                () -> fx.auth.register(cmd("", "11S25099", "b@del.ac.id", "password1", "password1", true)));
        assertMessage("Semua kolom bertanda * wajib diisi.",
                () -> fx.auth.register(cmd(null, "11S25099", "b@del.ac.id", "password1", "password1", true)));
        assertMessage("Username 3-30 karakter: huruf, angka, titik, atau garis bawah.",
                () -> fx.auth.register(cmd("a b", "11S25099", "b@del.ac.id", "password1", "password1", true)));
        assertMessage("NIM tidak valid (contoh: 11S25007).",
                () -> fx.auth.register(cmd("budi", "12", "b@del.ac.id", "password1", "password1", true)));
        assertMessage("Format email tidak valid.",
                () -> fx.auth.register(cmd("budi", "11S25099", "bukan-email", "password1", "password1", true)));
        assertMessage("Password minimal 8 karakter.",
                () -> fx.auth.register(cmd("budi", "11S25099", "b@del.ac.id", "short", "short", true)));
        assertMessage("Konfirmasi password tidak sama.",
                () -> fx.auth.register(cmd("budi", "11S25099", "b@del.ac.id", "password1", "password2", true)));
        assertMessage("Setujui ketentuan penggunaan terlebih dahulu.",
                () -> fx.auth.register(cmd("budi", "11S25099", "b@del.ac.id", "password1", "password1", false)));
        assertMessage("Email atau NIM sudah terdaftar.",
                () -> fx.auth.register(cmd("budi", "11S25099", "michael@del.ac.id", "password1", "password1", true)));
        assertMessage("Email atau NIM sudah terdaftar.",
                () -> fx.auth.register(cmd("budi", fx.owner.nim(), "b@del.ac.id", "password1", "password1", true)));
        assertMessage("Username sudah dipakai.",
                () -> fx.auth.register(cmd("MICHAEL", "11S25099", "b@del.ac.id", "password1", "password1", true)));
        var bad = new RegisterCommand("budi", "Budi", "11S25099", "2025", "S1", "b@del.ac.id", "123", "password1",
                "password1", true);
        assertMessage("Nomor WhatsApp tidak valid.", () -> fx.auth.register(bad));
    }

    private GoogleRegisterCommand gcmd(String username, String nim, boolean ok) {
        return new GoogleRegisterCommand(username, "Budi Santoso", nim, "2025", "S1 Sistem Informasi", "0812 3456 7890",
                ok);
    }

    @Test
    void googleLoginMatchesExistingEmailOnly() {
        var known = new GoogleProfile("g-1", "Michael@Del.ac.id", "Michael", null);
        assertEquals(fx.owner.id(), fx.auth.loginWithGoogle(known).orElseThrow().id());
        assertTrue(fx.auth.loginWithGoogle(new GoogleProfile("g-2", "baru@gmail.com", "Baru", null)).isEmpty());
        fx.users.save(fx.owner.withBlocked(true));
        assertMessage("Akun dinonaktifkan oleh admin.", () -> fx.auth.loginWithGoogle(known));
    }

    @Test
    void googleRegisterUsesGoogleEmailAndRandomPassword() {
        var g = new GoogleProfile("g-3", "Budi@Gmail.com", "Budi Santoso", null);
        User u = fx.auth.registerWithGoogle(g, gcmd("budi.g", "11S25098", true));
        assertNotNull(u.id());
        assertEquals("budi@gmail.com", u.email());
        assertEquals("081234567890", u.whatsapp());
        assertEquals(Role.USER, u.role());
        assertEquals(1, fx.notes(u).size());
        assertTrue(fx.auth.loginWithGoogle(g).isPresent());
        assertMessage("Akun tidak ditemukan atau password salah.", () -> fx.auth.login("budi.g", "tebakan1"));
    }

    @Test
    void googleRegisterValidations() {
        var g = new GoogleProfile("g-4", "budi@gmail.com", "Budi", null);
        assertMessage("Semua kolom bertanda * wajib diisi.", () -> fx.auth.registerWithGoogle(g, gcmd("", "11S25098", true)));
        assertMessage("Setujui ketentuan penggunaan terlebih dahulu.",
                () -> fx.auth.registerWithGoogle(g, gcmd("budi.g", "11S25098", false)));
        assertMessage("Email atau NIM sudah terdaftar.",
                () -> fx.auth.registerWithGoogle(g, gcmd("budi.g", fx.owner.nim(), true)));
        assertMessage("Username sudah dipakai.", () -> fx.auth.registerWithGoogle(g, gcmd("michael", "11S25098", true)));
        var taken = new GoogleProfile("g-5", fx.owner.email(), "Michael", null);
        assertMessage("Email atau NIM sudah terdaftar.",
                () -> fx.auth.registerWithGoogle(taken, gcmd("budi.g", "11S25098", true)));
    }

    @Test
    void loginByUsernameEmailOrNim() {
        assertEquals(fx.owner.id(), fx.auth.login("michael", "password1").id());
        assertEquals(fx.owner.id(), fx.auth.login("MICHAEL@del.ac.id", "password1").id());
        assertEquals(fx.owner.id(), fx.auth.login(fx.owner.nim(), "password1").id());
    }

    @Test
    void loginFailures() {
        assertMessage("Username/email dan password wajib diisi.", () -> fx.auth.login("", "x"));
        assertMessage("Username/email dan password wajib diisi.", () -> fx.auth.login("michael", null));
        assertMessage("Akun tidak ditemukan atau password salah.", () -> fx.auth.login("michael", "salah"));
        assertMessage("Akun tidak ditemukan atau password salah.", () -> fx.auth.login("tidak-ada", "password1"));
        fx.users.save(fx.owner.withBlocked(true));
        assertMessage("Akun dinonaktifkan oleh admin.", () -> fx.auth.login("michael", "password1"));
    }

    @Test
    void findUser() {
        assertEquals("michael", fx.auth.findUser(fx.owner.id()).username());
        assertThrows(EntityNotFoundException.class, () -> fx.auth.findUser(999));
    }

    @Test
    void updateInfo() {
        User u = fx.profile.updateInfo(fx.owner.id(),
                new InfoCommand(" Michael H ", "11S25007", "S1 SI", "2024", "NEW@del.ac.id", " 0812 "));
        assertEquals("Michael H", u.fullName());
        assertEquals("new@del.ac.id", u.email());
        assertEquals("0812", u.whatsapp());
        // email sendiri boleh tetap
        fx.profile.updateInfo(fx.owner.id(), new InfoCommand("M", "1", "p", "a", "new@del.ac.id", "w"));
        // NIM sendiri boleh tetap
        fx.profile.updateInfo(fx.owner.id(), new InfoCommand("M", "1", "p", "a", "new@del.ac.id", "w"));
        assertMessage("Nama, NIM, dan email wajib diisi.",
                () -> fx.profile.updateInfo(fx.owner.id(), new InfoCommand("", "1", "p", "a", "x@y.z", "w")));
        assertMessage("Email sudah digunakan akun lain.", () -> fx.profile.updateInfo(fx.owner.id(),
                new InfoCommand("M", "1", "p", "a", "luffy@del.ac.id", "w")));
        assertMessage("NIM sudah digunakan akun lain.", () -> fx.profile.updateInfo(fx.owner.id(),
                new InfoCommand("M", fx.borrower.nim(), "p", "a", "new@del.ac.id", "w")));
        assertThrows(EntityNotFoundException.class, () -> fx.profile.get(999));
    }

    @Test
    void changePassword() {
        fx.profile.changePassword(fx.owner.id(), "password1", "passwordBaru");
        assertEquals("h:passwordBaru", fx.users.findById(fx.owner.id()).orElseThrow().passwordHash());
        assertMessage("Password lama salah.", () -> fx.profile.changePassword(fx.owner.id(), "salah", "passwordBaru"));
        assertMessage("Password lama salah.", () -> fx.profile.changePassword(fx.owner.id(), null, "passwordBaru"));
        assertMessage("Password baru minimal 8 karakter.",
                () -> fx.profile.changePassword(fx.owner.id(), "passwordBaru", "pendek"));
    }

    @Test
    void updatePhotoReplacesOldOne() {
        User first = fx.profile.updatePhoto(fx.owner.id(), fx.png("a.png"));
        assertTrue(first.photoPath().startsWith("/uploads/"));
        assertTrue(fx.storage.deleted.isEmpty());
        fx.profile.updatePhoto(fx.owner.id(), fx.png("b.jpg"));
        assertEquals(1, fx.storage.deleted.size());
        assertMessage("Format foto harus JPG, PNG, WebP, atau GIF.",
                () -> fx.profile.updatePhoto(fx.owner.id(), fx.png("a.exe")));
        assertMessage("Berkas tidak boleh kosong.", () -> fx.profile.updatePhoto(fx.owner.id(), null));
        assertMessage("Berkas tidak boleh kosong.",
                () -> fx.profile.updatePhoto(fx.owner.id(), new Upload("a.png", new byte[0])));
        assertMessage("Berkas tidak boleh kosong.",
                () -> fx.profile.updatePhoto(fx.owner.id(), new Upload("a.png", null)));
        assertMessage("Ukuran berkas maksimal 5 MB.", () -> fx.profile.updatePhoto(fx.owner.id(),
                new Upload("a.png", new byte[ImageUploads.MAX_BYTES + 1])));
        assertMessage("Format foto harus JPG, PNG, WebP, atau GIF.",
                () -> fx.profile.updatePhoto(fx.owner.id(), new Upload(null, new byte[] {1})));
        assertMessage("Format foto harus JPG, PNG, WebP, atau GIF.",
                () -> fx.profile.updatePhoto(fx.owner.id(), new Upload("noext", new byte[] {1})));
    }

    @Test
    void removePhotoClearsPathAndIsSafeWhenEmpty() {
        assertNull(fx.profile.removePhoto(fx.owner.id()).photoPath());
        fx.profile.updatePhoto(fx.owner.id(), fx.png("a.png"));
        assertNull(fx.profile.removePhoto(fx.owner.id()).photoPath());
        assertNull(fx.profile.get(fx.owner.id()).photoPath());
    }

    @Test
    void statsCountCompletedLoansItemsAndRatings() {
        Item a = fx.item(fx.owner, "Kalkulator", ShareMethod.DIPINJAMKAN);
        Item deleted = fx.item(fx.owner, "Lama", ShareMethod.DIPINJAMKAN);
        fx.items.save(deleted.markDeleted(fx.owner.id(), "x", java.time.LocalDateTime.now(fx.clock)));
        Loan l = fx.loan(a, fx.borrower, LoanStatus.SELESAI, 0, 1);
        fx.loan(a, fx.other, LoanStatus.DITOLAK, 0, 1);
        fx.ratings.save(new Rating(null, a.id(), l.id(), fx.borrower.id(), 5, java.time.LocalDateTime.now(fx.clock)));
        var s = fx.profile.stats(fx.owner.id());
        assertEquals(1, s.completedLoans());
        assertEquals(1, s.sharedItems());
        assertEquals(5.0, s.ratingAverage());
        assertEquals(1, s.ratingCount());
        var none = fx.profile.stats(fx.other.id());
        assertEquals(0, none.ratingCount());
        assertEquals(0.0, none.ratingAverage());
    }

    @Test
    void validationHelpers() {
        assertEquals("", Validation.clean(null));
        assertTrue(Validation.blank(" "));
        assertTrue(Validation.blank(null));
        assertFalse(Validation.blank("x"));
        assertEquals("08123", Validation.normalizePhone(" 0812-3 "));
        assertDoesNotThrow(() -> Validation.whatsapp("+628123456789"));
        assertThrows(ValidationException.class, () -> Validation.password(null, "m"));
    }

    private void assertMessage(String msg, org.junit.jupiter.api.function.Executable e) {
        assertEquals(msg, assertThrows(DomainException.class, e).getMessage());
    }
}
