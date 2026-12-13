package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.blank;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.clean;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import org.delcom.ifs25007springbootdelshare.domain.entity.Role;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.exception.ValidationException;
import org.delcom.ifs25007springbootdelshare.domain.port.IPasswordHasher;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/** Registrasi dan login pengguna. */
public class AuthUseCase {

    /** Data formulir registrasi. */
    public record RegisterCommand(String username, String fullName, String nim, String angkatan, String prodi,
            String email, String whatsapp, String password, String confirmPassword, boolean agreed) {}

    /** Data tambahan yang dilengkapi pengguna setelah memilih akun Google (email diambil dari Google). */
    public record GoogleRegisterCommand(String username, String fullName, String nim, String angkatan, String prodi,
            String whatsapp, boolean agreed) {}

    private final IUserRepository users;
    private final IPasswordHasher hasher;
    private final Notifier notifier;
    private final Clock clock;

    public AuthUseCase(IUserRepository users, IPasswordHasher hasher, Notifier notifier, Clock clock) {
        this.users = users;
        this.hasher = hasher;
        this.notifier = notifier;
        this.clock = clock;
    }

    public User register(RegisterCommand c) {
        String username = clean(c.username());
        String fullName = clean(c.fullName());
        String nim = clean(c.nim());
        String email = clean(c.email()).toLowerCase(Locale.ROOT);
        String phone = Validation.normalizePhone(c.whatsapp());
        required(Validation.filled(username, fullName, nim, c.angkatan(), c.prodi(), email, phone, c.password()),
                "Semua kolom bertanda * wajib diisi.");
        Validation.username(username);
        Validation.nim(nim);
        Validation.email(email);
        Validation.whatsapp(phone);
        Validation.password(c.password(), "Password minimal 8 karakter.");
        required(c.password().equals(c.confirmPassword()), "Konfirmasi password tidak sama.");
        required(c.agreed(), "Setujui ketentuan penggunaan terlebih dahulu.");
        required(!users.existsByEmail(email) && !users.existsByNim(nim), "Email atau NIM sudah terdaftar.");
        required(!users.existsByUsername(username), "Username sudah dipakai.");
        LocalDateTime now = LocalDateTime.now(clock);
        User saved = users.save(new User(null, username, fullName, fullName, nim, c.prodi(), c.angkatan(), phone,
                email, hasher.hash(c.password()), Role.USER, null, false, now, now));
        notifier.notify(saved.id(), "Selamat datang di DelShare", "Mulai berbagi barang atau cari yang kamu butuhkan.",
                "🎉");
        return saved;
    }

    /** Login dengan username, email, atau NIM. */
    public User login(String login, String password) {
        String q = clean(login);
        required(!blank(q) && !blank(password), "Username/email dan password wajib diisi.");
        User user = users.findByLogin(q).filter(u -> hasher.matches(password, u.passwordHash()))
                .orElseThrow(() -> new ValidationException("Akun tidak ditemukan atau password salah."));
        required(!user.blocked(), "Akun dinonaktifkan oleh admin.");
        return users.save(user.withLastSeenAt(LocalDateTime.now(clock)));
    }

    /** Masuk dengan akun Google yang sudah terdaftar (dicocokkan lewat email); kosong bila belum punya akun. */
    public Optional<User> loginWithGoogle(GoogleProfile google) {
        String email = clean(google.email()).toLowerCase(Locale.ROOT);
        Optional<User> found = users.findByLogin(email).filter(u -> email.equalsIgnoreCase(u.email()));
        if (found.isEmpty()) {
            return Optional.empty();
        }
        required(!found.get().blocked(), "Akun dinonaktifkan oleh admin.");
        return Optional.of(users.save(found.get().withLastSeenAt(LocalDateTime.now(clock))));
    }

    /**
     * Daftar cepat lewat Google: email dan nama awal dari Google, sisanya dilengkapi pengguna. Akun tidak punya
     * password yang dikenal (password acak), sehingga masuk berikutnya lewat tombol Google.
     */
    public User registerWithGoogle(GoogleProfile google, GoogleRegisterCommand c) {
        String username = clean(c.username());
        String fullName = clean(c.fullName());
        String nim = clean(c.nim());
        String email = clean(google.email()).toLowerCase(Locale.ROOT);
        String phone = Validation.normalizePhone(c.whatsapp());
        required(Validation.filled(username, fullName, nim, c.angkatan(), c.prodi(), email, phone),
                "Semua kolom bertanda * wajib diisi.");
        Validation.username(username);
        Validation.nim(nim);
        Validation.email(email);
        Validation.whatsapp(phone);
        required(c.agreed(), "Setujui ketentuan penggunaan terlebih dahulu.");
        required(!users.existsByEmail(email) && !users.existsByNim(nim), "Email atau NIM sudah terdaftar.");
        required(!users.existsByUsername(username), "Username sudah dipakai.");
        LocalDateTime now = LocalDateTime.now(clock);
        User saved = users.save(new User(null, username, fullName, fullName, nim, c.prodi(), c.angkatan(), phone,
                email, hasher.hash(UUID.randomUUID() + UUID.randomUUID().toString()), Role.USER, null, false, now,
                now));
        notifier.notify(saved.id(), "Selamat datang di DelShare", "Mulai berbagi barang atau cari yang kamu butuhkan.",
                "🎉");
        return saved;
    }

    public User findUser(Integer id) {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }
}
