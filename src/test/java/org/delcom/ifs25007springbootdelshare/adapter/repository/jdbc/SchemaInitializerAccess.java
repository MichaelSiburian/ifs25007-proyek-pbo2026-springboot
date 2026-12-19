package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import java.util.List;

/** Jembatan uji ke anggota paket-privat SchemaInitializer. */
public final class SchemaInitializerAccess {

    private SchemaInitializerAccess() {
    }

    public static List<String> locations(boolean postgres) {
        return SchemaInitializer.locations(postgres);
    }

    public static org.delcom.ifs25007springbootdelshare.domain.exception.DomainException translate(
            java.sql.SQLException e) {
        return Jdbc.translate(e);
    }

    public static void requireExplicitSslMode(String url) {
        SchemaInitializer.requireExplicitSslMode(url);
    }
}
