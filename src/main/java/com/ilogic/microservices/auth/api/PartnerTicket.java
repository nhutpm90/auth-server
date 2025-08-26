package com.ilogic.microservices.auth.api;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;

@Entity
public class PartnerTicket {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String summary;
	private String description;

	private String resolved;

	@Enumerated(EnumType.STRING)
	private PartnerTicketStatus ticketStatus = PartnerTicketStatus.NEW;

	@Enumerated(EnumType.STRING)
	private PartnerTicketType ticketType = PartnerTicketType.ORDER_ISSUE;

	private Date created;
	private Date updated;
	private String updatedBy;

	private String serviceId;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getResolved() {
		return resolved;
	}

	public void setResolved(String resolved) {
		this.resolved = resolved;
	}

	public PartnerTicketStatus getTicketStatus() {
		return ticketStatus;
	}

	public void setTicketStatus(PartnerTicketStatus ticketStatus) {
		this.ticketStatus = ticketStatus;
	}

	public PartnerTicketType getTicketType() {
		return ticketType;
	}

	public void setTicketType(PartnerTicketType ticketType) {
		this.ticketType = ticketType;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	@PrePersist
	protected void onCreate() {
		this.setCreated(new Date());
	}

	@PreUpdate
	protected void onUpdate() {
		this.setUpdated(new Date());
	}

	public String getServiceId() {
		return serviceId;
	}

	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}

}
