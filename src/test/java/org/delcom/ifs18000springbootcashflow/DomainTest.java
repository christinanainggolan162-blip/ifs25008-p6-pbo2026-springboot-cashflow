package org.delcom.ifs18000springbootcashflow;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs18000springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs18000springbootcashflow.domain.entity.*;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DomainTest {
    private static Transaction tx(Integer id, String d, long a, TransactionType t, int minute) {
        return new Transaction(id, 1, d, a, t, null, LocalDateTime.of(2026, 1, 1, 10, minute));
    }

    @Test
    void passwordHasherHashAndVerify() {
        String h = PasswordHasher.hash("abc");
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", h);
        assertTrue(PasswordHasher.verify("abc", h));
        assertFalse(PasswordHasher.verify("abd", h));
        assertFalse(PasswordHasher.verify(null, h));
        assertFalse(PasswordHasher.verify("abc", null));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }

    @Test
    void transactionTypeParse() {
        assertEquals(TransactionType.INCOME, TransactionType.parse(" pemasukan "));
        assertEquals(TransactionType.INCOME, TransactionType.parse("masuk"));
        assertEquals(TransactionType.INCOME, TransactionType.parse("INCOME"));
        assertEquals(TransactionType.EXPENSE, TransactionType.parse("keluar"));
        assertEquals(TransactionType.EXPENSE, TransactionType.parse("Pengeluaran"));
        assertEquals(TransactionType.EXPENSE, TransactionType.parse("expense"));
        assertNull(TransactionType.parse("x"));
        assertNull(TransactionType.parse(null));
        assertEquals("Pemasukan", TransactionType.INCOME.label());
    }

    @Test
    void transactionHelpers() {
        Transaction in = tx(null, "a", 10, TransactionType.INCOME, 0);
        Transaction ex = tx(2, "b", 10, TransactionType.EXPENSE, 1).withId(5);
        assertEquals(10, in.signedAmount());
        assertEquals(-10, ex.signedAmount());
        assertEquals(5, ex.id());
        assertFalse(in.hasProof());
        assertTrue(new Transaction(1, 1, "x", 1, TransactionType.INCOME, "uploads/a.png", LocalDateTime.now()).hasProof());
        assertFalse(new Transaction(1, 1, "x", 1, TransactionType.INCOME, " ", LocalDateTime.now()).hasProof());
    }

    @Test
    void userWithers() {
        User u = new User(null, "bud", "h", "Budi", Role.USER, null);
        assertEquals(3, u.withId(3).id());
        assertEquals("N", u.withFullName("N").fullName());
        assertEquals("h2", u.withPasswordHash("h2").passwordHash());
        assertEquals("p", u.withPhotoPath("p").photoPath());
        assertFalse(u.isAdmin());
        assertTrue(new User(1, "a", "h", "A", Role.ADMIN, null).isAdmin());
    }

    @Test
    void filterAndSort() {
        Transaction a = tx(1, "Gaji", 500, TransactionType.INCOME, 0);
        Transaction b = tx(2, "makan", 20, TransactionType.EXPENSE, 5);
        Transaction c = tx(3, "Bonus", 100, TransactionType.INCOME, 10);
        assertTrue(TransactionTypeFilter.ALL.matches(a));
        assertTrue(TransactionTypeFilter.INCOME.matches(a));
        assertFalse(TransactionTypeFilter.INCOME.matches(b));
        assertTrue(TransactionTypeFilter.EXPENSE.matches(b));
        assertEquals("Semua", TransactionTypeFilter.ALL.label());

        List<Transaction> all = List.of(a, b, c);
        assertEquals(List.of(c, b, a), all.stream().sorted(SortOption.NEWEST_FIRST.comparator()).toList());
        assertEquals(List.of(a, b, c), all.stream().sorted(SortOption.OLDEST_FIRST.comparator()).toList());
        assertEquals(List.of(a, c, b), all.stream().sorted(SortOption.AMOUNT_HIGH.comparator()).toList());
        assertEquals(List.of(b, c, a), all.stream().sorted(SortOption.AMOUNT_LOW.comparator()).toList());
        assertEquals(List.of(c, a, b), all.stream().sorted(SortOption.DESCRIPTION_AZ.comparator()).toList());
        assertEquals(List.of(a, c, b), all.stream().sorted(SortOption.TYPE_FIRST.comparator()).toList());
        // id null dianggap 0 pada pengurutan waktu
        Transaction n1 = tx(null, "x", 1, TransactionType.INCOME, 0);
        Transaction n2 = tx(7, "y", 1, TransactionType.INCOME, 0);
        assertEquals(List.of(n1, n2), List.of(n2, n1).stream().sorted(SortOption.OLDEST_FIRST.comparator()).toList());
        assertEquals("Terbaru", SortOption.NEWEST_FIRST.label());
    }
}
