package com.ilogic.microservices.auth.model.wrapper;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.HubType;
import com.ilogic.microservices.auth.model.SortingHub;
import com.ilogic.microservices.auth.model.route.Location;
public class BaseHubWrapper {
	private Long id;
	private HubType hubType;
	private String code;
	private String name;
	private String image;
	private String phone;
	private Location location;
	private String startWorkingHour;
	private String endWorkingHour;	
	private String description;
	private boolean live = true;
		
	public BaseHubWrapper() {
	}
	
	public BaseHubWrapper(String code, String type, String name) {
		this.setCode(code);
		this.setHubType(HubType.valueOf(type));
		this.setName(name);
	}	
	
	public BaseHubWrapper(String code, HubType type, String name) {
		this.setCode(code);
		this.setHubType(type);
		this.setName(name);
	}
	
	public BaseHubWrapper(Object[] record){
		this((String)record[0], HubType.valueOf((String)record[1]), (String)record[2]);
	}
	
	public BaseHubWrapper(SortingHub sorting) {	
		this.setId(sorting.getId());
		this.setName(sorting.getName());
		this.setCode(sorting.getCode());
		this.setLocation(sorting.getLocation());
	}
	
	public BaseHubWrapper(Long id, String code, HubType type, String name, 
			String image, String phone, String description,
			Location location, Date startWorkingHour, Date endWorkingHour){
		this(code, type, name);
		this.setId(id);
		this.setImage(image);
		this.setPhone(phone);
		this.setDescription(description);
		this.setLocation(location);
		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
		if (startWorkingHour != null) {
			this.setStartWorkingHour(sdf.format(startWorkingHour));
		}
		if (endWorkingHour != null) {
			this.setEndWorkingHour(sdf.format(endWorkingHour));
		}
	}		
	
	public BaseHubWrapper(Hub hub) {		
		this(hub.getId(), hub.getCode(), hub.getHubType(), hub.getName(),
			hub.getImage(), hub.getPhone(), hub.getDescription(), hub.getLocation(), 
			hub.getStartWorkingHour(), hub.getEndWorkingHour());	
	}
		
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}	
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public Location getLocation() {
		return location;
	}
	public void setLocation(Location location) {
		this.location = location;
	}
	public HubType getHubType() {
		return hubType;
	}
	public void setHubType(HubType hubType) {
		this.hubType = hubType;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}	
	public String getStartWorkingHour() {
		return startWorkingHour;
	}
	public void setStartWorkingHour(String startWorkingHour) {
		this.startWorkingHour = startWorkingHour;
	}
	public String getEndWorkingHour() {
		return endWorkingHour;
	}
	public void setEndWorkingHour(String endWorkingHour) {
		this.endWorkingHour = endWorkingHour;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

	public boolean isLive() {
		return live;
	}

	public void setLive(boolean live) {
		this.live = live;
	}
}
