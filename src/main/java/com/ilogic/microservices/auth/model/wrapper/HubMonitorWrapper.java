package com.ilogic.microservices.auth.model.wrapper;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ilogic.microservices.auth.model.BoxSize;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.PositionType;
import com.ilogic.microservices.auth.model.locker.LockerAction;
import com.ilogic.microservices.auth.util.DateUtil;

public class HubMonitorWrapper {
	private String code;
	private String name;
	private boolean active;
	private boolean live = true;	
	private Date liveUpdated;
	
	private String appVersion;	
	private String resourceVersion;	
	private String ipAddress;	
	private Boolean isActiveApp;
	private Long restartAppPerWeekCounter;
	private LockerAction lockerAction = LockerAction.NOTHING;
	
	private Map<BoxSize, Integer> availableBoxes;
	private List<BoxWrapper> boxes;
	private PositionType position;
	private int countOvertime;
	private String dcdzDriver;
	
	public HubMonitorWrapper(Hub hub, int liveMinutes) {		
		this.setCode(hub.getCode());
		this.setName(hub.getName());
		this.setActive(hub.isActive());
		this.setPosition(hub.getPositionType());
		
		this.setIpAddress(hub.getIpAddress());
		this.setLiveUpdated(hub.getLiveUpdated());
		this.setAppVersion(hub.getAppVersion());	
		this.setResourceVersion(hub.getResourceVersion());
		this.setIsActiveApp(hub.getIsActiveApp());
		this.setRestartAppPerWeekCounter(hub.getRestartAppPerWeekCounter());
		this.setLockerAction(hub.getLockerAction());
		// Live or lost connection
		if (HubType.HUB_AUTO.equals(hub.getHubType())) {
			Long diff = DateUtil.getDifferenceMinutes(hub.getLiveUpdated(), new Date());
			this.live = (diff <= liveMinutes);
		}
	}
	
	public HubMonitorWrapper(Hub hub, int liveMinutes, int numOvertime) {		
		this(hub, liveMinutes);
		this.setCountOvertime(numOvertime);
		this.setDcdzDriver(hub.getDcdzStatus());
		
		List<BoxWrapper> wBoxes = hub.getBoxes().stream().map(b -> new BoxWrapper(b)).collect(Collectors.toList());
		this.setBoxes(wBoxes);
	}
	
	public HubMonitorWrapper(Hub hub, Map<BoxSize, Integer> availableBoxes, int liveMinutes) {	
		this(hub, liveMinutes);
		this.setAvailableBoxes(availableBoxes);
	}
	
	public boolean isActive() {
		return active;
	}
	
	public void setActive(boolean active) {
		this.active = active;
	}
	
	public boolean isLive() {
		return live;
	}

	public void setLive(boolean live) {
		this.live = live;
	}

	public Date getLiveUpdated() {
		return liveUpdated;
	}

	public void setLiveUpdated(Date liveUpdated) {
		this.liveUpdated = liveUpdated;
	}

	public String getAppVersion() {
		return appVersion;
	}

	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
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

	public Map<BoxSize, Integer> getAvailableBoxes() {
		return availableBoxes;
	}

	public void setAvailableBoxes(Map<BoxSize, Integer> availableBoxes) {
		this.availableBoxes = availableBoxes;
	}

	public PositionType getPosition() {
		return position;
	}

	public void setPosition(PositionType position) {
		this.position = position;
	}

	public int getCountOvertime() {
		return countOvertime;
	}

	public void setCountOvertime(int countOvertime) {
		this.countOvertime = countOvertime;
	}

	public List<BoxWrapper> getBoxes() {
		return boxes;
	}

	public void setBoxes(List<BoxWrapper> boxes) {
		this.boxes = boxes;
	}

	public String getDcdzDriver() {
		return dcdzDriver;
	}

	public void setDcdzDriver(String dcdzDriver) {
		this.dcdzDriver = dcdzDriver;
	}

	public String getResourceVersion() {
		return resourceVersion;
	}

	public void setResourceVersion(String resourceVersion) {
		this.resourceVersion = resourceVersion;
	}	
}
