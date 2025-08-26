package com.ilogic.microservices.auth.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.MapKeyColumn;
import javax.persistence.MapKeyEnumerated;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.ilogic.microservices.auth.model.locker.LockerAction;
import com.ilogic.microservices.auth.model.route.Location;

@Entity
public class Hub {	
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	private String name;
	private String image;
	// Sweet-box does NOT have phone number
	private String phone; 
	private String description;
	
	@Column(unique = true)
	private String code;
	
	@Enumerated(EnumType.STRING)
	private HubType hubType;
		
	@ElementCollection
    @MapKeyColumn(name="name")
	@MapKeyEnumerated(EnumType.STRING)
    @Column(name="value")
    @CollectionTable(name="hub_capacity", joinColumns=@JoinColumn(name="hub_id"))
	private Map<BoxSize, Long> capacity = new HashMap<BoxSize, Long>();
	
	@OneToOne
	private Location location;
	
	private Boolean isActive = true;
	private Date liveUpdated;
	@Enumerated(EnumType.STRING)
	private LockerAction lockerAction = LockerAction.NOTHING;
	private String ipAddress;
	private String appVersion;
	private String resourceVersion;
    private Boolean isActiveApp;
    private Long restartAppPerWeekCounter;
	private Boolean isBoxBooking = true;
	private String dcdzStatus = "Disconnected";
	
	@Temporal(TemporalType.TIME)
	private Date startWorkingHour;
	@Temporal(TemporalType.TIME)
	private Date endWorkingHour;
	
	@OneToMany(fetch=FetchType.LAZY, cascade = CascadeType.ALL)
	private List<Box> boxes = new ArrayList<Box>();
	
	@ElementCollection(targetClass=String.class)
	private List<String> workingZone = new ArrayList<String>();	
	
	@ElementCollection(targetClass=String.class)
	private List<String> homelessOrder = new ArrayList<String>();	
	
	@Enumerated(EnumType.STRING)
	private LocationType locationType;
	@Enumerated(EnumType.STRING)
	private PositionType positionType;
	
	private String placeName;
	private String mapUrl;
	private String shortenMapUrl;

	@OneToOne
	private Location lostFoundLocation;
	
	private String hubRegion;
	
	@ManyToMany(fetch = FetchType.LAZY)
	private List<BoxConfig> boxConfig = new ArrayList<BoxConfig>();
	
	private Boolean monitor;
	
	private Boolean partnerHub;
	
	private String resourceProfileId;
	
	private Integer monitorCount;
	
	private Integer camPort1;
	
	private Integer camPort2;
	
