package com.realty.api.dao;

import com.realty.api.model.Property;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/**
 * All Property-related SQL lives here, written as plain JDBC against
 * JdbcTemplate (no JPA/Hibernate). Each public method maps directly to
 * a feature in the spec; the required queries are called out explicitly
 * in comments using the same letters as the project description.
 */
@Repository
public class PropertyDao {

    private final JdbcTemplate jdbc;

    public PropertyDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Property> PROPERTY_MAPPER = (rs, rowNum) -> {
        Property p = new Property();
        p.setPropertyId(rs.getInt("property_id"));
        p.setAddress(rs.getString("address"));
        p.setLocality(rs.getString("locality"));
        p.setCity(rs.getString("city"));
        p.setYearBuild((Integer) rs.getObject("year_build"));
        if (rs.getDate("listing_date") != null) {
            p.setListingDate(rs.getDate("listing_date").toLocalDate());
        }
        p.setStatus(rs.getString("status"));
        p.setBedrooms((Integer) rs.getObject("bedrooms"));
        p.setSize((Integer) rs.getObject("size"));
        p.setOwnerName(rs.getString("owner_name"));
        p.setAgentId((Integer) rs.getObject("agent_id"));
        Object price = rs.getObject("price");
        p.setPrice(price == null ? null : ((Number) price).longValue());
        p.setListingType(rs.getString("listing_type"));
        try {
            p.setAgentName(rs.getString("agent_name"));
        } catch (Exception ignored) {
            // agent_name only present when the query joins Agent
        }
        return p;
    };

    /** All properties, most recently listed first -- used by the public listings view. */
    public List<Property> findAll() {
        String sql = """
            SELECT p.*, a.name AS agent_name
            FROM Property p
            LEFT JOIN Agent a ON a.agent_id = p.agent_id
            ORDER BY p.listing_date DESC
            """;
        return jdbc.query(sql, PROPERTY_MAPPER);
    }

