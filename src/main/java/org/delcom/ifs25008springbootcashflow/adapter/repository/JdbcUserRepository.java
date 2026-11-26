package org.delcom.ifs25008springbootcashflow.adapter.repository;

import org.delcom.ifs25008springbootcashflow.domain.entity.Role;
import org.delcom.ifs25008springbootcashflow.domain.entity.User;
import org.delcom.ifs25008springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25008springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25008springbootcashflow.domain.repository.IUserRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

public class JdbcUserRepository implements IUserRepository {
    private static final String COLS = "id, username, password_hash, full_name, role, photo_path";
    private final DataSource ds;

    public JdbcUserRepository(DataSource ds) {
        this.ds = ds;
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("full_name"), Role.valueOf(rs.getString("role")), rs.getString("photo_path"));
    }

    @Override
    public User save(User u) throws DomainException {
        try (Connection c = ds.getConnection()) {
            if (u.id() == null) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO users (username, password_hash, full_name, role, photo_path) VALUES (?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, u.username());
                    ps.setString(2, u.passwordHash());
                    ps.setString(3, u.fullName());
                    ps.setString(4, u.role().name());
                    ps.setString(5, u.photoPath());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        return u.withId(keys.getInt("id"));
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE users SET username=?, password_hash=?, full_name=?, role=?, photo_path=? WHERE id=?")) {
                ps.setString(1, u.username());
                ps.setString(2, u.passwordHash());
                ps.setString(3, u.fullName());
                ps.setString(4, u.role().name());
                ps.setString(5, u.photoPath());
                ps.setInt(6, u.id());
                ps.executeUpdate();
                return u;
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new ValidationException("Username '" + u.username() + "' sudah dipakai");
            }
            throw SchemaInitializer.wrap("menyimpan user", e);
        }
    }

    @Override
    public Optional<User> findById(Integer id) throws DomainException {
        return queryOne("SELECT " + COLS + " FROM users WHERE id=?", id);
    }

    @Override
    public Optional<User> findByUsername(String username) throws DomainException {
        return queryOne("SELECT " + COLS + " FROM users WHERE LOWER(username)=LOWER(?)", username);
    }

    private Optional<User> queryOne(String sql, Object param) throws DomainException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw SchemaInitializer.wrap("membaca user", e);
        }
    }

    @Override
    public List<User> findAll() throws DomainException {
        List<User> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM users ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(map(rs));
            }
            return out;
        } catch (SQLException e) {
            throw SchemaInitializer.wrap("membaca daftar user", e);
        }
    }

    @Override
    public void deleteById(Integer id) throws DomainException {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw SchemaInitializer.wrap("menghapus user", e);
        }
    }
}
