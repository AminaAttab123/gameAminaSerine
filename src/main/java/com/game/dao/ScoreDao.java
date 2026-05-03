package com.game.dao;

import com.game.model.Player;
import com.game.model.Score;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.List;

@Repository
public class ScoreDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlayerDao playerDao;

    private final RowMapper<Score> scoreMapper = new RowMapper<Score>() {
        @Override
        public Score mapRow(ResultSet rs, int rowNum) throws SQLException {
            Score s = new Score();
            s.setId(rs.getLong("id"));
            s.setPlayerId(rs.getLong("player_id"));
            s.setPoints(rs.getInt("points"));
            s.setDifficulty(rs.getString("difficulty"));
            s.setAchievedAt(rs.getTimestamp("achieved_at").toLocalDateTime());
            return s;
        }
    };

    // Insérer un nouveau score
    public void save(Score score) {
        String sql = "INSERT INTO scores (player_id, points, difficulty) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1,   score.getPlayerId());
            ps.setInt(2,    score.getPoints());
            ps.setString(3, score.getDifficulty());
            return ps;
        }, keyHolder);
        score.setId(keyHolder.getKey().longValue());
    }

    // Top 10 scores avec les noms des joueurs
    public List<Score> findTop10() {
    String sql =
        "SELECT p.id AS player_id, p.username, p.total_score, " +
        "       MAX(s.difficulty) AS difficulty, MAX(s.achieved_at) AS achieved_at " +
        "FROM scores s " +
        "JOIN players p ON s.player_id = p.id " +
        "GROUP BY p.id, p.username, p.total_score " +
        "ORDER BY p.total_score DESC " +
        "LIMIT 10";

    return jdbcTemplate.query(sql, (rs, rowNum) -> {
        Score s = new Score();
        s.setDifficulty(rs.getString("difficulty"));
        s.setAchievedAt(rs.getTimestamp("achieved_at").toLocalDateTime());
        s.setPoints(rs.getInt("total_score"));

        Player p = new Player();
        p.setId(rs.getLong("player_id"));
        p.setUsername(rs.getString("username"));
        p.setTotalScore(rs.getInt("total_score"));
        s.setPlayer(p);

        return s;
    });
}
}