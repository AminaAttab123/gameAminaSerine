package com.game.dao;

import com.game.model.GameSession;
import com.game.model.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.List;

@Repository
public class GameSessionDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlayerDao playerDao;

    // Convertir une ligne SQL en objet GameSession
    private final RowMapper<GameSession> sessionMapper = new RowMapper<GameSession>() {
        @Override
        public GameSession mapRow(ResultSet rs, int rowNum) throws SQLException {
            GameSession s = new GameSession();
            s.setId(rs.getLong("id"));
            s.setPlayerId(rs.getLong("player_id"));
            s.setSecretNumber(rs.getInt("secret_number"));
            s.setAttemptsLeft(rs.getInt("attempts_left"));
            s.setMaxAttempts(rs.getInt("max_attempts"));
            s.setDifficulty(rs.getString("difficulty"));
            s.setRangeMax(rs.getInt("range_max"));
            s.setCompleted(rs.getBoolean("completed"));
            s.setWon(rs.getBoolean("won"));
            s.setScore(rs.getInt("score"));
            Timestamp savedAt = rs.getTimestamp("saved_at");
            if (savedAt != null) {
                s.setSavedAt(savedAt.toLocalDateTime());
            }
            return s;
        }
    };

    // Trouver une session par ID et charger le Player associé
    public GameSession findById(Long id) {
        String sql = "SELECT * FROM game_sessions WHERE id = ?";
        List<GameSession> results = jdbcTemplate.query(sql, sessionMapper, id);
        if (results.isEmpty()) return null;

        GameSession session = results.get(0);

        // Charger le Player manuellement (pas d'ORM ici)
        Player player = playerDao.findById(session.getPlayerId());
        session.setPlayer(player);

        return session;
    }

    // Sauvegarder (INSERT ou UPDATE)
    public GameSession save(GameSession session) {
        if (session.getId() == null) {
            // Nouvelle session — INSERT
            String sql = "INSERT INTO game_sessions " +
                "(player_id, secret_number, attempts_left, max_attempts, " +
                "difficulty, range_max, completed, won, score) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1,    session.getPlayerId());
                ps.setInt(2,     session.getSecretNumber());
                ps.setInt(3,     session.getAttemptsLeft());
                ps.setInt(4,     session.getMaxAttempts());
                ps.setString(5,  session.getDifficulty());
                ps.setInt(6,     session.getRangeMax());
                ps.setBoolean(7, session.isCompleted());
                ps.setBoolean(8, session.isWon());
                ps.setInt(9,     session.getScore());
                return ps;
            }, keyHolder);

            session.setId(keyHolder.getKey().longValue());

        } else {
            // Session existante — UPDATE
            String sql = "UPDATE game_sessions SET " +
                "attempts_left = ?, completed = ?, won = ?, score = ?, saved_at = ? " +
                "WHERE id = ?";

            jdbcTemplate.update(sql,
                session.getAttemptsLeft(),
                session.isCompleted(),
                session.isWon(),
                session.getScore(),
                session.getSavedAt() != null
                    ? Timestamp.valueOf(session.getSavedAt()) : null,
                session.getId()
            );
        }
        return session;
    }

    // Trouver les parties non terminées d'un joueur (pour la sauvegarde)
    public List<GameSession> findSavedByPlayer(Long playerId) {
        String sql = "SELECT * FROM game_sessions " +
                     "WHERE player_id = ? AND completed = false AND saved_at IS NOT NULL";
        List<GameSession> sessions = jdbcTemplate.query(sql, sessionMapper, playerId);

        // Charger le Player pour chaque session
        Player player = playerDao.findById(playerId);
        for (GameSession s : sessions) {
            s.setPlayer(player);
        }
        return sessions;
    }
}