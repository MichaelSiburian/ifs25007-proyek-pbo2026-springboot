package org.delcom.ifs25007springbootdelshare.adapter;

import org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory.*;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.UUID;
import org.h2.jdbcx.JdbcDataSource;

/** Sekumpulan repository (di memori atau JDBC/H2) untuk uji kontrak yang sama. */
public record Repos(IUserRepository users, IItemRepository items, ILoanRepository loans,
        IConditionRepository checks, IRatingRepository ratings, IReactionRepository reactions,
        INotificationRepository notifications, IChatRepository chats, IReportRepository reports,
        IContributionRepository logs, IAiSearchRepository ai) {

    public static Repos memory() {
        return new Repos(new InMemoryUserRepository(), new InMemoryItemRepository(), new InMemoryLoanRepository(),
                new InMemoryConditionRepository(), new InMemoryRatingRepository(), new InMemoryReactionRepository(),
                new InMemoryNotificationRepository(), new InMemoryChatRepository(), new InMemoryReportRepository(),
                new InMemoryContributionRepository(), new InMemoryAiSearchRepository());
    }

    public static JdbcDataSource dataSource() {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:t" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1");
        return ds;
    }

    public static Repos jdbc() {
        return jdbc(dataSource());
    }

    public static Repos jdbc(javax.sql.DataSource ds) {
        new SchemaInitializer(ds).initialize();
        Jdbc j = new Jdbc(ds);
        return new Repos(new JdbcUserRepository(j), new JdbcItemRepository(j), new JdbcLoanRepository(j),
                new JdbcConditionRepository(j), new JdbcRatingRepository(j), new JdbcReactionRepository(j),
                new JdbcNotificationRepository(j), new JdbcChatRepository(j), new JdbcReportRepository(j),
                new JdbcContributionRepository(j), new JdbcAiSearchRepository(j));
    }
}
