package com.ilogic.microservices.auth.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * REST API utility
 *
 */
public class MathUtil {
	// The logger
	private static Logger logger = LoggerFactory.getLogger(MathUtil.class);

	public static long roundUp(long amount, long roundUpValue) {
		double ret = roundUpValue * Math.ceil( (double)amount / roundUpValue);
		//logger.info("Round up - amount {} - roundUpValue {} - rounded up amount {}", 
		//		amount, roundUpValue, (long)ret);
		return (long)ret;
	}
	
	public static long roundDown(long amount, long roundDownValue) {
		double ret = roundDownValue * Math.floor((double)amount / roundDownValue);
		//logger.info("Round down - amount {} - roundDownValue {} - rounded down amount {}", 
		//		amount, roundDownValue, (long)ret);
		return (long)ret;
	}
}
