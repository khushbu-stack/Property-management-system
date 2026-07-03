package com.realty.api.controller;

import com.realty.api.dao.PropertyDao;
import com.realty.api.model.Property;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    private final PropertyDao propertyDao;

    public PropertyController(PropertyDao propertyDao) {
        this.propertyDao = propertyDao;
    }

    @GetMapping
    public List<Property> search(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String locality,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String listingType,
            @RequestParam(required = false) Integer minBedrooms,
            @RequestParam(required = false) Long maxPrice) {
        if (city == null && locality == null && status == null && listingType == null
                && minBedrooms == null && maxPrice == null) {
            return propertyDao.findAll();
        }
        return propertyDao.search(city, locality, status, listingType, minBedrooms, maxPrice);
    }

    @GetMapping("/{id}")
    public Property getOne(@PathVariable int id) {
        return propertyDao.findById(id);
    }

    @GetMapping("/agent/{agentId}")
    public List<Property> byAgent(@PathVariable int agentId) {
        return propertyDao.findByAgent(agentId);
    }

    @GetMapping("/filters/localities")
    public List<String> localities() {
        return propertyDao.distinctLocalities();
    }

    @GetMapping("/filters/cities")
    public List<String> cities() {
        return propertyDao.distinctCities();
    }

    // -------- Required queries (Project spec section 4.4) --------

    /** Query (a): houses in {city} built later than {year}, available for rent. */
    @GetMapping("/queries/new-available-rentals")
    public List<Property> queryA(
            @RequestParam(defaultValue = "Hyderabad") String city,
            @RequestParam(defaultValue = "2023") int builtAfterYear) {
        return propertyDao.findNewAvailableRentals(city, builtAfterYear);
    }

    /** Query (b): addresses of houses costing between minPrice and maxPrice. */
    @GetMapping("/queries/price-range")
    public List<Property> queryB(
            @RequestParam(defaultValue = "Hyderabad") String city,
            @RequestParam(defaultValue = "2000000") long minPrice,
            @RequestParam(defaultValue = "6000000") long maxPrice) {
        return propertyDao.findByPriceRange(city, minPrice, maxPrice);
    }

    /** Query (c): rentals in {locality}, at least {minBedrooms} bedrooms, under {maxMonthlyRent}/month. */
    @GetMapping("/queries/rentals-in-locality")
    public List<Property> queryC(
            @RequestParam(defaultValue = "GSRoad") String locality,
            @RequestParam(defaultValue = "2") int minBedrooms,
            @RequestParam(defaultValue = "15000") long maxMonthlyRent) {
        return propertyDao.findRentalsInLocality(locality, minBedrooms, maxMonthlyRent);
    }

    /** Query (f): most expensive house and the house with the highest rent. */
    @GetMapping("/queries/extremes")
    public List<Property> queryF() {
        return propertyDao.findMostExpensiveAndHighestRent();
    }

    // -------- Agent portal: create / update listings --------

    @PostMapping
    public Map<String, Object> create(@RequestBody Property p) {
        int newId = propertyDao.nextPropertyId();
        p.setPropertyId(newId);
        propertyDao.insert(p);
        return Map.of("propertyId", newId, "status", "created");
    }

    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable int id, @RequestBody Map<String, String> body) {
        int updated = propertyDao.updateStatus(id, body.get("status"));
        return Map.of("updated", updated);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable int id) {
        int deleted = propertyDao.deleteById(id);
        return Map.of("deleted", deleted);
    }
}
