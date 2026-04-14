package com.arcrm.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.arcrm.dto.DailyCallSummary;
import com.arcrm.service.impl.CallTrackingService;

@RestController
@RequestMapping("/api/calls")
public class CallTrackingController {

    @Autowired
    private CallTrackingService callTrackingService;


    // ✅ Corrected API: Get daily summary for multiple employees and date range
    @GetMapping("/summary")
    public ResponseEntity<List<DailyCallSummary>> getDailySummary(
            @RequestParam(required = false) List<String> userNames,
            @RequestParam String startDate,
            @RequestParam String endDate) {

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        return ResponseEntity.ok(callTrackingService.getDailySummary(start, end, userNames));
    }


   
}
