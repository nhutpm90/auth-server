package com.ilogic.microservices.auth.util;

import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;

import com.ilogic.microservices.auth.model.payment.PaymentCode;

/**
 * REST API utility
 *
 */
public class StringUtil {
	public static boolean isEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        Pattern p = Pattern.compile(".+@.+\\.[a-z]+");
        Matcher m = p.matcher(email);
        return m.matches();
    }
	
	public static String shortenText(String text) {
		if (text.length() > 255) {
			text = text.substring(0, 254);
		}
		return text;
	}
	
	/**
	 * Phone number is 10 or 11 numbers
	 * @param phoneNumber
	 * @return
	 */
	public static boolean isPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }
        Pattern p = Pattern.compile("\\d{8,11}");
        Matcher m = p.matcher(phoneNumber);
        return m.matches();
    }
	/**
	 * Shorten name of Administration Level 1 or 2 
	 * @param level
	 * @return
	 */
	public static String shortenLocation(String level){
		if (level == null) {
			return null;			
		}
		StringBuilder sb = new StringBuilder();
	    Arrays.asList(level.split(" "))
	    	.forEach(s -> sb.append(Character.toUpperCase(s.charAt(0))));
	    return sb.toString();
	}
	
	/**
	 * Generate unique Password Reset Token
	 * @return
	 */
	public static String generatePwdResetToken(){
		UUID uuid = UUID.randomUUID();
		return uuid.toString();
	}
	
	/**
	 * Generate remark of account statement
	 * @param pCode
	 * @param payer 
	 * @param orderCode
	 * @param amount
	 * @return
	 */
	public static String getRemark(PaymentCode pCode, 
			String payer, String payee, 
			String orderCode, Long amount, String note){
		String remark = "";
		if (pCode != null) {
			switch (pCode.getPaymentCode()) {
			    case AuthConstant.CODE_DRIVER_CASH_ADVANCED:
				case AuthConstant.CODE_PARTNER_FEE:
				case AuthConstant.CODE_PARTNER_VAT:
					remark = String.format(pCode.getRemark(), amount, payee);
					break;
				case AuthConstant.CODE_BONUS:
				case AuthConstant.CODE_SWEETBOX_FEE:
				case AuthConstant.CODE_SWEETBOX_VAT:
				case AuthConstant.CODE_SP_FEE:
				case AuthConstant.CODE_SP_VAT:
				case AuthConstant.CODE_HUBBER_BONUS:
					remark = String.format(pCode.getRemark(), amount, payer);
					break;
				case AuthConstant.CODE_DRIVER_REFUND:
				case AuthConstant.CODE_DEPOSIT:
					remark = String.format(pCode.getRemark(), payer, amount);
					break;
				case AuthConstant.CODE_WITHDRAW:
					remark = String.format(pCode.getRemark(), payee, amount);
					break;
				case AuthConstant.CODE_ILOGIC_COMMISSION:				
				case AuthConstant.CODE_FEE:
				case AuthConstant.CODE_ILOGIC_COLLECT_COD: 
				case AuthConstant.CODE_VAT:
				case AuthConstant.CODE_WITHDRAW_COD:
				case AuthConstant.CODE_COUPON:
				case AuthConstant.CODE_CUSTOMER_CANCEL_FEE:
				case AuthConstant.CODE_COMPENSATION:
					remark = String.format(pCode.getRemark(), amount, orderCode, payer);
					break;
				case AuthConstant.CODE_DREFUND:
					remark = String.format(pCode.getRemark(), amount, orderCode, payee);
					break;
				case AuthConstant.CODE_DRIVER_COLLECT_COD:
				case AuthConstant.CODE_HUBBER_COLLECT_COD:
				case AuthConstant.CODE_ICC_COLLECT_FEE:
				case AuthConstant.CODE_ICC_COLLECT_VAT:
				case AuthConstant.CODE_ICC_COLLECT_COD:
					remark = String.format(pCode.getRemark(), payer, amount, orderCode, payee);
					break;
				case AuthConstant.CODE_CUSTOMER_FEE:
				case AuthConstant.CODE_CUSTOMER_VAT:
					remark = String.format(pCode.getRemark(), amount, orderCode, payer, payee);
					break;
				case AuthConstant.CODE_DRIVER_PARTNER_FEE:
				case AuthConstant.CODE_DRIVER_PARTNER_VAT:
					remark = String.format(pCode.getRemark(), payer, amount, payee, note);
					break;
				case AuthConstant.CODE_ILOGIC_COLLECT_FEE:
				case AuthConstant.CODE_ILOGIC_COLLECT_VAT:
				case AuthConstant.CODE_ILOGIC_COLLECT_ECOD_CUSTOMER:
				case AuthConstant.CODE_ILOGIC_COLLECT_CCOD_CUSTOMER:
					remark = String.format(pCode.getRemark(), payer, amount, orderCode);
					break;
				case AuthConstant.CODE_DRIVER_COMMISSION:
					remark = String.format(pCode.getRemark(), payee, amount, orderCode);
					break;
				default:
					break;
			}
		}
		return remark;	
	}
		
	public static String unAccent(String s) {
		try {
			String temp = Normalizer.normalize(s, Normalizer.Form.NFD);
			Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
			return pattern.matcher(temp).replaceAll("").replaceAll("Đ", "D").replaceAll("đ", "d");
		}catch(Exception e) {
			return s;
		}
	}	
	
	public static String dAccent(String s) {
		return s.replaceAll("D", "Đ").replaceAll("d", "đ");
	}	
	
	public static Locale getPreferredLocale(String language) {
		if ((language == null) || ("VN".equals(language))) {
			return new Locale("vi", "VN");
		} else {
			return Locale.US;
		}
	}
	
	public static String formatNumber(String language, long number) {
		Locale locale = StringUtil.getPreferredLocale(language);
		NumberFormat nf = NumberFormat.getInstance(locale);
		return nf.format(number);	
	}
	
	public static String pricingTemplate(String templateName){
		if (StringUtils.isEmpty(templateName)){
			return AuthConstant.ILOGIC_TEMPLATE;
		}
		return templateName;
	}
	
	/**
	 * Format <last 4 digit phone number>-<OTP>
	 * @param s
	 * @return
	 */
	public static String qrCollectionCode(String phoneNumber, String otp){
		if (StringUtils.isEmpty(phoneNumber)) {
			return otp;
		}
		String qr = phoneNumber.substring(phoneNumber.length() - 4) + "-" + otp;
		return qr;
	}
	
	/**
	 * startIdx - inclusive
	 * endIdx - exclusive.
	 * @param str
	 * @param startIdx
	 * @param endIdx
	 * @return
	 */
	public static String subString(String str, int startIdx, int endIdx) {
		String ret = "";
		if(startIdx < endIdx && str != null && !str.isEmpty()) {
			int length = str.length();
			if(endIdx > length) {
				endIdx = length;
			}
			ret = str.substring(startIdx, endIdx);
		}
		return ret;
	}
}
