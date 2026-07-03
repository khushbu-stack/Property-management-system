package com.realty.api.dao;

import com.realty.api.model.Agent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AgentDao {

    private final JdbcTemplate jdbc;

    public AgentDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Agent> AGENT_MAPPER = (rs, rowNum) ->
            new Agent(rs.getInt("agent_id"), rs.getString("name"), rs.getString("phone_no"));

    public List<Agent> findAll() {
        return jdbc.query("SELECT * FROM Agent ORDER BY name", AGENT_MAPPER);
    }

    public Agent findById(int agentId) {
        List<Agent> results = jdbc.query("SELECT * FROM Agent WHERE agent_id = ?", AGENT_MAPPER, agentId);
        return results.isEmpty() ? null : results.get(0);
    }

    /** Simple login lookup by agent_id -- used by the Agent portal "log in" screen. */
    public Agent findByIdForLogin(int agentId) {
        return findById(agentId);
    }

    public int insert(Agent agent) {
        return jdbc.update("INSERT INTO Agent (agent_id, name, phone_no) VALUES (?, ?, ?)",
                agent.getAgentId(), agent.getName(), agent.getPhoneNo());
    }
}
