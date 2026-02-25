package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.BillItems;
import com.rs_invoice.demo.model.Bills;
import com.rs_invoice.demo.service.BillsService;
import com.rs_invoice.demo.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/companies/{companyId}/bills")
@CrossOrigin(origins = "*")
public class BillsController {

    @Autowired
    private BillsService billsService;

    // Helper method for error responses
    private Map<String, String> createErrorResponse(String error, String code) {
        Map<String, String> response = new HashMap<>();
        response.put("error", error);
        response.put("code", code);
        return response;
    }

    // BASIC CRUD ENDPOINTS

    @PostMapping
    public ResponseEntity<?> createBill(
            @PathVariable String companyId,
            @RequestBody Bills bill) {
        try {
            Bills created = billsService.createBill(companyId, bill);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to create bill: " + e.getMessage(), "500"));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllBills(@PathVariable String companyId) {
        try {
            List<Bills> bills = billsService.getAllBills(companyId);

            if (bills.isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.NO_CONTENT)
                        .build();
            }

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(bills);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bills: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/{billId}")
    public ResponseEntity<?> getBillById(
            @PathVariable String companyId,
            @PathVariable String billId) {
        try {
            Optional<Bills> bills = billsService.getBillById(companyId,billId);
            if(bills.isPresent())
                return ResponseEntity.ok(bills.get());
            else {
                Map<String, String> error = createErrorResponse("Bill not found" + billId, "404");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bill: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/billno/{billNo}")
    public ResponseEntity<?> getBillByBillNo(
            @PathVariable String companyId,
            @PathVariable String billNo) {
        try {
            return billsService.getBillByBillNo(companyId, billNo)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body((Bills) createErrorResponse("Bill not found with number: " + billNo, "404")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bill: " + e.getMessage(), "500"));
        }
    }

    @PutMapping("/{billId}")
    public ResponseEntity<?> updateBill(
            @PathVariable String companyId,
            @PathVariable String billId,
            @RequestBody Bills bill) {
        try {
            Bills updated = billsService.updateBill(companyId, billId, bill);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(e.getMessage(), "404"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to update bill: " + e.getMessage(), "500"));
        }
    }

    @DeleteMapping("/{billId}")
    public ResponseEntity<?> deleteBill(
            @PathVariable String companyId,
            @PathVariable String billId) {
        try {
            boolean deleted = billsService.deleteBill(companyId, billId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("message", deleted ?
                    "Bill deleted successfully" :
                    "Bill not found");

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to delete bill: " + e.getMessage(), "500"));
        }
    }

    @PutMapping("/{billId}/mark-printed")
    public ResponseEntity<?> markBillAsPrinted(
            @PathVariable String companyId,
            @PathVariable String billId) {
        try {
            boolean marked = billsService.markBillAsPrinted(companyId, billId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", marked);
            response.put("message", marked ?
                    "Bill marked as printed successfully" :
                    "Bill not found");

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to mark bill as printed: " + e.getMessage(), "500"));
        }
    }

    // REPORT ENDPOINTS

    @GetMapping("/reports/item-wise")
    public ResponseEntity<?> getItemWiseReport(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<ItemWiseReportDTO> report = billsService.getItemWiseReport(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate item-wise report: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/reports/bill-wise")
    public ResponseEntity<?> getBillWiseReport(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<BillWiseReportDTO> report = billsService.getBillWiseReport(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate bill-wise report: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/reports/salesman-wise")
    public ResponseEntity<?> getSalesmanWiseReport(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<SalesmanWiseReportDTO> report = billsService.getSalesmanWiseReport(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate salesman-wise report: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/reports/captain-wise")
    public ResponseEntity<?> getCaptainWiseReport(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<CaptainWiseReportDTO> report = billsService.getCaptainWiseReport(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate captain-wise report: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/reports/table-wise")
    public ResponseEntity<?> getTableWiseReport(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<TableWiseReportDTO> report = billsService.getTableWiseReport(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate table-wise report: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/reports/sales-terminal")
    public ResponseEntity<?> getSalesTerminalReport(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            SalesTerminalReportDTO report = billsService.getSalesTerminalReport(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate sales terminal report: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/reports/sales-mode-wise")
    public ResponseEntity<?> getSalesModeWiseReport(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<SalesModeWiseReportDTO> report = billsService.getSalesModeWiseReport(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate sales mode-wise report: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/reports/payment-mode-wise")
    public ResponseEntity<?> getPaymentModeWiseReport(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<PaymentModeWiseReportDTO> report = billsService.getPaymentModeWiseReport(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate payment mode-wise report: " + e.getMessage(), "500"));
        }
    }

    // QUERY ENDPOINTS

    @GetMapping("/filter/date-range")
    public ResponseEntity<?> getBillsByDateRange(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<Bills> bills = billsService.getBillsByDateRange(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(bills);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bills: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/filter/salesman/{salesMan}")
    public ResponseEntity<?> getBillsBySalesMan(
            @PathVariable String companyId,
            @PathVariable String salesMan,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<Bills> bills = billsService.getBillsBySalesMan(
                    companyId,
                    salesMan,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(bills);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bills: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/filter/captain/{captain}")
    public ResponseEntity<?> getBillsByCaptain(
            @PathVariable String companyId,
            @PathVariable String captain,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<Bills> bills = billsService.getBillsByCaptain(
                    companyId,
                    captain,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(bills);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bills: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/filter/table/{table}")
    public ResponseEntity<?> getBillsByTable(
            @PathVariable String companyId,
            @PathVariable String table,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<Bills> bills = billsService.getBillsByTable(
                    companyId,
                    table,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(bills);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bills: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/filter/sales-mode/{salesMode}")
    public ResponseEntity<?> getBillsBySalesMode(
            @PathVariable String companyId,
            @PathVariable String salesMode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<Bills> bills = billsService.getBillsBySalesMode(
                    companyId,
                    salesMode,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(bills);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bills: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/filter/payment-mode/{paymentMode}")
    public ResponseEntity<?> getBillsByPaymentMode(
            @PathVariable String companyId,
            @PathVariable String paymentMode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<Bills> bills = billsService.getBillsByPaymentMode(
                    companyId,
                    paymentMode,
                    fromDate.toString(),
                    toDate.toString()
            );
            return ResponseEntity.ok(bills);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve bills: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/today")
    public ResponseEntity<?> getTodayBills(@PathVariable String companyId) {
        try {
            List<Bills> bills = billsService.getTodayBills(companyId);
            return ResponseEntity.ok(bills);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve today's bills: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/unprinted")
    public ResponseEntity<?> getUnprintedBills(@PathVariable String companyId) {
        try {
            List<Bills> bills = billsService.getUnprintedBills(companyId);
            return ResponseEntity.ok(bills);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve unprinted bills: " + e.getMessage(), "500"));
        }
    }

    // DASHBOARD AND STATISTICS

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardStats(@PathVariable String companyId) {
        try {
            BillsService.DashboardStatsDTO stats = billsService.getDashboardStats(companyId);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve dashboard statistics: " + e.getMessage(), "500"));
        }
    }

    @GetMapping("/stats/sales")
    public ResponseEntity<?> getSalesStats(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalSales", billsService.getTotalSalesAmount(companyId, fromDate.toString(), toDate.toString()));
            stats.put("totalBills", billsService.getTotalNumberOfBills(companyId, fromDate.toString(), toDate.toString()));
            stats.put("totalGST", billsService.getTotalGSTAmount(companyId, fromDate.toString(), toDate.toString()));
            stats.put("totalDiscount", billsService.getTotalDiscountAmount(companyId, fromDate.toString(), toDate.toString()));
            stats.put("fromDate", fromDate.toString());
            stats.put("toDate", toDate.toString());

            return ResponseEntity.ok(stats);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve sales statistics: " + e.getMessage(), "500"));
        }
    }

    // BULK OPERATIONS

    @PostMapping("/bulk")
    public ResponseEntity<?> bulkImport(
            @PathVariable String companyId,
            @RequestBody List<Bills> bills) {
        try {
            billsService.bulkInsertBills(companyId, bills);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Bills imported successfully");
            response.put("count", bills.size());

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to import bills: " + e.getMessage(), "500"));
        }
    }

    // RECENT BILLS

    @GetMapping("/recent/{limit}")
    public ResponseEntity<?> getRecentBills(
            @PathVariable String companyId,
            @PathVariable int limit) {
        try {
            List<Bills> allBills = billsService.getAllBills(companyId);
            List<Bills> recentBills = allBills.stream()
                    .limit(limit)
                    .toList();

            return ResponseEntity.ok(recentBills);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to retrieve recent bills: " + e.getMessage(), "500"));
        }
    }

    // SUMMARY BY DATE

    @GetMapping("/summary/daily")
    public ResponseEntity<?> getDailySummary(
            @PathVariable String companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        try {
            List<Bills> bills = billsService.getBillsByDateRange(
                    companyId,
                    fromDate.toString(),
                    toDate.toString()
            );

            // Group by date
            Map<String, Map<String, Object>> dailySummary = new HashMap<>();

            for (Bills bill : bills) {
                String date = bill.getDate();
                Map<String, Object> daySummary = dailySummary.getOrDefault(date, new HashMap<>());

                // Initialize if new day
                if (!daySummary.containsKey("totalSales")) {
                    daySummary.put("date", date);
                    daySummary.put("totalSales", 0.0);
                    daySummary.put("totalBills", 0);
                    daySummary.put("totalGST", 0.0);
                    daySummary.put("averageBillValue", 0.0);
                }

                // Update totals
                daySummary.put("totalSales", (double) daySummary.get("totalSales") + bill.getTotalAmount());
                daySummary.put("totalBills", (int) daySummary.get("totalBills") + 1);

                // Calculate GST
                double gstAmount = 0;
                if (bill.getBillItems() != null) {
                    gstAmount = bill.getBillItems().stream()
                            .mapToDouble(BillItems::getGstAmount)
                            .sum();
                }
                daySummary.put("totalGST", (double) daySummary.get("totalGST") + gstAmount);

                dailySummary.put(date, daySummary);
            }

            // Calculate averages
            for (Map<String, Object> daySummary : dailySummary.values()) {
                int totalBills = (int) daySummary.get("totalBills");
                double totalSales = (double) daySummary.get("totalSales");
                if (totalBills > 0) {
                    daySummary.put("averageBillValue", totalSales / totalBills);
                }
            }

            return ResponseEntity.ok(dailySummary.values());
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage(), "400"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to generate daily summary: " + e.getMessage(), "500"));
        }
    }
}