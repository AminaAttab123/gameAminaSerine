package com.game.dao;

import com.game.model.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

// @Repository = indique à Spring que cette classe accède à la base de données
@Repository
public class PlayerDao {

    // JdbcTemplate : outil Spring pour exécuter du SQL facilement
    // Evite d'ouvrir/fermer les connexions manuellement
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // RowMapper : indique comment convertir une ligne SQL en objet Player
    private final RowMapper<Player> playerMapper = new RowMapper<Player>() {
        @Override
        public Player mapRow(ResultSet rs, int rowNum) throws SQLException {
            Player p = new Player();
            p.setId(rs.getLong("id"));
            p.setUsername(rs.getString("username"));
            p.setTotalScore(rs.getInt("total_score"));
            return p;
        }
    };
 // Chercher un joueur par son ID
    public Player findById(Long id) {
        String sql = "SELECT * FROM players WHERE id = ?";
        List<Player> results = jdbcTemplate.query(sql, playerMapper, id);
        return results.isEmpty() ? null : results.get(0);
    }
    
    // Chercher un joueur par son nom
    public Player findByUsername(String username) {
        String sql = "SELECT * FROM players WHERE username = ?";
        List<Player> results = jdbcTemplate.query(sql, playerMapper, username);
        // Si trouvé retourne le joueur, sinon null
        return results.isEmpty() ? null : results.get(0);
    }

    // Créer un nouveau joueur et retourner son ID généré
    public Player save(Player player) {
        if (player.getId() == null) {
            // INSERT — nouveau joueur
            String sql = "INSERT INTO players (username, total_score) VALUES (?, ?)";

            // KeyHolder récupère l'ID auto-généré par MySQL
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, player.getUsername());
                ps.setInt(2, player.getTotalScore());
                return ps;
            }, keyHolder);

            player.setId(keyHolder.getKey().longValue());
        } else {
            // UPDATE — joueur existant
            String sql = "UPDATE players SET total_score = ? WHERE id = ?";
            jdbcTemplate.update(sql, player.getTotalScore(), player.getId());
        }
        return player;
    }
}