package com.game.service;

import com.game.dao.PlayerDao;
import com.game.model.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {

    @Autowired
    private PlayerDao playerDao;

    public Player trouverOuCreer(String username) {
        Player existant = playerDao.findByUsername(username);
        if (existant != null) {
            return existant;
        }
        Player nouveau = new Player(username);
        return playerDao.save(nouveau);
    }

    public Player sauvegarder(Player player) {
        return playerDao.save(player);
    }
}