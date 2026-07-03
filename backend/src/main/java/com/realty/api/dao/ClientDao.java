package com.realty.api.dao;

import com.realty.api.model.Client;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ClientDao {

    private final JdbcTemplate jdbc;

    public ClientDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Client> CLIENT_MAPPER = (rs, rowNum) ->
            new Client(rs.getString("client_id"), rs.getString("client_name"), rs.getString("contact"));

    public List<Client> findAll() {
        return jdbc.query("SELECT * FROM Client ORDER BY client_name", CLIENT_MAPPER);
    }

    public Client findById(String clientId) {
        List<Client> results = jdbc.query("SELECT * FROM Client WHERE client_id = ?", CLIENT_MAPPER, clientId);
        return results.isEmpty() ? null : results.get(0);
    }

    public int insert(Client client) {
        return jdbc.update("INSERT INTO Client (client_id, client_name, contact) VALUES (?, ?, ?)",
                client.getClientId(), client.getClientName(), client.getContact());
    }

    public String nextClientId() {
        Integer max = jdbc.queryForObject(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(client_id, 2) AS UNSIGNED)), 9000) FROM Client WHERE client_id REGEXP '^C[0-9]+$'",
                Integer.class);
        return "C" + (max + 1);
    }
}
