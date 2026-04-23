package com.exam.controller;

import com.exam.model.*;
import com.exam.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Controller
public class PlayerController {

    @Autowired private PlayerRepository playerRepo;
    @Autowired private IndexerRepository indexerRepo;
    @Autowired private PlayerIndexRepository piRepo;

    @GetMapping("/")
    public String listPlayers(Model model, @RequestParam(required = false) String error) {
        List<Object[]> results = piRepo.findAllPlayerIndexes();
        List<PlayerDTO> players = new ArrayList<>();
        for (Object[] row : results) {
            PlayerDTO dto = new PlayerDTO();
            dto.setPlayerIndexId((Integer) row[0]);
            dto.setPlayerId((Integer) row[1]);
            dto.setPlayerName((String) row[2]);
            dto.setPlayerAge((String) row[3]);
            dto.setIndexId((Integer) row[4]);
            dto.setIndexName((String) row[5]);
            dto.setValue(((Number) row[6]).floatValue());
            players.add(dto);
        }

        model.addAttribute("players", players);
        model.addAttribute("indexers", indexerRepo.findAll());
        model.addAttribute("error", error);
        return "index";
    }

    @PostMapping("/add")
    @Transactional
    public String addPlayer(@RequestParam String name, @RequestParam String age,
                            @RequestParam Integer indexId, @RequestParam String valueStr) {
        try {
            float value = Float.parseFloat(valueStr);
            Indexer idx = indexerRepo.findById(indexId).orElse(null);
            if (idx == null) return "redirect:/?error=Index not found";
            
            if (value < idx.getValueMin() || value > idx.getValueMax()) {
                return "redirect:/?error=Value must be between " + idx.getValueMin() + " and " + idx.getValueMax();
            }

            Player player = playerRepo.findByNameAndAge(name, age).orElse(null);
            if (player == null) {
                player = new Player();
                player.setName(name);
                player.setFullName(name);
                player.setAge(age);
                player.setIndexId(indexId);
                player = playerRepo.save(player);
            }

            PlayerIndex pi = new PlayerIndex();
            pi.setPlayerId(player.getPlayerId());
            pi.setIndexId(indexId);
            pi.setValue(value);
            piRepo.save(pi);

            return "redirect:/";
        } catch (NumberFormatException e) {
            return "redirect:/?error=Value must be a number";
        }
    }

    @GetMapping("/edit")
    public String showEditForm(@RequestParam Integer id, Model model, @RequestParam(required = false) String error) {
        List<Object[]> results = piRepo.findDTOById(id);
        if (results.isEmpty()) return "redirect:/";
        
        Object[] row = results.get(0);
        PlayerDTO dto = new PlayerDTO();
        dto.setPlayerIndexId((Integer) row[0]);
        dto.setPlayerId((Integer) row[1]);
        dto.setPlayerName((String) row[2]);
        dto.setPlayerAge((String) row[3]);
        dto.setIndexId((Integer) row[4]);
        dto.setIndexName((String) row[5]);
        dto.setValue(((Number) row[6]).floatValue());

        model.addAttribute("player", dto);
        model.addAttribute("indexers", indexerRepo.findAll());
        model.addAttribute("error", error);
        return "edit";
    }

    @PostMapping("/update")
    @Transactional
    public String updatePlayer(@RequestParam Integer piId, @RequestParam Integer playerId,
                               @RequestParam String name, @RequestParam String age,
                               @RequestParam Integer indexId, @RequestParam String valueStr) {
        try {
            float value = Float.parseFloat(valueStr);
            Indexer idx = indexerRepo.findById(indexId).orElse(null);
            if (idx == null) return "redirect:/edit?id=" + piId + "&error=Index not found";
            
            if (value < idx.getValueMin() || value > idx.getValueMax()) {
                return "redirect:/edit?id=" + piId + "&error=Value must be between " + idx.getValueMin() + " and " + idx.getValueMax();
            }

            Player player = playerRepo.findById(playerId).orElse(null);
            if (player != null) {
                player.setName(name);
                player.setFullName(name);
                player.setAge(age);
                playerRepo.save(player);
            }

            PlayerIndex pi = piRepo.findById(piId).orElse(null);
            if (pi != null) {
                pi.setIndexId(indexId);
                pi.setValue(value);
                piRepo.save(pi);
            }

            return "redirect:/";
        } catch (NumberFormatException e) {
            return "redirect:/edit?id=" + piId + "&error=Value must be a number";
        }
    }

    @GetMapping("/delete")
    @Transactional
    public String deletePlayer(@RequestParam Integer id) {
        piRepo.deleteById(id);
        return "redirect:/";
    }
}
