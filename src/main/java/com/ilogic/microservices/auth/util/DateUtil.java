package com.ilogic.microservices.auth.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import org.apache.commons.lang.StringUtils;

public class DateUtil {
	
	public static String formatDateTime(String language, Date d) {
		if ((language == null) || ("VN".equals(language))) {
			return new SimpleDateFormat("HH:mm dd/MM/yy").format(d);
		} else {
			return new SimpleDateFormat("yy/MM/dd HH:mm").format(d);
		}
	}
	
	public static String formatShortenDate(String language, Date d) {
		if ((language == null) || ("VN".equals(language))) {
			return new SimpleDateFormat("dd/MM/yy").format(d);
		} else {
			return new SimpleDateFormat("yy/MM/dd").format(d);
		}
	}
	
	public static String formatShortenDateNew(String language, Date d) {
		if ((language == null) || ("VN".equals(language))) {
			return new SimpleDateFormat("dd-MM-yyyy").format(d);
		} else {
			return new SimpleDateFormat("yyyy-MM-dd").format(d);
		}
	}
	
	public static String formatDate(String language, Date d) {
		if ((language == null) || ("VN".equals(language))) {
			return new SimpleDateFormat("dd/MM/yyyy").format(d);
		} else {
			return new SimpleDateFormat("yyyy/MM/dd").format(d);
		}
	}
	
	public static Date convertDateTime(String language, String d) throws ParseException {
		if ((language == null) || ("VN".equals(language))) {
			return new SimpleDateFormat("dd-MM-yyyy HH:mm").parse(d);
		} else {
			return new SimpleDateFormat("yyyy-MM-dd HH:mm").parse(d);
		}
	}
	
	public static boolean isSameDay(Date d1, Date d2) {
		if ((d1 != null) && (d2 != null)) {
			DateFormat df = new SimpleDateFormat("yyyyMMdd");
			return df.format(d1).equals(df.format(d2));
		} else {
			return false;
		}
    }
	
	public static Date addHours(Date d, long hours){
		if (d == null) {
			return d;
		}
		long dTime = d.getTime();
		d.setTime(dTime + hours * 3600000); //ms
		return d;
	}
	
	public static Date addMinutes(Date d, long minutes){
		if (d == null) {
			return d;
		}
		long dTime = d.getTime();
		d.setTime(dTime + minutes * 60000); //ms
		return d;
	}
	
	public static Date addHours(long hours){
		return DateUtil.addHours(new Date(), hours);
	}
	
	public static Date addDays(Date d, long days){
		if (d == null) {
			return d;
		}
		long dTime = d.getTime();
		d.setTime(dTime + days * 24 * 3600000); //ms
		return d;
	}
	
	public static Date addDays(long days) {
		return DateUtil.addDays(new Date(), days);
	}
	
	public static long getDifferenceHours(Date start, Date end, long freeChargeMinutes) {	
		if ((start == null) || (end == null)) {	
			return 0;
		}
		long diffHour = (end.getTime() - start.getTime() - freeChargeMinutes * 60000) / 3600000;
		if (((end.getTime() - start.getTime()) % 3600000) > 0) {
			diffHour += 1;
		}
		return diffHour;
	}
	
	public static long getDifferenceMinutes(Date start, Date end) {
		if ((start == null) || (end == null)) {	
			return 0;
		}
		
		long diffMinute = (end.getTime() - start.getTime()) / 60000;
		if (((end.getTime() - start.getTime()) % 60000) > 0) {
			diffMinute += 1;
		}
		return diffMinute;
	}
	
	public static int countDifferenceDays(Date start, Date end){
		if ((start != null) && (end != null)) {			
			return (int)(end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24);
		}
		return 0;
	}
	
	public static int countDaysWithoutTime(Date start, Date end){
		if ((start != null) && (end != null)) {	
			// Same day -> means 1 day
			start = DateUtil.beginOfDay(start);
			end = DateUtil.beginOfDay(end);
			int countDays = (int)(end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24);
			return countDays + 1; 
		}
		return 0;
	}
	
	public static boolean expired(Date d, Date expiredDate){
		return d.getTime() > expiredDate.getTime();
	}
	
	/**
	 * Unit is milliseconds.
	 */
	public static boolean expired(Date d, long period){
		Date currDate = new Date();
		if (d != null) {
			return currDate.getTime() > d.getTime() + period;
		} else {
			return true;
		}
	}
	
	public static Date beginOfDay(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);

		return cal.getTime();
	}

	public static Date endOfDay(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 23);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.SECOND, 59);
		cal.set(Calendar.MILLISECOND, 999);

		return cal.getTime();
	}

	public static Date firstDateOfMonth(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.DAY_OF_MONTH, cal.getActualMinimum(Calendar.DAY_OF_MONTH));
		return cal.getTime();
	}
	
	public static Date lastDateOfMonth(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
		return cal.getTime();
	}
	
	public static Date endOfDayWithoutMilliSecond(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 23);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.SECOND, 59);

		return cal.getTime();
	}
	
	public static Long msToHour(Long ms) {
		Long hours = ms/3600000;
		if ((ms % 3600000) > 0) {
			hours += 1;
		}
		return hours;
	}
	
	public static int getBoxUsageTimeInDays(Long boxUsageTimeInHours) {
		return (int)boxUsageTimeInHours.intValue() / 24;
	}
	
	public static String operatingHour(Date startHour, Date endHour) {
		SimpleDateFormat fm = new SimpleDateFormat("HH:mm");
		if ((startHour != null) && (endHour != null)) {			
			return fm.format(startHour) + " - " + fm.format(endHour);
		} 
		if (startHour != null) {
			return fm.format(startHour);
		}
		if (endHour != null) {
			return fm.format(endHour);
		}
		return "";
	}
	
	public static boolean sameHour(Date t1, Date t2) {
		SimpleDateFormat fm = new SimpleDateFormat("HH");
		if ((t1 != null) && (t1 != null)) {			
			return fm.format(t1).equals(fm.format(t2));
		} 		
		return false;
	}
	
	public static boolean sameHour(Date t1, String hour) {
		if (StringUtils.isEmpty(hour)) {
			return false;
		}
		try {
			Date triggerTime = new SimpleDateFormat("HH").parse(hour);
			return DateUtil.sameHour(t1, triggerTime);
		} catch (ParseException pex) {			
		}
		return false;
	}

	public static String currentHour(Date d) {
		SimpleDateFormat fm = new SimpleDateFormat("HH");
		return fm.format(d);
	}
	
	public static void main(String[] args) {
		System.out.println(currentHour(new Date()));
	}
}
