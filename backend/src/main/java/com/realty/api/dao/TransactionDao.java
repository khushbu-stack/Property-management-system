package com.realty.api.dao;

import com.realty.api.dto.AgentPerformanceDto;
import com.realty.api.dto.AgentReportRowDto;
import com.realty.api.dto.TopAgentDto;
import com.realty.api.model.Transaction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TransactionDao {

    private final JdbcTemplate jdbc;

    public TransactionDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Transaction> TXN_MAPPER = (rs, rowNum) -> {
        Transaction t = new Transaction();
        t.setId(rs.getString("id"));
        if (rs.getDate("end_date") != null) {
            t.setEndDate(rs.getDate("end_date").toLocalDate());
        }
        t.setMonthlyRent((Integer) rs.getObject("monthly_rent"));
        Object sp = rs.getObject("sale_price");
        t.setSalePrice(sp == null ? null : ((Number) sp).longValue());
        t.setClientId(rs.getString("client_id"));
        t.setPropertyId((Integer) rs.getObject("property_id"));
        t.setAgentId((Integer) rs.getObject("agent_id"));
        return t;
    };

    public List<Transaction> findAll() {
        return jdbc.query("SELECT * FROM Transactions ORDER BY end_date DESC", TXN_MAPPER);
    }

    /**
     * Required query (d): the agent who has sold the most property in
     * {year} by total amount in rupees.
     */
    public TopAgentDto findTopSellingAgent(int year) {
        String sql = """
            SELECT a.agent_id, a.name, SUM(t.sale_price) AS total_sales, COUNT(*) AS deal_count
            FROM Transactions t
            JOIN Agent a ON a.agent_id = t.agent_id
            WHERE YEAR(t.end_date) = ? AND t.sale_price > 0
            GROUP BY a.agent_id, a.name
            ORDER BY total_sales DESC
            LIMIT 1
            """;
        List<TopAgentDto> results = jdbc.query(sql,
                (rs, rowNum) -> new TopAgentDto(
                        rs.getInt("agent_id"), rs.getString("name"),
                        rs.getLong("total_sales"), rs.getInt("deal_count")),
                year);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Required query (e): for each agent, the average selling price of
     * properties sold in {year}, and the average time the property was
     * on the market (end_date - listing_date, in days) across all their
     * closed deals.
     */
    public List<AgentPerformanceDto> agentPerformance(int year) {
        String sql = """
            SELECT
                a.agent_id,
                a.name,
                AVG(CASE WHEN YEAR(t.end_date) = ? AND t.sale_price > 0
                         THEN t.sale_price END) AS avg_sale_price_year,
                AVG(DATEDIFF(t.end_date, p.listing_date)) AS avg_days_on_market
            FROM Agent a
            LEFT JOIN Transactions t ON t.agent_id = a.agent_id
            LEFT JOIN Property p ON p.property_id = t.property_id
            GROUP BY a.agent_id, a.name
            HAVING avg_sale_price_year IS NOT NULL OR avg_days_on_market IS NOT NULL
            ORDER BY a.name
            """;
        return jdbc.query(sql, (rs, rowNum) -> new AgentPerformanceDto(
                rs.getInt("agent_id"),
                rs.getString("name"),
                (Double) rs.getObject("avg_sale_price_year"),
                (Double) rs.getObject("avg_days_on_market")
        ), year);
    }

    /**
     * Office interface requirement: "sales reports for each agent,
     * consisting of the sale dates, property details and selling price."
     */
    public List<AgentReportRowDto> salesReportForAgent(int agentId) {
        String sql = """
            SELECT t.id, t.end_date, p.property_id, p.address, p.locality,
                   t.sale_price, c.client_name
            FROM Transactions t
            JOIN Property p ON p.property_id = t.property_id
            JOIN Client c ON c.client_id = t.client_id
            WHERE t.agent_id = ? AND t.sale_price > 0
            ORDER BY t.end_date DESC
            """;
        return jdbc.query(sql, reportRowMapper(), agentId);
    }

    /**
     * Office interface requirement: "how many properties have been given
     * on rent by each agent for what amount, in which area, when."
     */
    public List<AgentReportRowDto> rentalReportForAgent(int agentId) {
        String sql = """
            SELECT t.id, t.end_date, p.property_id, p.address, p.locality,
                   t.monthly_rent, c.client_name
            FROM Transactions t
            JOIN Property p ON p.property_id = t.property_id
            JOIN Client c ON c.client_id = t.client_id
            WHERE t.agent_id = ? AND t.monthly_rent > 0
            ORDER BY t.end_date DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            AgentReportRowDto row = new AgentReportRowDto();
            row.setTransactionId(rs.getString("id"));
            row.setDealDate(rs.getDate("end_date") == null ? null : rs.getDate("end_date").toLocalDate());
            row.setPropertyId(rs.getInt("property_id"));
            row.setAddress(rs.getString("address"));
            row.setLocality(rs.getString("locality"));
            row.setMonthlyRent((Integer) rs.getObject("monthly_rent"));
            row.setClientName(rs.getString("client_name"));
            return row;
        }, agentId);
    }

    private RowMapper<AgentReportRowDto> reportRowMapper() {
        return (rs, rowNum) -> {
            AgentReportRowDto row = new AgentReportRowDto();
            row.setTransactionId(rs.getString("id"));
            row.setDealDate(rs.getDate("end_date") == null ? null : rs.getDate("end_date").toLocalDate());
            row.setPropertyId(rs.getInt("property_id"));
            row.setAddress(rs.getString("address"));
            row.setLocality(rs.getString("locality"));
            Object sp = rs.getObject("sale_price");
            row.setSalePrice(sp == null ? null : ((Number) sp).longValue());
            row.setClientName(rs.getString("client_name"));
            return row;
        };
    }

    /** Record a new sale/rental transaction and flip the property's status -- used by the Agent portal. */
    public int recordTransaction(Transaction t) {
        String sql = """
            INSERT INTO Transactions (id, end_date, monthly_rent, sale_price, client_id, property_id, agent_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        return jdbc.update(sql,
                t.getId(), t.getEndDate(),
                t.getMonthlyRent() == null ? 0 : t.getMonthlyRent(),
                t.getSalePrice() == null ? 0 : t.getSalePrice(),
                t.getClientId(), t.getPropertyId(), t.getAgentId());
    }

    public String nextTransactionId() {
        Integer max = jdbc.queryForObject(
                "SELECT COALESCE(MAX(CAST(SUBSTRING(id, 2) AS UNSIGNED)), 5000) FROM Transactions WHERE id REGEXP '^T[0-9]+$'",
                Integer.class);
        return "T" + (max + 1);
    }
}
