package com.arcrm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CallAnalyticsResponse {
    private long totalCalls;
    private long connectedCalls;
    private long connectedDuration;
    private long notConnected;
    private long uniqueContacts;
    private long incomingCalls;
    private long incomingDuration;
    private long outgoingCalls;
    private long outgoingDuration;
    private long missedCalls;
    private long rejectedCalls;

}

