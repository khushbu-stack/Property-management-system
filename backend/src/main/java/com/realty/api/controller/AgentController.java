package com.realty.api.controller;

import com.realty.api.dao.AgentDao;
import com.realty.api.model.Agent;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentDao agentDao;

    public AgentController(AgentDao agentDao) {
        this.agentDao = agentDao;
    }

    @GetMapping
    public List<Agent> all() {
        return agentDao.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Agent> getOne(@PathVariable int id) {
        Agent agent = agentDao.findById(id);
        if (agent == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(agent);
    }

    /** Lightweight "login" for the Agent portal -- look up by agent ID. */
    @GetMapping("/{id}/login")
    public ResponseEntity<Agent> login(@PathVariable int id) {
        Agent agent = agentDao.findByIdForLogin(id);
        if (agent == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(agent);
    }
}
