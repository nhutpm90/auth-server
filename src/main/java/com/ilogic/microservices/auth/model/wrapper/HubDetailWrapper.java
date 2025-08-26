package com.ilogic.microservices.auth.model.wrapper;

import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxConfigDetail;
import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.LocationType;
import com.ilogic.microservices.auth.model.SortingHub;
import com.ilogic.microservices.auth.model.external.ExternalPartnerResourceProfile;
import com.ilogic.microservices.auth.model.external.ExternalUsers;
import com.ilogic.microservices.auth.model.locker.LockerAction;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.selling.HubSellingWrapper;
import com.ilogic.microservices.auth.util.DateUtil;

public class HubDetailWrapper extends BaseHubWrapper {
	private Double distance;

	private LocationType locationType;
	private Map<BoxSize, Long> capacity;
	private Map<BoxSize, Long> usedCapacity = new HashMap<BoxSize, Long>();
	private Map<BoxSize, Long> availableCapacity = new HashMap<BoxSize, Long>();
	private Map<BoxSize, Integer> availableBoxes = new HashMap<BoxSize, Integer>();
	
	private List<BoxWrapper> boxes;
	private boolean active = true;
	private int homelessCount;
	private List<String> zones;

	private String placeName;
	private String mapUrl;
	private String shortenMapUrl;

	// selling begin
	private HubSellingWrapper hubSelling;
	// selling end
	
	private List<BoxConfigDetail> boxConfigs;

	private String hubRegion;
	
	private String ip;
	private LockerAction lockerAction;
	
	private Hub hub;
	
	private boolean cam1OpenPort;
	private boolean cam2OpenPort;
	
	private Date liveUpdated;
	private boolean monitor;

	private ExternalPartnerResourceProfile resourceProfile;
	
	private List<ExternalUsers> users;
	
	public HubDetailWrapper() {
		
	}
	
	public HubDetailWrapper(Long id, String code, HubType type, String name, String image, String phone,
			String description, Location location, Date startWorkingHour, Date endWorkingHour) {
		super(id, code, type, name, image, phone, description, location, startWorkingHour, endWorkingHour);
	}

	public HubDetailWrapper(String hubName, String hubCode, String hubType, Double lat, Double lng, String placeName,
			String address, String level1, String level2, Time startTime, Time endTime, Double distance,
			Date liveUpdated, int liveMinutes) {
		super(hubCode, hubType, hubName);
		Location loc = new Location();
		loc.setLat(lat);
		loc.setLng(lng);
		loc.setPlaceName(placeName);
		loc.setAddress(address);
		loc.setLevel1(level1);
		loc.setLevel2(level2);
		this.setLocation(loc);

		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
		if (startTime != null) {
			this.setStartWorkingHour(sdf.format(startTime));
		}
		if (endTime != null) {
			this.setEndWorkingHour(sdf.format(endTime));
		}
		this.setDistance(distance);
		this.setActive(true);
		this.liveCheck(HubType.valueOf(hubType), liveUpdated, liveMinutes);
	}

	public HubDetailWrapper(Object[] record, int liveMinutes) {
		this((String) record[0], (String) record[1], (String) record[2], (Double) record[3], (Double) record[4],
				(String) record[5], (String) record[6], (String) record[7], (String) record[8], (Time) record[9],
				(Time) record[10], (Double) record[11], (Date) record[12], liveMinutes);
	}

	public HubDetailWrapper(Hub hub, int homelessCount, int liveMinutes) {
		this(hub, liveMinutes, false);
		this.setHomelessCount(homelessCount);
		this.setLocationType(hub.getLocationType());
		this.setHubRegion(hub.getHubRegion());
		this.setIp(hub.getIpAddress());
		this.setLockerAction(hub.getLockerAction());
	}

	public void liveCheck(HubType type, Date liveUpdated, int liveMinutes) {
		// Live or lost connection
		if (HubType.HUB_AUTO.equals(type)) {
			Long diff = DateUtil.getDifferenceMinutes(liveUpdated, new Date());
			this.setLive(diff <= liveMinutes);
		}
	}

	public HubDetailWrapper(Long id, String code, HubType type, String name, String image, String phone,
			String description, Location location, Date startWorkingHour, Date endWorkingHour, Date liveUpdated,
			int liveMinutes) {
		this(id, code, type, name, image, phone, description, location, startWorkingHour, endWorkingHour);
		this.liveCheck(type, liveUpdated, liveMinutes);
	}

	public HubDetailWrapper(Long id, String code, HubType type, String name, String image, String phone,
			String description, Location location, Boolean active, List<String> zones, Date startWorkingHour,
			Date endWorkingHour, Date liveUpdated, int liveMinutes) {
		this(id, code, type, name, image, phone, description, location, startWorkingHour, endWorkingHour, liveUpdated,
				liveMinutes);
		this.setActive(active);
		this.setZones(zones);
	}

	public HubDetailWrapper(Hub hub) {
		this(hub.getId(), hub.getCode(), hub.getHubType(), hub.getName(), hub.getImage(), hub.getPhone(),
				hub.getDescription(), hub.getLocation(), hub.getStartWorkingHour(), hub.getEndWorkingHour());
		this.setActive(active);
		this.setZones(zones);
		this.setHubRegion(hub.getHubRegion());
		
		this.boxes = hub.getBoxes().stream().map(box -> new BoxWrapper(box)).collect(Collectors.toList());
		this.capacity = hub.getCapacity();
		if (capacity.size() > 0) {
			List<Box> bl = hub.getBoxes();
			for (BoxSize bs : BoxSize.values()) {
				List<Box> usedBoxes = bl.stream().filter(b -> bs.equals(b.getBoxSize()) && (b.getSubBoxes().size() > 0))
						.collect(Collectors.toList());
				usedCapacity.put(bs, new Long(usedBoxes.size()));
				availableCapacity.put(bs, capacity.get(bs).longValue() - usedBoxes.size());
			}
		}
	}

