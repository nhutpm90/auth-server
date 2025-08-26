package com.ilogic.microservices.auth.model.external;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ilogic.microservices.model.order.OrderType;

@Entity
public class ExternalPartnerApi {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private ExternalPartnerApiProtocolType protocolType;

	private ExternalPartnerApiType type;

	private String apiEndpoint;

	private String tokenKey;

	@Column(columnDefinition = "TEXT")
	private String jwtToken;

	private String username;
	private String password;

	private String templateFolder;
	private String logsFolder;

	private String timezone;
	
	private Boolean isActive;
	
	// used for LEL
	private String tplSlug;

	@ManyToOne
	@JoinColumn(name = "external_api_key_id", nullable = false)
	@JsonIgnore
	private ExternalApiKey externalApiKey;

	private String apiVersion;
	
	private Integer timeout;
	
	@Enumerated(EnumType.STRING)
	private OrderType orderType;
	
	private String responseType;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getApiEndpoint() {
		return apiEndpoint;
	}

	public void setApiEndpoint(String apiEndpoint) {
		this.apiEndpoint = apiEndpoint;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public ExternalApiKey getExternalApiKey() {
		return externalApiKey;
	}

	public void setExternalApiKey(ExternalApiKey externalApiKey) {
		this.externalApiKey = externalApiKey;
	}

	public ExternalPartnerApiType getType() {
		return type;
	}

	public void setType(ExternalPartnerApiType type) {
		this.type = type;
	}

	public String getJwtToken() {
		return jwtToken;
	}

	public void setJwtToken(String jwtToken) {
		this.jwtToken = jwtToken;
	}

	public ExternalPartnerApiProtocolType getProtocolType() {
		return protocolType;
	}

	public void setProtocolType(ExternalPartnerApiProtocolType protocolType) {
		this.protocolType = protocolType;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getTemplateFolder() {
		return templateFolder;
	}

	public void setTemplateFolder(String templateFolder) {
		this.templateFolder = templateFolder;
	}

	public String getLogsFolder() {
		return logsFolder;
	}

	public void setLogsFolder(String logsFolder) {
		this.logsFolder = logsFolder;
	}

	public String getTimezone() {
		return timezone;
	}

	public void setTimezone(String timezone) {
		this.timezone = timezone;
	}

	public String getTplSlug() {
		return tplSlug;
	}

	public void setTplSlug(String tplSlug) {
		this.tplSlug = tplSlug;
	}

	public String getApiVersion() {
		return apiVersion;
	}

	public void setApiVersion(String apiVersion) {
		this.apiVersion = apiVersion;
	}

	public Integer getTimeout() {
		return timeout;
	}

	public void setTimeout(Integer timeout) {
		this.timeout = timeout;
	}

	public String getTokenKey() {
		return tokenKey;
	}

	public void setTokenKey(String tokenKey) {
		this.tokenKey = tokenKey;
	}

	public OrderType getOrderType() {
		return orderType;
	}

	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}

	public String getResponseType() {
		return responseType;
	}

	public void setResponseType(String responseType) {
		this.responseType = responseType;
	}
}