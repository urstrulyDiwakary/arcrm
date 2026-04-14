package com.arcrm.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import org.hibernate.annotations.ColumnTransformer;
import com.arcrm.service.ExtnAttributesConverter;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.ToString;

@Entity
@ToString
// @TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
public class Lead {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long leadId;
	private String leadOwner;
	private String contactName;
	@Column(name = "mobile_number", nullable = false)
	private String mobileNumber;
	private String alternateNumber;
	@Column(name = "email_address")
	private String emailAddress;
	private String leadStage;
	private BigDecimal expectedRevenue;
	private LocalDate expectedClosingDate;

	private String siteVisited;

	private String leadTitle;

	private String category;
	private String assignedManager;

	@Temporal(TemporalType.DATE)
	private LocalDate leadDate;

	@Email(message = "Please enter a valid email")
	@NotBlank(message = "Email is required")
	private String leadOwnerEmail;

	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@JoinColumn(name = "source_id", referencedColumnName = "sourceInfoId")
	private SourceInfo sourceInfo;

	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@JoinColumn(name = "won_info", referencedColumnName = "wonInfoId")
	private WonInfo wonInfo;

	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@JoinColumn(name = "lead_history_id", referencedColumnName = "leadHistoryId")
	private LeadHistory leadHistory;

	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "call_record_id", referencedColumnName = "id")
	@JsonProperty("lastCallInfo")
	private CallRecordDataEntity lastCallInfo;

	@Column(name = "lead_info_extn_attr", columnDefinition = "jsonb")
	@Convert(converter = ExtnAttributesConverter.class)
	// @Type(type = "jsonb")
	@ColumnTransformer(write = "?::jsonb")
	private Map<String, String> leadInfoExtnAttr;

	public Long getLeadId() {
		return leadId;
	}

	public void setLeadId(Long leadId) {
		this.leadId = leadId;
	}

	public String getLeadOwner() {
		return leadOwner;
	}

	public void setLeadOwner(String leadOwner) {
		this.leadOwner = leadOwner;
	}

	public String getContactName() {
		return contactName;
	}

	public void setContactName(String contactName) {
		this.contactName = contactName;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getAlternateNumber() {
		return alternateNumber;
	}

	public void setAlternateNumber(String alternateNumber) {
		this.alternateNumber = alternateNumber;
	}

	public String getEmailAddress() {
		return emailAddress;
	}

	public void setEmailAddress(String emailAddress) {
		this.emailAddress = emailAddress;
	}

	public String getLeadStage() {
		return leadStage;
	}

	public void setLeadStage(String leadStage) {
		this.leadStage = leadStage;
	}

	public BigDecimal getExpectedRevenue() {
		return expectedRevenue;
	}

	public void setExpectedRevenue(BigDecimal expectedRevenue) {
		this.expectedRevenue = expectedRevenue;
	}

	public LocalDate getExpectedClosingDate() {
		return expectedClosingDate;
	}

	public void setExpectedClosingDate(LocalDate expectedClosingDate) {
		this.expectedClosingDate = expectedClosingDate;
	}

	public String getSiteVisited() {
		return siteVisited;
	}

	public void setSiteVisited(String siteVisited) {
		this.siteVisited = siteVisited;
	}

	public String getLeadTitle() {
		return leadTitle;
	}

	public void setLeadTitle(String leadTitle) {
		this.leadTitle = leadTitle;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getAssignedManager() {
		return assignedManager;
	}

	public void setAssignedManager(String assignedManager) {
		this.assignedManager = assignedManager;
	}

	public LocalDate getLeadDate() {
		return leadDate;
	}

	public void setLeadDate(LocalDate leadDate) {
		this.leadDate = leadDate;
	}

	public String getLeadOwnerEmail() {
		return leadOwnerEmail;
	}

	public void setLeadOwnerEmail(String leadOwnerEmail) {
		this.leadOwnerEmail = leadOwnerEmail;
	}

	public SourceInfo getSourceInfo() {
		return sourceInfo;
	}

	public void setSourceInfo(SourceInfo sourceInfo) {
		this.sourceInfo = sourceInfo;
	}

	public WonInfo getWonInfo() {
		return wonInfo;
	}

	public void setWonInfo(WonInfo wonInfo) {
		this.wonInfo = wonInfo;
	}

	public LeadHistory getLeadHistory() {
		return leadHistory;
	}

	public void setLeadHistory(LeadHistory leadHistory) {
		this.leadHistory = leadHistory;
	}

	public Map<String, String> getLeadInfoExtnAttr() {
		return leadInfoExtnAttr;
	}

	public void setLeadInfoExtnAttr(Map<String, String> leadInfoExtnAttr) {
		this.leadInfoExtnAttr = leadInfoExtnAttr;
	}

	public CallRecordDataEntity getCallRecordDataEntity() {
		return lastCallInfo;
	}

	public void setCallRecordDataEntity(CallRecordDataEntity callRecordDataEntity) {
		this.lastCallInfo = callRecordDataEntity;
	}
}
