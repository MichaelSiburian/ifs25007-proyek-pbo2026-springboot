package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.adapter.ai.InMemoryNeedAiService;
import org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory.*;
import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.port.*;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Rangkaian lengkap use case + repository di memori untuk pengujian. */
public class Fx {

    /** Jam yang bisa dimajukan. */
    public static class MutableClock extends Clock {
        private Instant now;

        public MutableClock(Instant now) {
            this.now = now;
        }

        public void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    public static class FakeStorage implements IFileStorage {
        public final Map<String, byte[]> files = new HashMap<>();
        public final List<String> deleted = new ArrayList<>();
        private int n;

        @Override
        public String store(String originalName, byte[] data) {
            String path = "/uploads/f" + (++n) + "-" + originalName;
            files.put(path, data);
            return path;
        }

        @Override
        public java.util.Optional<org.delcom.ifs25007springbootdelshare.domain.port.StoredFile> read(String name) {
            return java.util.Optional.empty();
        }

        @Override
        public void delete(String publicPath) {
            deleted.add(publicPath);
        }
    }

    public final MutableClock clock = new MutableClock(Instant.parse("2026-12-08T03:00:00Z"));
    public final InMemoryUserRepository users = new InMemoryUserRepository();
    public final InMemoryItemRepository items = new InMemoryItemRepository();
    public final InMemoryLoanRepository loans = new InMemoryLoanRepository();
    public final InMemoryConditionRepository checks = new InMemoryConditionRepository();
    public final InMemoryRatingRepository ratings = new InMemoryRatingRepository();
    public final InMemoryReactionRepository reactions = new InMemoryReactionRepository();
    public final InMemoryNotificationRepository notifications = new InMemoryNotificationRepository();
    public final InMemoryChatRepository chats = new InMemoryChatRepository();
    public final InMemoryReportRepository reports = new InMemoryReportRepository();
    public final InMemoryContributionRepository logs = new InMemoryContributionRepository();
    public final InMemoryAiSearchRepository aiHistory = new InMemoryAiSearchRepository();
    public final IPasswordHasher hasher = new IPasswordHasher() {
        @Override
        public String hash(String raw) {
            return "h:" + raw;
        }

        @Override
        public boolean matches(String raw, String hash) {
            return hash(raw).equals(hash);
        }
    };
    public final FakeStorage storage = new FakeStorage();
    public final IPdfWriter pdf = lines -> String.join("\n", lines).getBytes();
    public INeedAiService ai = new InMemoryNeedAiService();
    public final Notifier notifier = new Notifier(notifications, clock);
    public final AuthUseCase auth = new AuthUseCase(users, hasher, notifier, clock);
    public final ProfileUseCase profile = new ProfileUseCase(users, items, loans, ratings, hasher, storage);
    public final ItemUseCase itemUc = new ItemUseCase(items, users, ratings, reactions, storage, notifier, clock);
    public final ModerationUseCase moderation = new ModerationUseCase(items, loans, users, chats, notifier, clock);
    public final ContributionUseCase contributions = new ContributionUseCase(logs, users, pdf, clock);
    public final LoanUseCase loanUc = new LoanUseCase(loans, items, users, ratings, contributions, notifier, clock);
    public final ConditionUseCase condition = new ConditionUseCase(checks, loans, storage, clock);
    public final NotificationUseCase notificationUc = new NotificationUseCase(notifications);
    public final ReminderUseCase reminders = new ReminderUseCase(loans, items, users, notifier, clock);
    public final ChatUseCase chat = new ChatUseCase(chats, users, items, loans, storage, clock);
    public final ReportUseCase report = new ReportUseCase(reports, users, items, loans, checks, storage, notifier, clock);
    public final AdminUseCase admin = new AdminUseCase(users, items, loans, reports, hasher);
    public final PresenceUseCase presence = new PresenceUseCase(users, clock);
    public final SeedUseCase seed = new SeedUseCase(users, items, loans, chats, hasher, notifier, clock);

    public final User adminUser = user("admin", "Admin DelShare", Role.ADMIN);
    public final User owner = user("michael", "Michael Siburian", Role.USER);
    public final User borrower = user("luffy", "Luffy Monkey", Role.USER);
    public final User other = user("zoro", "Zoro", Role.USER);

    public User user(String username, String name, Role role) {
        LocalDateTime now = LocalDateTime.now(clock);
        return users.save(new User(null, username, name, name, "11S2500" + users.findAll().size(), "S1 Informatika",
                "2025", "081200000000", username + "@del.ac.id", hasher.hash("password1"), role, null, false, now,
                now));
    }

    public Item item(User ownerUser, String name, ShareMethod method) {
        LocalDateTime now = LocalDateTime.now(clock);
        return items.save(new Item(null, ownerUser.id(), name, Category.ELEKTRONIK, ItemStatus.TERSEDIA, method, 4.5,
                7, "Deskripsi " + name, "🔌", null, List.of(), false, null, null, null, now, now));
    }

    public Loan loan(Item item, User borrowerUser, LoanStatus status, int startOffset, int endOffset) {
        java.time.LocalDate today = java.time.LocalDate.now(clock);
        return loans.save(new Loan(null, item.id(), borrowerUser.id(), item.ownerId(), today, status,
                today.plusDays(startOffset), today.plusDays(endOffset), null, null, null, false, null, false, false,
                false, LocalDateTime.now(clock)));
    }

    public LoanUseCase.BorrowCommand borrowCmd(Item item) {
        java.time.LocalDate today = java.time.LocalDate.now(clock);
        return new LoanUseCase.BorrowCommand(item.id(), "Luffy Monkey", "11S25021", "S1 Informatika", "2025",
                "0812-0000-0001", today, today.plusDays(2));
    }

    public AiSearchUseCase aiSearch() {
        return new AiSearchUseCase(ai, items, ratings, aiHistory, clock);
    }

    public List<UserNotification> notes(User u) {
        return notifications.findByUserId(u.id());
    }

    public Upload png(String name) {
        return new Upload(name, new byte[] {1, 2, 3});
    }
}
