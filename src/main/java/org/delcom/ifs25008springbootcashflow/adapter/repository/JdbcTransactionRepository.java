package org.delcom.ifs25008springbootcashflow.adapter.repository;

import org.delcom.ifs25008springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25008springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.repository.ITransactionRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

public class JdbcTransactionRepository implements ITransactionRepository {
    private static final String COLS = "id, user_id, description, amount, type, proof_path, created_at";
    private final DataSource ds;

    public JdbcTransactionRepository(DataSource ds) {
        this.ds = ds;
    }

    private static Transaction map(ResultSet rs) throws SQLException {
        return new Transaction(rs.getInt("id"), rs.getInt("user_id"), rs.getString("description"),
                rs.getLong("amount"), TransactionType.valueOf(rs.getString("type")),
                rs.getString("proof_path"), rs.getTimestamp("created_at").toLocalDateTime());
    }

    @Override
    public Transaction save(Transaction t) throws DomainException {
        try (Connection c = ds.getConnection()) {
            if (t.id() == null) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO transactions (user_id, description, amount, type, proof_path, created_at) VALUES (?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, t.userId());
                    ps.setString(2, t.description());
                    ps.setLong(3, t.amount());
                    ps.setString(4, t.type().name());
                    ps.setString(5, t.proofPath());
                    ps.setTimestamp(6, Timestamp.valueOf(t.createdAt()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        return t.withId(keys.getInt("id"));
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE transactions SET user_id=?, description=?, amount=?, type=?, proof_path=?, created_at=? WHERE id=?")) {
                ps.setInt(1, t.userId());
                ps.setString(2, t.description());
                ps.setLong(3, t.amount());
                ps.setString(4, t.type().name());
                ps.setString(5, t.proofPath());
                ps.setTimestamp(6, Timestamp.valueOf(t.createdAt()));
                ps.setInt(7, t.id());
                ps.executeUpdate();
                return t;
            }
        } catch (SQLException e) {
            throw SchemaInitializer.wrap("menyimpan transaksi", e);
        }
    }

    @Override
    public Optional<Transaction> findById(Integer id) throws DomainException {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM transactions WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SchemaInitializer.wrap("membaca transaksi", e);
        }
    }

    @Override
    public List<Transaction> findAll() throws DomainException {
        return list("SELECT " + COLS + " FROM transactions ORDER BY created_at DESC, id DESC", null);
    }

    @Override
    public List<Transaction> findByUserId(int userId) throws DomainException {
        return list("SELECT " + COLS + " FROM transactions WHERE user_id=? ORDER BY created_at DESC, id DESC", userId);
    }

    private List<Transaction> list(String sql, Integer param) throws DomainException {
        List<Transaction> out = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(map(rs));
                }
            }
            return out;
        } catch (SQLException e) {
            throw SchemaInitializer.wrap("membaca daftar transaksi", e);
        }
    }

    @Override
    public void deleteById(Integer id) throws DomainException {
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM transactions WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw SchemaInitializer.wrap("menghapus transaksi", e);
        }
    }
}
