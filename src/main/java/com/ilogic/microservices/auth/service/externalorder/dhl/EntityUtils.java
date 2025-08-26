//package com.ilogic.microservices.auth.service.externalorder.dhl;
//
//import javax.xml.datatype.DatatypeFactory;
//import javax.xml.datatype.XMLGregorianCalendar;
//
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.DatElGrpType;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.DatElmntType;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.DatElmntValType;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.DtmUTCType;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.EventCreateAndPublishMultipleCM2;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.EvtMsgType;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.EvtMsgType.Bd.BOEvt;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.EvtMsgType.Bd.BOEvt.Evt;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.EvtType.ScnSw;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.GenInfo;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.HDR;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.ObjectFactory;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.OpsFncIdType;
//import com.ilogic.microservices.auth.service.externalorder.dhl.model.PartIdentification;
//
//public class EntityUtils {
//
//	public static EventCreateAndPublishMultipleCM2 createDhlEntity() {
//		EventCreateAndPublishMultipleCM2 eventCreateAndPublishMultipleCM2 = null;
//		try {
//			XMLGregorianCalendar xmlGregorianCalendar = DatatypeFactory.newInstance()
//					.newXMLGregorianCalendar("2019-02-14T03:05:21");
//
//			ObjectFactory WS_CLIENT_FACTORY = new ObjectFactory();
//
//			eventCreateAndPublishMultipleCM2 = WS_CLIENT_FACTORY.createEventCreateAndPublishMultipleCM2();
//			EvtMsgType evtMsg = new EvtMsgType();
//			eventCreateAndPublishMultipleCM2.setEvtMsg(evtMsg);
//
//			HDR hdr = new HDR();
//			EvtMsgType.Bd bd = new EvtMsgType.Bd();
//			evtMsg.setHdr(hdr);
//			evtMsg.setBd(bd);
//
//			hdr.setId("4470c37e-bceb-4adf-bf17-1bc551e2a066");
//			hdr.setVer("2.0");
//			hdr.setDtm(xmlGregorianCalendar);
//			hdr.setTmOff("+00:00");
//
//			GenInfo gi = new GenInfo();
//			hdr.setGI(gi);
//
//			gi.setSrcAppCd("ILOGIC");
//
//			PartIdentification sndr = new PartIdentification();
//			hdr.setSndr(sndr);
//
//			sndr.setAppCd("ILOGIC");
//			sndr.setAppNm("ILOGIC");
//			sndr.setAppVer("1.000");
//
//			PartIdentification rcp = new PartIdentification();
//			hdr.getRcp().add(rcp);
//
//			rcp.setAppCd("WSB");
//			rcp.setAppNm("Web Service Broker");
//
//			BOEvt boEvt = new BOEvt();
//			bd.getBOEvt().add(boEvt);
//
//			gi = new GenInfo();
//			gi.setCorrId("4470c37e-bceb-4adf-bf17-1bc551e2a066");
//			boEvt.setGI(gi);
//
//			boEvt.setPcsId("P9344847555");
//			Evt evt = new Evt();
//			boEvt.getEvt().add(evt);
//
//			evt.setTyCd("CC000");
//			DtmUTCType dtm = new DtmUTCType();
//			evt.setDtm(dtm);
//
//			dtm.setOff("+01:00");
//			dtm.setValue(xmlGregorianCalendar);
//
//			DtmUTCType recDtm = new DtmUTCType();
//			recDtm.setOff("+01:00");
//			recDtm.setValue(xmlGregorianCalendar);
//			evt.setRecDtm(recDtm);
//
//			DtmUTCType sdtm = new DtmUTCType();
//			sdtm.setOff("+01:00");
//			sdtm.setValue(xmlGregorianCalendar);
//			evt.setSDtm(sdtm);
//
//			evt.setRCd("CCPCK");
//
//			OpsFncIdType copsfncid = new OpsFncIdType();
//			copsfncid.setOpsFncTyCd("DRL");
//			copsfncid.setOpsFncId("OSLOSL");
//
//			DatElmntType adddtel = new DatElmntType();
//			adddtel.setCd("RouteCd");
//			DatElmntValType val = new DatElmntValType();
//			val.setValue("02SS");
//			adddtel.setVal(val);
//			copsfncid.getOpsFncIdAddDtEl().add(adddtel);
//
//			adddtel = new DatElmntType();
//			adddtel.setCd("CycCd");
//			val = new DatElmntValType();
//			val.setValue("S");
//			adddtel.setVal(val);
//			copsfncid.getOpsFncIdAddDtEl().add(adddtel);
//
//			evt.setCOpsFncId(copsfncid);
//
//			evt.setCIndvId("ILOGIC_01");
//			ScnSw scnsw = new ScnSw();
//			scnsw.setScnSwV("10");
//			scnsw.setValue("SwipBox Lockers NO 10027");
//			evt.setScnSw(scnsw);
//
//			evt.setCMthCd("AUT");
//
//			DatElGrpType datelgrp = new DatElGrpType();
//			datelgrp.setCd("CommonGrp");
//			DatElmntType datel = new DatElmntType();
//			datel.setCd("FcId");
//			val = new DatElmntValType();
//			val.setValue("OSL122");
//			datel.setVal(val);
//			datelgrp.getDatEl().add(datel);
//
//			evt.getDatElGrp().add(datelgrp);
//		} catch (Exception ex) {
//			ex.printStackTrace();
//		}
//		return eventCreateAndPublishMultipleCM2;
//	}
//}
