package tn.unishop.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import tn.unishop.model.Produit;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Seul point d'acces SQL a la table {@code produit}.
 * Toute la JDBC est isolee ici (JdbcTemplate) : les services ne voient que des objets metier.
 */
@Repository
public class ProduitRepository {

    private static final String SELECT = "SELECT id, nom, description, prix, categorie, stock FROM produit";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Produit> rowMapper = (rs, rowNum) -> new Produit(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("description"),
            rs.getBigDecimal("prix"),
            rs.getString("categorie"),
            rs.getInt("stock"));

    public ProduitRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Produit> findAll() {
        return jdbcTemplate.query(SELECT + " ORDER BY nom, id", rowMapper);
    }

    public List<Produit> findByCategorieIgnoreCase(String categorie) {
        return jdbcTemplate.query(
                SELECT + " WHERE LOWER(categorie) = LOWER(?) ORDER BY nom, id",
                rowMapper,
                categorie.trim());
    }

    public List<Produit> rechercher(String terme) {
        String pattern = "%" + terme.trim() + "%";
        return jdbcTemplate.query(
                SELECT + " WHERE nom LIKE ? OR categorie LIKE ? ORDER BY nom, id",
                rowMapper,
                pattern,
                pattern);
    }

    public Optional<Produit> findById(long id) {
        return jdbcTemplate.query(SELECT + " WHERE id = ?", rowMapper, id).stream().findFirst();
    }

    /** Verrouille la ligne produit pour la duree de la transaction de commande. */
    public Optional<Produit> findByIdForUpdate(long id) {
        return jdbcTemplate.query(SELECT + " WHERE id = ? FOR UPDATE", rowMapper, id).stream().findFirst();
    }

    public long insert(Produit produit) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO produit(nom, description, prix, categorie, stock) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setString(4, produit.getCategorie());
            ps.setInt(5, produit.getStock());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Identifiant du produit non généré.");
        }
        return key.longValue();
    }

    public int update(long id, Produit produit) {
        return jdbcTemplate.update(
                "UPDATE produit SET nom = ?, description = ?, prix = ?, categorie = ?, stock = ? WHERE id = ?",
                produit.getNom(),
                produit.getDescription(),
                produit.getPrix(),
                produit.getCategorie(),
                produit.getStock(),
                id);
    }

    public int deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM produit WHERE id = ?", id);
    }

    /**
     * Decremente le stock en une seule instruction conditionnelle.
     * Retourne 0 si le stock est devenu insuffisant entre-temps.
     */
    public int decrementerStock(long id, int quantite) {
        return jdbcTemplate.update(
                "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?",
                quantite, id, quantite);
    }
}
