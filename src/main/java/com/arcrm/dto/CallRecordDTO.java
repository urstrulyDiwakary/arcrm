package com.arcrm.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CallRecordDTO {
    private UUID id;
    private String callerName;
    private String callType;
    private String callStatus;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long callDuration;
    private Boolean answered;
    private Long contactPhoneNumber;

}
