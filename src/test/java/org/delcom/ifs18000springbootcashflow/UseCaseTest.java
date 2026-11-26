package org.delcom.ifs18000springbootcashflow;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs18000springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs18000springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs18000springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs18000springbootcashflow.domain.entity.*;
import org.delcom.ifs18000springbootcashflow.domain.exception.*;
import org.delcom.ifs18000springbootcashflow.usecase.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseCaseTest {
    private UserRepository users;
    private TransactionRepository txs;
    private AuthUseCase auth;
    private UserUseCase userUc;
    private FinanceUseCase finance;
    private FinanceAiUseCase ai;

    @BeforeEach
    void setUp() {
        users = new UserRepository();
        txs = new TransactionRepository();
        auth = new AuthUseCase(users);
        userUc = new UserUseCase(users);
        finance = new FinanceUseCase(txs);
        ai = new FinanceAiUseCase(new InMemoryFinanceAiService(), txs);
    }

    @Test
    void registerLoginAndRootAdmin() throws Exception {
        User u = auth.register(" budi ", "rahasia", " Budi S ");
        assertEquals("budi", u.username());
        assertEquals("Budi S", u.fullName());
        assertEquals(Role.USER, u.role());
        assertThrows(ValidationException.class, () -> auth.register("budi", "rahasia", "X"));
        assertThrows(ValidationException.class, () -> auth.register("ab", "rahasia", "X"));
        assertThrows(ValidationException.class, () -> auth.register(null, "rahasia", "X"));
        assertThrows(ValidationException.class, () -> auth.register("a b c", "rahasia", "X"));
        assertThrows(ValidationException.class, () -> auth.register("cindy", "123", "X"));
        assertThrows(ValidationException.class, () -> auth.register("cindy", null, "X"));
        assertThrows(ValidationException.class, () -> auth.register("cindy", "rahasia", " "));
        assertThrows(ValidationException.class, () -> auth.register("cindy", "rahasia", null));

        assertEquals(u.id(), auth.login("budi", "rahasia").id());
        assertThrows(ValidationException.class, () -> auth.login("budi", "salah"));
        assertThrows(ValidationException.class, () -> auth.login("nobody", "rahasia"));
        assertThrows(ValidationException.class, () -> auth.login(" ", "x"));
        assertThrows(ValidationException.class, () -> auth.login("budi", ""));
        assertThrows(ValidationException.class, () -> auth.login(null, null));

        User admin = auth.ensureRootAdmin("admin", "admin");
        assertTrue(admin.isAdmin());
        assertEquals(admin.id(), auth.ensureRootAdmin("admin", "lain").id());
        assertThrows(ValidationException.class, () -> auth.ensureRootAdmin("", "x"));
        assertThrows(ValidationException.class, () -> auth.ensureRootAdmin("a", ""));
        assertThrows(ValidationException.class, () -> auth.ensureRootAdmin("a", null));
        assertThrows(ValidationException.class, () -> auth.ensureRootAdmin(null, "a"));
    }

    @Test
    void userUseCase() throws Exception {
        User a = auth.register("andi", "rahasia", "Andi");
        User b = auth.register("bella", "rahasia", "Bella");
        assertEquals(List.of(a.id(), b.id()), userUc.listUsers().stream().map(User::id).toList());
        assertEquals("Andi", userUc.getUser(a.id()).fullName());
        assertThrows(EntityNotFoundException.class, () -> userUc.getUser(99));

        User up = userUc.updateProfile(a.id(), " Andi Baru ", "passbaru");
        assertEquals("Andi Baru", up.fullName());
        assertNotNull(auth.login("andi", "passbaru"));
        assertEquals("Andi Baru", userUc.updateProfile(a.id(), "Andi Baru", null).fullName());
        assertNotNull(auth.login("andi", "passbaru"));
        assertNotNull(userUc.updateProfile(a.id(), "Andi Baru", "").fullName());
        assertThrows(ValidationException.class, () -> userUc.updateProfile(a.id(), " ", null));
        assertThrows(ValidationException.class, () -> userUc.updateProfile(a.id(), null, null));
        assertThrows(ValidationException.class, () -> userUc.updateProfile(a.id(), "X", "12"));

        assertEquals("uploads/f.png", userUc.updatePhoto(a.id(), "uploads/f.png").photoPath());
        assertThrows(ValidationException.class, () -> userUc.updatePhoto(a.id(), " "));
        assertThrows(ValidationException.class, () -> userUc.updatePhoto(a.id(), null));
    }

    @Test
    void financeCrudBalanceAndQuery() throws Exception {
        User u = auth.register("budi", "rahasia", "Budi");
        User other = auth.register("cici", "rahasia", "Cici");
        Transaction salary = finance.addTransaction(u.id(), "Gaji", 5_000_000L, TransactionType.INCOME, null);
        finance.addTransaction(u.id(), "Makan siang", "25.000", TransactionType.EXPENSE, "uploads/a.png");
        finance.addTransaction(u.id(), "Bonus", 1_000_000L, TransactionType.INCOME, " ");
        finance.addTransaction(other.id(), "Punya orang", 1L, TransactionType.INCOME, null);

        List<Transaction> list = finance.listTransactions(u.id());
        assertEquals(3, list.size());
        assertEquals("Bonus", list.get(0).description()); // terbaru di atas
        assertNull(list.get(0).proofPath());

        FinanceUseCase.Balance b = finance.getBalance(u.id());
        assertEquals(3, b.count());
        assertEquals(6_000_000L, b.income());
        assertEquals(25_000L, b.expense());
        assertEquals(5_975_000L, b.balance());

        assertEquals(1, finance.listTransactions(u.id(), " MAKAN ", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST).size());
        assertEquals(2, finance.listTransactions(u.id(), null, TransactionTypeFilter.INCOME, null).size());
        assertEquals(5_000_000L, finance.listTransactions(u.id(), "", TransactionTypeFilter.INCOME,
                SortOption.AMOUNT_HIGH).get(0).amount());
        assertEquals(3, finance.listTransactions(u.id(), null, null, SortOption.OLDEST_FIRST).size());

        assertThrows(ValidationException.class, () -> finance.addTransaction(0, "x", 1L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), " ", 1L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), null, 1L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), "x".repeat(501), 1L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), "x", 0L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), "x", -5L, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), "x", 5L, null, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), "x", "abc", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), "x", " ", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(u.id(), "x", (String) null, TransactionType.INCOME, null));

        assertThrows(ValidationException.class, () -> finance.getTransaction(0));
        assertThrows(EntityNotFoundException.class, () -> finance.getTransaction(999));
        assertEquals("Gaji", finance.getTransaction(salary.id()).description());
        assertThrows(EntityNotFoundException.class, () -> finance.deleteTransaction(other.id(), salary.id()));
        finance.deleteTransaction(u.id(), salary.id());
        assertEquals(975_000L, finance.getBalance(u.id()).balance());
        assertEquals(0, finance.getBalance(12345).count());
    }

    @Test
    void aiUseCase() throws Exception {
        User u = auth.register("budi", "rahasia", "Budi");
        List<AiGeneratedTransaction> items = ai.generateTransactions("  beli kopi  ");
        assertEquals(2, items.size());
        assertEquals(2, ai.saveGeneratedTransactions(u.id(), items));
        assertEquals(2, finance.listTransactions(u.id()).size());
        assertThrows(ValidationException.class, () -> ai.generateTransactions(" "));
        assertThrows(ValidationException.class, () -> ai.generateTransactions(null));
        assertThrows(ValidationException.class, () -> ai.saveGeneratedTransactions(0, items));
        assertThrows(ValidationException.class, () -> ai.saveGeneratedTransactions(u.id(), List.of()));
        assertThrows(ValidationException.class, () -> ai.saveGeneratedTransactions(u.id(), null));

        FinanceAiUseCase junk = new FinanceAiUseCase(p -> List.of(
                new AiGeneratedTransaction(" ", 5, TransactionType.INCOME),
                new AiGeneratedTransaction(null, 5, TransactionType.INCOME),
                new AiGeneratedTransaction("a", 0, TransactionType.INCOME),
                new AiGeneratedTransaction("a", 5, null)), txs);
        assertThrows(ValidationException.class, () -> junk.generateTransactions("x"));
    }
}
