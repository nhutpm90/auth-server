package com.ilogic.microservices.auth.model.offer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.PrePersist;

import com.ilogic.microservices.auth.model.OfferType;
import com.ilogic.microservices.auth.model.OperatorType;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class Offer {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	@Column(unique = true)
	private String offerCode;

	@Enumerated(EnumType.STRING)
	private OfferType type;

	@Enumerated(EnumType.STRING)
	private OperatorType offerType;

	@ElementCollection(targetClass = OrderType.class)
	private List<OrderType> orderTypes = new ArrayList<OrderType>();

	private Long budgetLimit;
	private Long budgetCount;

	private Long offerValue;
	private Long maxOfferValue;
	private Long minOrderTotalFee;

	private Long redemptionLimit;
	private Long redemptionCount;

	// Criteria
	private Date validFrom;
	private Date validTo;

	@Enumerated(EnumType.STRING)
	private OfferApplyRangeType applyRangeType;
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "offer")
	private List<OfferApplyRange> applyRanges = new ArrayList<OfferApplyRange>();

	@Enumerated(EnumType.STRING)
	private OfferAccountApplyType accountApplyType;
	@ElementCollection(targetClass = String.class)
	private List<String> validAccounts = new ArrayList<String>();

	@Enumerated(EnumType.STRING)
	private BoxApplyType boxApplyType;
	@ElementCollection(targetClass = String.class)
	private List<String> validHubCodes = new ArrayList<String>();

	@Enumerated(EnumType.STRING)
	private OfferPartnerApplyType partnerApplyType;
	@ElementCollection(targetClass = String.class)
	private List<String> validPartners = new ArrayList<String>();
	
	private Integer accRedemptionLimit;
	private Integer accRedemptionLimitInDay;
	private Integer accRedemptionLimitInWeek;
	private Integer accRedemptionLimitInMonth;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "offer")
	private List<OfferAccount> offerAccounts = new ArrayList<OfferAccount>();

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "offer")
	private List<OfferPartner> offerPartners = new ArrayList<OfferPartner>();
	
	private Date created;
	private Boolean isActive;

	private Boolean shownInRewards;

	private String title;

	private String body;

	public void addApplyRange(Integer startHour, Integer startMinute, Integer endHour, Integer endMinute) {
		OfferApplyRange applyRange = new OfferApplyRange();
		applyRange.setStartHour(startHour);
		applyRange.setStartMinute(startMinute);
		applyRange.setEndHour(endHour);
		applyRange.setEndMinute(endMinute);
		applyRange.setOffer(this);
		applyRanges.add(applyRange);
	}

	@PrePersist
	protected void onCreate() {
		Date now = new Date();
		this.setCreated(now);
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Long getId() {
		return id;
	}

	public String getOfferCode() {
		return offerCode;
	}

	public OperatorType getOfferType() {
		return offerType;
	}

	public Long getOfferValue() {
		return offerValue;
	}

	public Long getMaxOfferValue() {
		return maxOfferValue;
	}

	public Long getMinOrderTotalFee() {
		return minOrderTotalFee;
	}

	public Long getRedemptionLimit() {
		return redemptionLimit;
	}

	public Long getRedemptionCount() {
		return redemptionCount;
	}

	public Date getValidFrom() {
		return validFrom;
	}

	public Date getValidTo() {
		return validTo;
	}

	public OfferApplyRangeType getApplyRangeType() {
		return applyRangeType;
	}

	public List<OfferApplyRange> getApplyRanges() {
		return applyRanges;
	}

	public OfferAccountApplyType getAccountApplyType() {
		return accountApplyType;
	}

	public List<String> getValidAccounts() {
		return validAccounts;
	}

	public Integer getAccRedemptionLimit() {
		return accRedemptionLimit;
	}

	public Integer getAccRedemptionLimitInDay() {
		return accRedemptionLimitInDay;
	}

	public Integer getAccRedemptionLimitInWeek() {
		return accRedemptionLimitInWeek;
	}

	public Integer getAccRedemptionLimitInMonth() {
		return accRedemptionLimitInMonth;
	}

	public List<OfferAccount> getOfferAccounts() {
		return offerAccounts;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setOfferCode(String offerCode) {
		this.offerCode = offerCode;
	}

	public void setOfferType(OperatorType offerType) {
		this.offerType = offerType;
	}

	public void setOfferValue(Long offerValue) {
		this.offerValue = offerValue;
	}

	public void setMaxOfferValue(Long maxOfferValue) {
		this.maxOfferValue = maxOfferValue;
	}

	public void setMinOrderTotalFee(Long minOrderTotalFee) {
		this.minOrderTotalFee = minOrderTotalFee;
	}

	public void setRedemptionLimit(Long redemptionLimit) {
		this.redemptionLimit = redemptionLimit;
	}

	public void setRedemptionCount(Long redemptionCount) {
		this.redemptionCount = redemptionCount;
	}

	public void setValidFrom(Date validFrom) {
		this.validFrom = validFrom;
	}

	public void setValidTo(Date validTo) {
		this.validTo = validTo;
	}

	public void setApplyRangeType(OfferApplyRangeType applyRangeType) {
		this.applyRangeType = applyRangeType;
	}

	public void setApplyRanges(List<OfferApplyRange> applyRanges) {
		this.applyRanges = applyRanges;
	}

	public void setAccountApplyType(OfferAccountApplyType accountApplyType) {
		this.accountApplyType = accountApplyType;
	}

	public void setValidAccounts(List<String> validAccounts) {
		this.validAccounts = validAccounts;
	}

	public void setAccRedemptionLimit(Integer accRedemptionLimit) {
		this.accRedemptionLimit = accRedemptionLimit;
	}

	public void setAccRedemptionLimitInDay(Integer accRedemptionLimitInDay) {
		this.accRedemptionLimitInDay = accRedemptionLimitInDay;
	}

	public void setAccRedemptionLimitInWeek(Integer accRedemptionLimitInWeek) {
		this.accRedemptionLimitInWeek = accRedemptionLimitInWeek;
	}

	public void setAccRedemptionLimitInMonth(Integer accRedemptionLimitInMonth) {
		this.accRedemptionLimitInMonth = accRedemptionLimitInMonth;
	}

	public void setOfferAccounts(List<OfferAccount> offerAccounts) {
		this.offerAccounts = offerAccounts;
	}

	public Long getBudgetLimit() {
		return budgetLimit;
	}

	public void setBudgetLimit(Long budgetLimit) {
		this.budgetLimit = budgetLimit;
	}

	public Long getBudgetCount() {
		return budgetCount;
	}

	public void setBudgetCount(Long budgetCount) {
		this.budgetCount = budgetCount;
	}

	public List<OrderType> getOrderTypes() {
		return orderTypes;
	}

	public void setOrderTypes(List<OrderType> orderTypes) {
		this.orderTypes = orderTypes;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Boolean getShownInRewards() {
		return shownInRewards;
	}

	public void setShownInRewards(Boolean shownInRewards) {
		this.shownInRewards = shownInRewards;
	}

	public BoxApplyType getBoxApplyType() {
		return boxApplyType;
	}

	public void setBoxApplyType(BoxApplyType boxApplyType) {
		this.boxApplyType = boxApplyType;
	}

	public List<String> getValidHubCodes() {
		return validHubCodes;
	}

	public void setValidHubCodes(List<String> validHubCodes) {
		this.validHubCodes = validHubCodes;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public OfferType getType() {
		return type;
	}

	public void setType(OfferType type) {
		this.type = type;
	}

	public OfferPartnerApplyType getPartnerApplyType() {
		return partnerApplyType;
	}

	public void setPartnerApplyType(OfferPartnerApplyType partnerApplyType) {
		this.partnerApplyType = partnerApplyType;
	}

	public List<String> getValidPartners() {
		return validPartners;
	}

	public void setValidPartners(List<String> validPartners) {
		this.validPartners = validPartners;
	}

	public List<OfferPartner> getOfferPartners() {
		return offerPartners;
	}

	public void setOfferPartners(List<OfferPartner> offerPartners) {
		this.offerPartners = offerPartners;
	}
}