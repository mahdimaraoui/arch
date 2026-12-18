package tn.unishop.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import tn.unishop.model.Client;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/** Seul point d'acces SQL a la table {@code client}. */
@Repository
public class ClientRepository {

    private static final String SELECT = "SELECT id, nom, email FROM client";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Client> rowMapper = (rs, rowNum) -> new Client(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("email"));

    public ClientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Client> findAll() {
        return jdbcTemplate.query(SELECT + " ORDER BY nom, id", rowMapper);
    }

    public Optional<Client> findById(long id) {
        return jdbcTemplate.query(SELECT + " WHERE id = ?", rowMapper, id).stream().findFirst();
    }

    public long insert(Client client) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO client(nom, email) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, client.getNom());
            ps.setString(2, client.getEmail());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Identifiant du client non généré.");
        }
        return key.longValue();
    }

    public int update(long id, Client client) {
        return jdbcTemplate.update(
                "UPDATE client SET nom = ?, email = ? WHERE id = ?",
                client.getNom(), client.getEmail(), id);
    }

    public int deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM client WHERE id = ?", id);
    }
}