	public Hub() {
	}
	public Hub(HubType hubType){
		this.setHubType(hubType);
	}
	
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getImage() {
		return image;
	}
	public void setImage(String image) {
		this.image = image;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public Location getLocation() {
		return location;
	}
	public void setLocation(Location location) {
		this.location = location;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public HubType getHubType() {
		return hubType;
	}
	public void setHubType(HubType hubType) {
		this.hubType = hubType;
	}
	public Map<BoxSize, Long> getCapacity() {
		return capacity;
	}
	public void setCapacity(Map<BoxSize, Long> capacity) {
		this.capacity = capacity;
	}
	public List<Box> getBoxes() {
		return boxes;
	}
	public void setBoxes(List<Box> boxes) {
		this.boxes = boxes;
	}
	public Box getBox(Long boxId) {
		if (this.boxes == null) {
			return null;
		}
		for (Box b : boxes){
			if (b.getId().longValue() == boxId.longValue()) {
				return b;
			}
		}
		return null;
	}
	public Boolean isActive() {
		return isActive;
	} 
	public Boolean getActive() {
		return isActive;
	}
	public void setActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Date getStartWorkingHour() {
		return startWorkingHour;
	}
	public void setStartWorkingHour(Date startWorkingHour) {
		this.startWorkingHour = startWorkingHour;
	}
	public Date getEndWorkingHour() {
		return endWorkingHour;
	}
	public void setEndWorkingHour(Date endWorkingHour) {
		this.endWorkingHour = endWorkingHour;
	}
	public List<String> getWorkingZone() {
		return workingZone;
	}
	public void setWorkingZone(List<String> workingZone) {
		this.workingZone = workingZone;
	}
	public List<String> getHomelessOrder() {
		return homelessOrder;
	}
	public void setHomelessOrder(List<String> homelessOrder) {
		this.homelessOrder = homelessOrder;
	}	
	public void addHomelessOrder(String orderCode) {
		if (!this.homelessOrder.contains(orderCode)) {
			this.homelessOrder.add(orderCode); 
		}
	}
	public void removeHomelessOrder(String orderCode) {
		if (this.homelessOrder.contains(orderCode)) {
			this.homelessOrder.remove(orderCode); 
		}
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Boolean getIsBoxBooking() {
		return isBoxBooking;
	}
	public void setIsBoxBooking(Boolean isBoxBooking) {
		this.isBoxBooking = isBoxBooking;
	}
	public Boolean isBoxBooking() {
		return isBoxBooking;
	}
	public LocationType getLocationType() {
		return locationType;
	}
	public void setLocationType(LocationType locationType) {
		this.locationType = locationType;
	}
	public Date getLiveUpdated() {
		return liveUpdated;
	}
	public void setLiveUpdated(Date liveUpdated) {
		this.liveUpdated = liveUpdated;
	}
	public String getIpAddress() {
		return ipAddress;
	}
	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}
	public String getAppVersion() {
		return appVersion;
	}
	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}
	public Boolean getIsActiveApp() {
		return isActiveApp;
	}
	public void setIsActiveApp(Boolean isActiveApp) {
		this.isActiveApp = isActiveApp;
	}
	public Long getRestartAppPerWeekCounter() {
		return restartAppPerWeekCounter;
	}
	public void setRestartAppPerWeekCounter(Long restartAppPerWeekCounter) {
		this.restartAppPerWeekCounter = restartAppPerWeekCounter;
	}
	public LockerAction getLockerAction() {
		return lockerAction;
	}
	public void setLockerAction(LockerAction lockerAction) {
		this.lockerAction = lockerAction;
	}
	public String getPlaceName() {
		return placeName;
	}
	public void setPlaceName(String placeName) {
		this.placeName = placeName;
	}
	public String getMapUrl() {
		return mapUrl;
	}
	public void setMapUrl(String mapUrl) {
		this.mapUrl = mapUrl;
	}
	public String getShortenMapUrl() {
		return shortenMapUrl;
	}
	public void setShortenMapUrl(String shortenMapUrl) {
		this.shortenMapUrl = shortenMapUrl;
	}
	public Location getLostFoundLocation() {
		return lostFoundLocation;
	}
	public void setLostFoundLocation(Location lostFoundLocation) {
		this.lostFoundLocation = lostFoundLocation;
	}
	
	public String getLostFoundAddress() {
		return this.lostFoundLocation != null? this.lostFoundLocation.getAddress() : "";
	}
	public PositionType getPositionType() {
		return positionType;
	}
	public void setPositionType(PositionType positionType) {
		this.positionType = positionType;
	}
	public String getDcdzStatus() {
		return dcdzStatus;
	}
	public void setDcdzStatus(String dcdzStatus) {
		this.dcdzStatus = dcdzStatus;
	}
	public String getResourceVersion() {
		return resourceVersion;
	}
	public void setResourceVersion(String resourceVersion) {
		this.resourceVersion = resourceVersion;
	}
	public Boolean getIsActive() {
		return isActive;
	}
	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}
	public String getHubRegion() {
		return hubRegion;
	}
	public void setHubRegion(String hubRegion) {
		this.hubRegion = hubRegion;
	}
	public List<BoxConfig> getBoxConfig() {
		return boxConfig;
	}
	public void setBoxConfig(List<BoxConfig> boxConfig) {
		this.boxConfig = boxConfig;
	}
	public Boolean getMonitor() {
		return monitor;
	}
	public void setMonitor(Boolean monitor) {
		this.monitor = monitor;
	}
	public Boolean getPartnerHub() {
		return partnerHub;
	}
	public void setPartnerHub(Boolean partnerHub) {
		this.partnerHub = partnerHub;
	}
	public Integer getMonitorCount() {
		return monitorCount;
	}
	public void setMonitorCount(Integer monitorCount) {
		this.monitorCount = monitorCount;
	}
	public String getResourceProfileId() {
		return resourceProfileId;
	}
	public void setResourceProfileId(String resourceProfileId) {
		this.resourceProfileId = resourceProfileId;
	}
	public Integer getCamPort1() {
		return camPort1;
	}
	public void setCamPort1(Integer camPort1) {
		this.camPort1 = camPort1;
	}
	public Integer getCamPort2() {
		return camPort2;
	}
	public void setCamPort2(Integer camPort2) {
		this.camPort2 = camPort2;
	}
}
