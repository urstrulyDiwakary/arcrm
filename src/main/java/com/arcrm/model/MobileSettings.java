package com.arcrm.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "mobile_settings")
public class MobileSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "call_tracking")
    private String callTracking;

    @Column(name = "call_recording")
    private String callRecording;

    @Column(name = "lead_capture")
    private String leadCapture;

    @Column(name = "call_log_sync")
    private String callLogSync;

    @Column(name = "call_recording_status")
    private String callRecordingStatus;

    @Column(name = "sim_details", length = 512)
    private String simDetails;

    @Column(name = "last_call_sync_time")
    private String lastCallSyncTime;

    @Column(name = "device_details")
    private String deviceDetails;

    @Column(name = "device_id")
    private String deviceId;

    @Column(name = "app_version_search")
    private String appVersionSearch;

    @Column(name = "allowed_permissions", length = 512)
    private String allowedPermissions;

    @Column(name = "imei_restriction")
    private String imeiRestriction;

    @Column(name = "permission_details", length = 512)
    private String permissionDetails;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "Error_log")
    private String ErrorLog;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCallTracking() {
        return callTracking;
    }

    public void setCallTracking(String callTracking) {
        this.callTracking = callTracking;
    }

    public String getCallRecording() {
        return callRecording;
    }

    public void setCallRecording(String callRecording) {
        this.callRecording = callRecording;
    }

    public String getLeadCapture() {
        return leadCapture;
    }

    public void setLeadCapture(String leadCapture) {
        this.leadCapture = leadCapture;
    }

    public String getCallLogSync() {
        return callLogSync;
    }

    public void setCallLogSync(String callLogSync) {
        this.callLogSync = callLogSync;
    }

    public String getCallRecordingStatus() {
        return callRecordingStatus;
    }

    public void setCallRecordingStatus(String callRecordingStatus) {
        this.callRecordingStatus = callRecordingStatus;
    }

    public String getSimDetails() {
        return simDetails;
    }

    public void setSimDetails(String simDetails) {
        this.simDetails = simDetails;
    }

    public String getLastCallSyncTime() {
        return lastCallSyncTime;
    }

    public void setLastCallSyncTime(String lastCallSyncTime) {
        this.lastCallSyncTime = lastCallSyncTime;
    }

    public String getDeviceDetails() {
        return deviceDetails;
    }

    public void setDeviceDetails(String deviceDetails) {
        this.deviceDetails = deviceDetails;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getAppVersionSearch() {
        return appVersionSearch;
    }

    public void setAppVersionSearch(String appVersionSearch) {
        this.appVersionSearch = appVersionSearch;
    }

    public String getAllowedPermissions() {
        return allowedPermissions;
    }

    public void setAllowedPermissions(String allowedPermissions) {
        this.allowedPermissions = allowedPermissions;
    }

    public String getImeiRestriction() {
        return imeiRestriction;
    }

    public void setImeiRestriction(String imeiRestriction) {
        this.imeiRestriction = imeiRestriction;
    }

    public String getPermissionDetails() {
        return permissionDetails;
    }

    public void setPermissionDetails(String permissionDetails) {
        this.permissionDetails = permissionDetails;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getErrorLog() {
        return ErrorLog;
    }

    public void setErrorLog(String errorLog) {
        ErrorLog = errorLog;
    }
}