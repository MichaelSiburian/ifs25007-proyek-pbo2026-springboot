package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.clean;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.Rating;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.port.IPasswordHasher;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IRatingRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.util.List;
import java.util.Locale;

/** Profil pengguna: informasi pribadi, password, foto, dan statistik. */
public class ProfileUseCase {

    /** Data formulir informasi pribadi. */
    public record InfoCommand(String fullName, String nim, String prodi, String angkatan, String email,
            String whatsapp) {}

    /** Statistik singkat pada halaman profil. */
    public record ProfileStats(long completedLoans, long sharedItems, double ratingAverage, int ratingCount) {}

    private final IUserRepository users;
    private final IItemRepository items;
    private final ILoanRepository loans;
    private final IRatingRepository ratings;
    private final IPasswordHasher hasher;
    private final IFileStorage storage;

    public ProfileUseCase(IUserRepository users, IItemRepository items, ILoanRepository loans,
            IRatingRepository ratings, IPasswordHasher hasher, IFileStorage storage) {
        this.users = users;
        this.items = items;
        this.loans = loans;
        this.ratings = ratings;
        this.hasher = hasher;
        this.storage = storage;
    }

    public User get(Integer userId) {
        return users.findById(userId).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }

    public User updateInfo(Integer userId, InfoCommand c) {
        User user = get(userId);
        String email = clean(c.email()).toLowerCase(Locale.ROOT);
        required(Validation.filled(c.fullName(), c.nim(), email), "Nama, NIM, dan email wajib diisi.");
        users.findByLogin(email).ifPresent(other -> required(other.id().equals(userId),
                "Email sudah digunakan akun lain."));
        users.findByLogin(clean(c.nim())).ifPresent(other -> required(other.id().equals(userId),
                "NIM sudah digunakan akun lain."));
        return users.save(user.withProfile(clean(c.fullName()), clean(c.nim()), c.prodi(), c.angkatan(), email,
                clean(c.whatsapp())));
    }

    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = get(userId);
        required(oldPassword != null && hasher.matches(oldPassword, user.passwordHash()), "Password lama salah.");
        Validation.password(newPassword, "Password baru minimal 8 karakter.");
        users.save(user.withPasswordHash(hasher.hash(newPassword)));
    }

    public User updatePhoto(Integer userId, Upload upload) {
        User user = get(userId);
        String path = ImageUploads.saveImage(storage, upload);
        if (user.photoPath() != null) {
            storage.delete(user.photoPath());
        }
        return users.save(user.withPhotoPath(path));
    }

    /** Menghapus foto profil; avatar kembali memakai inisial nama. */
    public User removePhoto(Integer userId) {
        User user = get(userId);
        if (user.photoPath() == null) {
            return user;
        }
        storage.delete(user.photoPath());
        return users.save(user.withPhotoPath(null));
    }

    /** Barang milik pengguna yang belum dihapus. */
    public List<Item> sharedItems(Integer userId) {
        return items.findByOwnerId(userId).stream().filter(i -> !i.deleted()).toList();
    }

    public ProfileStats stats(Integer userId) {
        long done = loans.findByUserId(userId).stream().filter(l -> l.status() == LoanStatus.SELESAI).count();
        List<Item> mine = sharedItems(userId);
        List<Rating> received = mine.stream().flatMap(i -> ratings.findByItemId(i.id()).stream()).toList();
        double avg = received.stream().mapToInt(Rating::stars).average().orElse(0);
        return new ProfileStats(done, mine.size(), avg, received.size());
    }
}
