package com.realty.api.controller;

import com.realty.api.dao.ClientDao;
import com.realty.api.dao.PropertyDao;
import com.realty.api.dao.TransactionDao;
import com.realty.api.dto.AgentPerformanceDto;
import com.realty.api.dto.AgentReportRowDto;
import com.realty.api.dto.TopAgentDto;
import com.realty.api.model.Client;
import com.realty.api.model.Property;
import com.realty.api.model.Transaction;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionDao transactionDao;
    private final PropertyDao propertyDao;
    private final ClientDao clientDao;

    public TransactionController(TransactionDao transactionDao, PropertyDao propertyDao, ClientDao clientDao) {
        this.transactionDao = transactionDao;
        this.propertyDao = propertyDao;
        this.clientDao = clientDao;
    }

    @GetMapping
    public List<Transaction> all() {
        return transactionDao.findAll();
    }

    // -------- Required queries --------

    /** Query (d): agent who sold the most property in {year} by total amount. */
    @GetMapping("/queries/top-agent")
    public ResponseEntity<TopAgentDto> queryD(@RequestParam(defaultValue = "2023") int year) {
        TopAgentDto result = transactionDao.findTopSellingAgent(year);
        if (result == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(result);
    }

    /** Query (e): per-agent average sale price in {year} and average days on market. */
    @GetMapping("/queries/agent-performance")
    public List<AgentPerformanceDto> queryE(@RequestParam(defaultValue = "2018") int year) {
        return transactionDao.agentPerformance(year);
    }

    // -------- Office interface reports --------

    @GetMapping("/reports/sales/{agentId}")
    public List<AgentReportRowDto> salesReport(@PathVariable int agentId) {
        return transactionDao.salesReportForAgent(agentId);
    }

    @GetMapping("/reports/rentals/{agentId}")
    public List<AgentReportRowDto> rentalsReport(@PathVariable int agentId) {
        return transactionDao.rentalReportForAgent(agentId);
    }

    // -------- Agent portal: record a sale or rental --------

    public record DealRequest(
            int propertyId,
            int agentId,
            String clientId,      // existing client id; if null, clientName+contact must be set
            String clientName,
            String contact,
            String dealType,      // "sale" or "rent"
            Long salePrice,
            Integer monthlyRent,
            String endDate        // ISO yyyy-MM-dd
    ) {}

    @PostMapping("/record-deal")
    public ResponseEntity<?> recordDeal(@RequestBody DealRequest req) {
        Property property = propertyDao.findById(req.propertyId());
        if (property == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Property not found"));
        }

        String clientId = req.clientId();
        if (clientId == null || clientId.isBlank()) {
            clientId = clientDao.nextClientId();
            Client newClient = new Client(clientId, req.clientName(), req.contact());
            clientDao.insert(newClient);
        }

        Transaction t = new Transaction();
        t.setId(transactionDao.nextTransactionId());
        t.setEndDate(java.time.LocalDate.parse(req.endDate()));
        t.setClientId(clientId);
        t.setPropertyId(req.propertyId());
        t.setAgentId(req.agentId());

        if ("sale".equalsIgnoreCase(req.dealType())) {
            t.setSalePrice(req.salePrice());
            t.setMonthlyRent(0);
            propertyDao.updateStatus(req.propertyId(), "Sold");
        } else {
            t.setMonthlyRent(req.monthlyRent());
            t.setSalePrice(0L);
            propertyDao.updateStatus(req.propertyId(), "Rented");
        }

        transactionDao.recordTransaction(t);
        return ResponseEntity.ok(Map.of("transactionId", t.getId(), "clientId", clientId, "status", "recorded"));
    }
}
