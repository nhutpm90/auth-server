package com.ilogic.microservices.auth.model.operation;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class OrderLinehaulReport {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private Date sendToLinehaulTime;
	private Date collectFromLinehaulTime;
	
	public Date getSendToLinehaulTime() {
		return sendToLinehaulTime;
	}
	public void setSendToLinehaulTime(Date sendToLinehaulTime) {
		this.sendToLinehaulTime = sendToLinehaulTime;
	}
	public Date getCollectFromLinehaulTime() {
		return collectFromLinehaulTime;
	}
	public void setCollectFromLinehaulTime(Date collectFromLinehaulTime) {
		this.collectFromLinehaulTime = collectFromLinehaulTime;
	}
}
