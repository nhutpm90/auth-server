package com.ilogic.microservices.auth.model.org;

import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.route.Location;

/**
 * Partner of iLogic in Logistics or/and Hub service 
 */
@Entity
public class Partner {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	
	@ManyToOne
	private Contact partnerInfo;
	
	@OneToMany(fetch = FetchType.LAZY)
	private List<Hub> hubList;
	
	// Partner's office
	@OneToOne
	private Location office;
	
	public List<Hub> getHubList() {
		return hubList;
	}
	public void setHubList(List<Hub> hubList) {
		this.hubList = hubList;
	}
	public Contact getPartnerInfo() {
		return partnerInfo;
	}
	public void setPartnerInfo(Contact partnerInfo) {
		this.partnerInfo = partnerInfo;
	}
	public Location getOffice() {
		return office;
	}
	public void setOffice(Location office) {
		this.office = office;
	}
}
