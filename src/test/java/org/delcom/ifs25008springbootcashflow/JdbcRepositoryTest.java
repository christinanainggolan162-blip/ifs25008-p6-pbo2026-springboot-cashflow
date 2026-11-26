package org.delcom.ifs25008springbootcashflow;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25008springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25008springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25008springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25008springbootcashflow.domain.entity.*;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.exception.ValidationException;
import java.lang.reflect.Proxy;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tes JDBC memakai H2 in-memory (mode PostgreSQL). */
class JdbcRepositoryTest {
    private DataSource ds;
    private JdbcUserRepository users;
    private JdbcTransactionRepository txs;

    @BeforeEach
    void setUp() {
        JdbcDataSource h2 = new JdbcDataSource();
        h2.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        ds = h2;
        SchemaInitializer.initialize(ds);
        SchemaInitializer.initialize(ds); // idempotent
        users = new JdbcUserRepository(ds);
        txs = new JdbcTransactionRepository(ds);
    }

    @Test
    void userCrud() throws Exception {
        User u = users.save(new User(null, "Budi", "hash", "Budi S", Role.USER, null));
        assertNotNull(u.id());
        assertEquals("Budi S", users.findById(u.id()).orElseThrow().fullName());
        assertEquals(u.id(), users.findByUsername("budi").orElseThrow().id()); // case-insensitive
        assertTrue(users.findByUsername("zzz").isEmpty());
        assertTrue(users.findById(999).isEmpty());

        User changed = users.save(u.withFullName("Baru").withPhotoPath("uploads/a.png").withPasswordHash("h2"));
        assertEquals("Baru", users.findById(changed.id()).orElseThrow().fullName());
        assertEquals("uploads/a.png", users.findById(changed.id()).orElseThrow().photoPath());

        users.save(new User(null, "admin", "h", "Admin", Role.ADMIN, null));
        assertEquals(2, users.findAll().size());
        assertThrows(ValidationException.class, () -> users.save(new User(null, "Budi", "h", "Dup", Role.USER, null)));

        users.deleteById(u.id());
        assertEquals(1, users.findAll().size());
    }

    @Test
    void transactionCrudAndOrder() throws Exception {
        User u = users.save(new User(null, "budi", "h", "Budi", Role.USER, null));
        User o = users.save(new User(null, "cici", "h", "Cici", Role.USER, null));
        LocalDateTime t = LocalDateTime.of(2026, 11, 24, 10, 0);
        Transaction a = txs.save(new Transaction(null, u.id(), "lama", 100, TransactionType.INCOME, null, t));
        Transaction b = txs.save(new Transaction(null, u.id(), "baru", 50, TransactionType.EXPENSE, "uploads/x.png", t.plusHours(1)));
        txs.save(new Transaction(null, o.id(), "orang lain", 1, TransactionType.INCOME, null, t));

        assertEquals(List.of("baru", "lama"), txs.findByUserId(u.id()).stream().map(Transaction::description).toList());
        assertEquals(3, txs.findAll().size());
        assertEquals("uploads/x.png", txs.findById(b.id()).orElseThrow().proofPath());
        assertEquals(TransactionType.EXPENSE, txs.findById(b.id()).orElseThrow().type());
        assertEquals(t, txs.findById(a.id()).orElseThrow().createdAt());
        assertTrue(txs.findById(999).isEmpty());

        txs.save(new Transaction(a.id(), u.id(), "diubah", 200, TransactionType.INCOME, null, t));
        assertEquals(200, txs.findById(a.id()).orElseThrow().amount());
        txs.deleteById(a.id());
        assertEquals(1, txs.findByUserId(u.id()).size());
        assertTrue(txs.findByUserId(12345).isEmpty());
    }

    @Test
    void errorsAreWrappedAsDomainException() {
        // JdbcDataSource (H2) bersifat final, jadi DataSource "rusak" dibuat dengan dynamic proxy.
        DataSource broken = (DataSource) Proxy.newProxyInstance(
                DataSource.class.getClassLoader(), new Class<?>[]{DataSource.class},
                (proxy, method, args) -> {
                    if ("getConnection".equals(method.getName())) {
                        throw new SQLException("db mati");
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        JdbcUserRepository bu = new JdbcUserRepository(broken);
        JdbcTransactionRepository bt = new JdbcTransactionRepository(broken);
        User u = new User(null, "a", "h", "A", Role.USER, null);
        Transaction t = new Transaction(null, 1, "a", 1, TransactionType.INCOME, null, LocalDateTime.now());
        assertThrows(DomainException.class, () -> bu.save(u));
        assertThrows(DomainException.class, () -> bu.save(u.withId(1)));
        assertThrows(DomainException.class, () -> bu.findById(1));
        assertThrows(DomainException.class, () -> bu.findByUsername("a"));
        assertThrows(DomainException.class, bu::findAll);
        assertThrows(DomainException.class, () -> bu.deleteById(1));
        assertThrows(DomainException.class, () -> bt.save(t));
        assertThrows(DomainException.class, () -> bt.save(t.withId(1)));
        assertThrows(DomainException.class, () -> bt.findById(1));
        assertThrows(DomainException.class, bt::findAll);
        assertThrows(DomainException.class, () -> bt.findByUserId(1));
        assertThrows(DomainException.class, () -> bt.deleteById(1));
        assertThrows(IllegalStateException.class, () -> SchemaInitializer.initialize(broken));
    }
}
