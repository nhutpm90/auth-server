package com.ilogic.microservices.auth.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.ilogic.microservices.auth.service.audit.ActionTrackingService;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.StringUtil;
import com.ilogic.microservices.model.audit.ActionType;

@Aspect
public class ActionAspect {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(ActionAspect.class);
	
	@Autowired
	ActionTrackingService auditService;
	
	@Autowired
	RestUtil restUtil;
	
	@AfterReturning(
			value="execution(* com.ilogic.microservices.auth.service.externalorder.ExternalPartnerApiService.triggerPartnerApi(..))",
			returning="retVal")
	public void triggerPartnerApi(JoinPoint joinPoint, Object retVal){
		String orderCode = (String) joinPoint.getArgs()[1];
		String trackingNumber = (String) joinPoint.getArgs()[2];
		String orderStatus = (joinPoint.getArgs()[3]).toString();
		logger.info("AOP triggerPartnerApi: orderCode {} - trackingNumber {} - orderStatus {} - retVal {}", 
				orderCode, trackingNumber, orderStatus, retVal);
		
		String result = null;
		if(retVal != null) {
			result = StringUtil.subString(retVal.toString(), 0, 200);
		}
		
		if(!AuthConstant.PARTNER_STATUS_NOT_TRIGGER.equals(result)
				&& !AuthConstant.PARTNER_STATUS_TRIGGER_SUCCESS.equals(result)) {
			logger.info("AOP triggerPartnerApi: audit - post cs ticket");
			String content = orderCode + " - " + trackingNumber + " - " + orderStatus;
			
			auditService.saveAction(ActionType.TRIGGER_PARTNER_API, AuthConstant.ILOGIC_SYSTEM, 
					content, result, AuthConstant.ILOGIC_SYSTEM);
			
			// post cs ticket
			restUtil.submitTicket("APP_ISSUE", "HIGH", "Trigger Partner API Issue: " + content, result, 
					AuthConstant.ILOGIC_SYSTEM, "", "", "");
		}
	}
}
