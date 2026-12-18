package tn.unishop.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import tn.unishop.model.Commande;
import tn.unishop.model.LigneCommande;
import tn.unishop.model.StatutCommande;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Seul point d'acces SQL aux tables {@code commande} et {@code lignecommande}.
 * La transaction englobante est pilotee par CommandeService (@Transactional).
 */
@Repository
public class CommandeRepository {

    private static final String SELECT_COMMANDE =
            "SELECT id, client_id, date_commande, statut, montant_total FROM commande";

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Commande> commandeRowMapper = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("date_commande");
        LocalDateTime dateCommande = ts != null ? ts.toLocalDateTime() : null;
        return new Commande(
                rs.getInt("id"),
                rs.getInt("client_id"),
                dateCommande,
                StatutCommande.valueOf(rs.getString("statut")),
                rs.getBigDecimal("montant_total"));
    };

    public CommandeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Commande> findAll() {
        return jdbcTemplate.query(SELECT_COMMANDE + " ORDER BY date_commande DESC, id DESC", commandeRowMapper);
    }

    public Optional<Commande> findById(long id) {
        return jdbcTemplate.query(SELECT_COMMANDE + " WHERE id = ?", commandeRowMapper, id)
                .stream().findFirst();
    }

    public long insert(long clientId, StatutCommande statut, BigDecimal montantTotal) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO commande(client_id, statut, montant_total) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, clientId);
            ps.setString(2, statut.name());
            ps.setBigDecimal(3, montantTotal);
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Identifiant de la commande non généré.");
        }
        return key.longValue();
    }

    public void insertLigne(long commandeId, long produitId, int quantite, BigDecimal prixUnitaire) {
        jdbcTemplate.update(
                "INSERT INTO lignecommande(commande_id, produit_id, quantite, prix_unitaire) VALUES (?, ?, ?, ?)",
                commandeId, produitId, quantite, prixUnitaire);
    }

    public List<LigneCommande> findLignesByCommandeId(long commandeId) {
        String sql = "SELECT l.commande_id, l.produit_id, p.nom AS produit_nom, l.quantite, l.prix_unitaire "
                + "FROM lignecommande l JOIN produit p ON p.id = l.produit_id "
                + "WHERE l.commande_id = ? ORDER BY l.produit_id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new LigneCommande(
                rs.getInt("commande_id"),
                rs.getInt("produit_id"),
                rs.getString("produit_nom"),
                rs.getInt("quantite"),
                rs.getBigDecimal("prix_unitaire")), commandeId);
    }

    public boolean existsByClientId(long clientId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM commande WHERE client_id = ?", Integer.class, clientId);
        return count != null && count > 0;
    }

    public boolean existsLigneByProduitId(long produitId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM lignecommande WHERE produit_id = ?", Integer.class, produitId);
        return count != null && count > 0;
    }

    public int updateStatut(long id, StatutCommande statut) {
        return jdbcTemplate.update(
                "UPDATE commande SET statut = ? WHERE id = ?", statut.name(), id);
    }
}
