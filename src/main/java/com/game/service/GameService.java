package com.game.service;

import com.game.model.GameSession;
import com.game.model.Player;
import org.springframework.stereotype.Service;
import java.util.Random;

@Service
public class GameService {

    private final Random random = new Random();

    public GameSession createSession(Player player, String difficulty) {
        GameSession session = new GameSession();
        session.setPlayer(player);
        session.setPlayerId(player.getId());
        session.setDifficulty(difficulty);
        session.setCompleted(false);
        session.setWon(false);
        session.setScore(0);

        switch (difficulty) {
            case "FACILE":
                session.setRangeMax(50);
                session.setMaxAttempts(5);
                break;
            case "MOYEN":
                session.setRangeMax(100);
                session.setMaxAttempts(7);
                break;
            case "DIFFICILE":
                session.setRangeMax(200);
                session.setMaxAttempts(10);
                break;
            default:
                session.setRangeMax(100);
                session.setMaxAttempts(7);
        }

        session.setSecretNumber(random.nextInt(session.getRangeMax()) + 1);
        session.setAttemptsLeft(session.getMaxAttempts());
        return session;
    }

    public String verifierProposition(GameSession session, int proposition) {
        session.setAttemptsLeft(session.getAttemptsLeft() - 1);

        if (proposition == session.getSecretNumber()) {
            session.setWon(true);
            session.setCompleted(true);
            int base;
            switch (session.getDifficulty()) {
                case "FACILE":    base = 100; break;
                case "MOYEN":     base = 200; break;
                case "DIFFICILE": base = 300; break;
                default:          base = 100;
            }
            session.setScore(base * (session.getAttemptsLeft() + 1));
            return "GAGNE";
        }

        if (session.getAttemptsLeft() == 0) {
            session.setCompleted(true);
            return "PERDU";
        }

        return proposition < session.getSecretNumber() ? "PLUS_GRAND" : "PLUS_PETIT";
    }
}