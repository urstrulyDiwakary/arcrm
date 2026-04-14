package com.arcrm.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyCallSummary {
    private LocalDate callDate;
    private String username;
    private long dialedCalls;
    private long receivedCalls;
    private long missedCalls;
    private long longestCall;
    private long totalDuration;

}
