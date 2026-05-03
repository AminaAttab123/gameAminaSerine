package com.game.controller;

import com.game.dao.GameSessionDao;
import com.game.model.GameSession;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/sauvegarde")
public class SaveController {

    @Autowired
    private GameSessionDao sessionDao;

    @PostMapping("/sauvegarder")
    public String sauvegarder(HttpSession httpSession) {
        Long id = (Long) httpSession.getAttribute("sessionId");
        GameSession session = sessionDao.findById(id);
        session.setSavedAt(LocalDateTime.now());
        sessionDao.save(session);
        return "redirect:/jeu/jouer?sauvegarde=true";
    }

    @GetMapping("/charger")
    public String afficherSauvegardes(HttpSession httpSession, Model model) {
        Long id = (Long) httpSession.getAttribute("sessionId");
        if (id == null) return "redirect:/jeu/accueil";

        GameSession courante = sessionDao.findById(id);
        List<GameSession> sauvegardes =
            sessionDao.findSavedByPlayer(courante.getPlayerId());

        model.addAttribute("partiesSauvegardees", sauvegardes);
        model.addAttribute("joueur", courante.getPlayer());
        return "charger";
    }

    @GetMapping("/reprendre/{sessionId}")
    public String reprendre(@PathVariable("sessionId") Long sessionId,
                            HttpSession httpSession) {
        httpSession.setAttribute("sessionId", sessionId);
        return "redirect:/jeu/jouer";
    }
}