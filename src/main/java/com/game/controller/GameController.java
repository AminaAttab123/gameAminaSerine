package com.game.controller;

import com.game.dao.GameSessionDao;
import com.game.dao.ScoreDao;
import com.game.model.GameSession;
import com.game.model.Player;
import com.game.model.Score;
import com.game.service.GameService;
import com.game.service.PlayerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/jeu")
public class GameController {

    @Autowired private GameService    gameService;
    @Autowired private GameSessionDao sessionDao;
    @Autowired private PlayerService  playerService;
    @Autowired private ScoreDao       scoreDao;

    @GetMapping("/accueil")
    public String afficherAccueil(Model model) {
        model.addAttribute("niveaux", List.of("FACILE", "MOYEN", "DIFFICILE"));
        return "accueil";
    }

    @PostMapping("/demarrer")
    public String demarrerPartie(@RequestParam("username") String username,
                                 @RequestParam("difficulte") String difficulte,
                                 HttpSession httpSession) {
        Player joueur = playerService.trouverOuCreer(username);
        GameSession session = gameService.createSession(joueur, difficulte);
        sessionDao.save(session);

        // Initialiser la session HTTP
        httpSession.setAttribute("sessionId", session.getId());
        httpSession.setAttribute("rangeMin", 1);
        httpSession.setAttribute("rangeMax", session.getRangeMax());
        httpSession.setAttribute("historique", new ArrayList<int[]>());

        return "redirect:/jeu/jouer";
    }

    @GetMapping("/jouer")
    public String afficherJeu(HttpSession httpSession, Model model) {
        Long id = (Long) httpSession.getAttribute("sessionId");
        if (id == null) return "redirect:/jeu/accueil";

        GameSession session = sessionDao.findById(id);
        if (session == null || session.isCompleted()) return "redirect:/jeu/accueil";

        // Récupérer rangeMin depuis la session HTTP
        int rangeMin = httpSession.getAttribute("rangeMin") != null
                ? (int) httpSession.getAttribute("rangeMin") : 1;

        int rangeMax = httpSession.getAttribute("rangeMax") != null
                ? (int) httpSession.getAttribute("rangeMax") 
                : session.getRangeMax();
        // Récupérer l'historique
        List<int[]> historique = (List<int[]>) httpSession.getAttribute("historique");
        if (historique == null) historique = new ArrayList<>();

        // Calculer le score potentiel en Java (pas dans le HTML)
        int base;
        switch (session.getDifficulty()) {
            case "FACILE":    base = 100; break;
            case "MOYEN":     base = 200; break;
            case "DIFFICILE": base = 300; break;
            default:          base = 100;
        }
        int scorePotentiel = base * (session.getAttemptsLeft() + 1);

        // Calculer les suggestions (dichotomie)
        int suggMilieu = (rangeMin + rangeMax) / 2;
        int suggHaut   = (suggMilieu + rangeMax) / 2;
        int suggBas    = (rangeMin + suggMilieu) / 2;
       
        model.addAttribute("gameSession",    session);
        model.addAttribute("historique",     historique);
        model.addAttribute("rangeMin",       rangeMin);
        model.addAttribute("scorePotentiel", scorePotentiel);
        model.addAttribute("basePoints",     base);
        model.addAttribute("suggMilieu",     suggMilieu);
        model.addAttribute("suggHaut",       suggHaut);
        model.addAttribute("suggBas",        suggBas);

        return "jeu";
    }

    @PostMapping("/proposer")
    public String traiterProposition(@RequestParam("proposition") int proposition,
                                     HttpSession httpSession,
                                     Model model) {
        Long id = (Long) httpSession.getAttribute("sessionId");
        GameSession session = sessionDao.findById(id);

        String resultat = gameService.verifierProposition(session, proposition);

        // Mettre à jour la plage selon le résultat

        if ("PLUS_GRAND".equals(resultat)) {
            httpSession.setAttribute("rangeMin", proposition + 1);
        } else if ("PLUS_PETIT".equals(resultat)) {
            httpSession.setAttribute("rangeMax", proposition - 1);
           
        }

        // Ajouter à l'historique (insérer en tête de liste)
        List<int[]> historique = (List<int[]>) httpSession.getAttribute("historique");
        if (historique == null) historique = new ArrayList<>();
        int indiceTag = "PLUS_GRAND".equals(resultat) ? 1 : -1;
        historique.add(0, new int[]{proposition, indiceTag});
        httpSession.setAttribute("historique", historique);

        // Sauvegarde automatique
        session.setSavedAt(java.time.LocalDateTime.now());
        sessionDao.save(session);

        if ("GAGNE".equals(resultat) || "PERDU".equals(resultat)) {
            // Nettoyer la session HTTP
            httpSession.removeAttribute("historique");
            httpSession.removeAttribute("rangeMin");
            httpSession.removeAttribute("rangeMax");

            if ("GAGNE".equals(resultat)) {
                Score score = new Score();
                score.setPlayer(session.getPlayer());
                score.setPlayerId(session.getPlayerId());
                score.setPoints(session.getScore());
                score.setDifficulty(session.getDifficulty());
                scoreDao.save(score);

                Player joueur = session.getPlayer();
                joueur.setTotalScore(joueur.getTotalScore() + session.getScore());
                playerService.sauvegarder(joueur);
            }

            model.addAttribute("gameSession", session);
            model.addAttribute("resultat",    resultat);
            return "resultat";
        }

        return "redirect:/jeu/jouer";
    }

    @GetMapping("/scores")
    public String afficherScores(Model model) {
        model.addAttribute("scores", scoreDao.findTop10());
        return "scores";
    }

    @GetMapping("/quitter")
    public String quitterPartie(HttpSession httpSession) {
        httpSession.removeAttribute("sessionId");
        httpSession.removeAttribute("historique");
        httpSession.removeAttribute("rangeMin");
        httpSession.removeAttribute("rangeMax");
        return "redirect:/jeu/accueil";
    }
}