    public Property findById(int propertyId) {
        String sql = """
            SELECT p.*, a.name AS agent_name
            FROM Property p
            LEFT JOIN Agent a ON a.agent_id = p.agent_id
            WHERE p.property_id = ?
            """;
        List<Property> results = jdbc.query(sql, PROPERTY_MAPPER, propertyId);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Required query (a): houses in {city} built later than {year},
     * available for rent.
     */
    public List<Property> findNewAvailableRentals(String city, int builtAfterYear) {
        String sql = """
            SELECT p.*, a.name AS agent_name
            FROM Property p
            LEFT JOIN Agent a ON a.agent_id = p.agent_id
            WHERE p.city = ? AND p.year_build > ?
              AND p.status = 'Available' AND p.listing_type = 'rent'
            ORDER BY p.year_build DESC
            """;
        return jdbc.query(sql, PROPERTY_MAPPER, city, builtAfterYear);
    }

    /**
     * Required query (b): addresses of houses in {city} costing between
     * {minPrice} and {maxPrice} (sale listings).
     */
    public List<Property> findByPriceRange(String city, long minPrice, long maxPrice) {
        String sql = """
            SELECT p.*, a.name AS agent_name
            FROM Property p
            LEFT JOIN Agent a ON a.agent_id = p.agent_id
            WHERE p.city = ? AND p.listing_type = 'sale'
              AND p.price BETWEEN ? AND ?
            ORDER BY p.price ASC
            """;
        return jdbc.query(sql, PROPERTY_MAPPER, city, minPrice, maxPrice);
    }

    /**
     * Required query (c): rental houses in {locality} with at least
     * {minBedrooms} bedrooms costing less than {maxMonthlyRent} per month.
     */
    public List<Property> findRentalsInLocality(String locality, int minBedrooms, long maxMonthlyRent) {
        String sql = """
            SELECT p.*, a.name AS agent_name
            FROM Property p
            LEFT JOIN Agent a ON a.agent_id = p.agent_id
            WHERE p.locality = ? AND p.bedrooms >= ?
              AND p.listing_type = 'rent' AND p.price < ?
            ORDER BY p.price ASC
            """;
        return jdbc.query(sql, PROPERTY_MAPPER, locality, minBedrooms, maxMonthlyRent);
    }

    /**
     * Required query (f): the most expensive house (sale listing) and the
     * house with the highest rent, in one call.
     */
    public List<Property> findMostExpensiveAndHighestRent() {
        String sql = """
            (SELECT p.*, a.name AS agent_name, 'most_expensive_sale' AS highlight
             FROM Property p LEFT JOIN Agent a ON a.agent_id = p.agent_id
             WHERE p.listing_type = 'sale'
             ORDER BY p.price DESC LIMIT 1)
            UNION ALL
            (SELECT p.*, a.name AS agent_name, 'highest_rent' AS highlight
             FROM Property p LEFT JOIN Agent a ON a.agent_id = p.agent_id
             WHERE p.listing_type = 'rent'
             ORDER BY p.price DESC LIMIT 1)
            """;
        return jdbc.query(sql, PROPERTY_MAPPER);
    }

    /** General-purpose search used by the public listings page. */
    public List<Property> search(String city, String locality, String status, String listingType,
                                  Integer minBedrooms, Long maxPrice) {
        StringBuilder sql = new StringBuilder("""
            SELECT p.*, a.name AS agent_name
            FROM Property p
            LEFT JOIN Agent a ON a.agent_id = p.agent_id
            WHERE 1=1
            """);
        List<Object> params = new java.util.ArrayList<>();

        if (city != null && !city.isBlank()) {
            sql.append(" AND p.city = ?");
            params.add(city);
        }
        if (locality != null && !locality.isBlank()) {
            sql.append(" AND p.locality LIKE ?");
            params.add("%" + locality + "%");
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND p.status = ?");
            params.add(status);
        }
        if (listingType != null && !listingType.isBlank()) {
            sql.append(" AND p.listing_type = ?");
            params.add(listingType);
        }
        if (minBedrooms != null) {
            sql.append(" AND p.bedrooms >= ?");
            params.add(minBedrooms);
        }
        if (maxPrice != null) {
            sql.append(" AND p.price <= ?");
            params.add(maxPrice);
        }
        sql.append(" ORDER BY p.listing_date DESC");

        return jdbc.query(sql.toString(), PROPERTY_MAPPER, params.toArray());
    }

    /** Insert a new property listing (used by the Agent portal). */
    public int insert(Property p) {
        String sql = """
            INSERT INTO Property
                (property_id, address, locality, city, year_build, listing_date,
                 status, bedrooms, size, owner_name, agent_id, price, listing_type)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        return jdbc.update(sql,
                p.getPropertyId(), p.getAddress(), p.getLocality(), p.getCity(),
                p.getYearBuild(), p.getListingDate(), p.getStatus(), p.getBedrooms(),
                p.getSize(), p.getOwnerName(), p.getAgentId(), p.getPrice(), p.getListingType());
    }

    /** Next free property_id, since the schema uses a plain int PK with no AUTO_INCREMENT. */
    public int nextPropertyId() {
        Integer max = jdbc.queryForObject("SELECT COALESCE(MAX(property_id), 100) FROM Property", Integer.class);
        return max + 1;
    }

    /** Update a property's status (e.g. mark Sold/Rented) -- used when an agent closes a deal. */
    public int updateStatus(int propertyId, String status) {
        return jdbc.update("UPDATE Property SET status = ? WHERE property_id = ?", status, propertyId);
    }

    public int deleteById(int propertyId) {
        return jdbc.update("DELETE FROM Property WHERE property_id = ?", propertyId);
    }

    public List<Property> findByAgent(int agentId) {
        String sql = """
            SELECT p.*, a.name AS agent_name
            FROM Property p
            LEFT JOIN Agent a ON a.agent_id = p.agent_id
            WHERE p.agent_id = ?
            ORDER BY p.listing_date DESC
            """;
        return jdbc.query(sql, PROPERTY_MAPPER, agentId);
    }

    /** Distinct localities, used to populate filter dropdowns in the UI. */
    public List<String> distinctLocalities() {
        return jdbc.queryForList(
                "SELECT DISTINCT locality FROM Property ORDER BY locality", String.class);
    }

    public List<String> distinctCities() {
        return jdbc.queryForList(
                "SELECT DISTINCT city FROM Property ORDER BY city", String.class);
    }
}