	public HubDetailWrapper(Hub hub, int liveMinutes, boolean monitor) {
		this(hub, null, liveMinutes, monitor);
	}

	public HubDetailWrapper(Hub hub, List<BoxWrapper> boxes, int liveMinutes, boolean monitor) {
		this(hub.getId(), hub.getCode(), hub.getHubType(), hub.getName(), hub.getImage(), hub.getPhone(),
				hub.getDescription(), hub.getLocation(), hub.getActive(), hub.getWorkingZone(),
				hub.getStartWorkingHour(), hub.getEndWorkingHour(), hub.getLiveUpdated(), liveMinutes);
		if (!monitor) {
			this.boxes = hub.getBoxes().stream().map(box -> new BoxWrapper(box)).collect(Collectors.toList());
			this.capacity = hub.getCapacity();
			if (capacity.size() > 0) {
				List<Box> bl = hub.getBoxes();
				for (BoxSize bs : BoxSize.values()) {
					List<Box> usedBoxes = bl.stream()
							.filter(b -> bs.equals(b.getBoxSize()) && (b.getSubBoxes().size() > 0))
							.collect(Collectors.toList());
					usedCapacity.put(bs, new Long(usedBoxes.size()));
					availableCapacity.put(bs, capacity.get(bs).longValue() - usedBoxes.size());
				}
			}

			this.setPlaceName(hub.getPlaceName());
			this.setShortenMapUrl(hub.getShortenMapUrl());
			this.setMapUrl(hub.getMapUrl());
		} else {
			this.boxes = boxes;
		}
		this.hub = hub;
	}

	public HubDetailWrapper(SortingHub sorting) {
		super(sorting);
		this.setActive(sorting.getActive());
	}

	public Map<BoxSize, Long> getCapacity() {
		return capacity;
	}

	public void setCapacity(Map<BoxSize, Long> capacity) {
		this.capacity = capacity;
	}

	public List<BoxWrapper> getBoxes() {
		return boxes;
	}

	public void setBoxes(List<BoxWrapper> boxes) {
		this.boxes = boxes;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Map<BoxSize, Long> getUsedCapacity() {
		return usedCapacity;
	}

	public void setUsedCapacity(Map<BoxSize, Long> usedCapacity) {
		this.usedCapacity = usedCapacity;
	}

	public List<String> getZones() {
		return zones;
	}

	public void setZones(List<String> zones) {
		this.zones = zones;
	}

	public Map<BoxSize, Long> getAvailableCapacity() {
		return availableCapacity;
	}

	public void setAvailableCapacity(Map<BoxSize, Long> availableCapacity) {
		this.availableCapacity = availableCapacity;
	}

	public int getHomelessCount() {
		return homelessCount;
	}

	public void setHomelessCount(int homelessCount) {
		this.homelessCount = homelessCount;
	}

	public LocationType getLocationType() {
		return locationType;
	}

	public void setLocationType(LocationType locationType) {
		this.locationType = locationType;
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

	public Double getDistance() {
		return distance;
	}

	public void setDistance(Double distance) {
		this.distance = distance;
	}

	public HubSellingWrapper getHubSelling() {
		return hubSelling;
	}

	public void setHubSelling(HubSellingWrapper hubSelling) {
		this.hubSelling = hubSelling;
	}

	public List<BoxConfigDetail> getBoxConfigs() {
		return boxConfigs;
	}

	public void setBoxConfigs(List<BoxConfigDetail> boxConfigs) {
		this.boxConfigs = boxConfigs;
	}

	public String getHubRegion() {
		return hubRegion;
	}

	public void setHubRegion(String hubRegion) {
		this.hubRegion = hubRegion;
	}
	
	public boolean isMonitor() {
		return monitor;
	}

	public void setMonitor(boolean monitor) {
		this.monitor = monitor;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public LockerAction getLockerAction() {
		return lockerAction;
	}

	public void setLockerAction(LockerAction lockerAction) {
		this.lockerAction = lockerAction;
	}

	public Hub getHub() {
		return hub;
	}

	public void setHub(Hub hub) {
		this.hub = hub;
	}

	public Map<BoxSize, Integer> getAvailableBoxes() {
		return availableBoxes;
	}

	public void setAvailableBoxes(Map<BoxSize, Integer> availableBoxes) {
		this.availableBoxes = availableBoxes;
	}

	public Date getLiveUpdated() {
		return liveUpdated;
	}

	public void setLiveUpdated(Date liveUpdated) {
		this.liveUpdated = liveUpdated;
	}

	public ExternalPartnerResourceProfile getResourceProfile() {
		return resourceProfile;
	}

	public void setResourceProfile(ExternalPartnerResourceProfile resourceProfile) {
		this.resourceProfile = resourceProfile;
	}

	public List<ExternalUsers> getUsers() {
		return users;
	}

	public void setUsers(List<ExternalUsers> users) {
		this.users = users;
	}
	public boolean isCam1OpenPort() {
		return cam1OpenPort;
	}

	public void setCam1OpenPort(boolean cam1OpenPort) {
		this.cam1OpenPort = cam1OpenPort;
	}

	public boolean isCam2OpenPort() {
		return cam2OpenPort;
	}

	public void setCam2OpenPort(boolean cam2OpenPort) {
		this.cam2OpenPort = cam2OpenPort;
	}
}
