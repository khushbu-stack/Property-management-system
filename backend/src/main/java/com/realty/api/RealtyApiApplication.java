package com.realty.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CS241 Project - Real Estate Office DBMS
 *
 * Entry point for the REST API. All database access goes through
 * plain JDBC (Spring's JdbcTemplate) -- no JPA/Hibernate -- so that
 * every SQL statement executed by this application is hand-written
 * and visible in the DAO classes under com.realty.api.dao.
 */
@SpringBootApplication
public class RealtyApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(RealtyApiApplication.class, args);
    }
}
