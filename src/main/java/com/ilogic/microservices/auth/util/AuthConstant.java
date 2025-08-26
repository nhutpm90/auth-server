package com.ilogic.microservices.auth.util;

import java.util.List;

import javax.persistence.ElementCollection;

import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardBoxWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardConsigneeWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardDropOffWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardHubWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardOrderWrapper;
import com.ilogic.microservices.auth.model.external.standard.wrapper.ExternalStandardPickupWrapper;

public class AuthConstant {
	public static final String ILOGIC_ACCOUNT = "9999999999";
	public static final String ILOGIC_SYSTEM = "ILOGIC";
	public static final String ILOGIC_TEMPLATE = "ILOGIC";
	public static final String APP_AUTH_SERVER = "auth-server";	
	public static final String IMG_TYPE = "png";
	public static final String LOGO = "logo.png";
	
	public static String TOUCHLESS_PICKUP = "3W6q0HCB";
	
	public static final String ANONYMOUS_USER = "anonymousUser";
	
	public static final String LOST_PARCEL = "LOST_PARCEL";
	public static final String OVERDUE = "OVERDUE";
	
	public static final String RESERVE_IMMEDIATELY = "IMMEDIATELY";
	public static final String RESERVE_LATER = "LATER";
	
	public static final String INTEGRATION_API = "API";
	public static final String INTEGRATION_FTP = "FTP";
	
	public static final String INTEGRATION_API_AMHP_V1 = "AMHP_V1";
	public static final String INTEGRATION_API_VERSION_V1 = "V1";
	public static final String INTEGRATION_API_VERSION_V2 = "V2";
	
	public static final String INTEGRATION_API_STANDARD_V1 = "STANDARD_V1";
	public static final String INTEGRATION_API_STANDARD_DO_V1 = "STANDARD_DO_V1";
	public static final String INTEGRATION_API_STANDARD_RE_V1 = "STANDARD_RE_V1";
	public static final String INTEGRATION_API_STANDARD_MO_V1 = "STANDARD_MO_V1";
	
	public static final String INTEGRATION_API_STANDARD_PO_V1 = "STANDARD_PO_V1";
	
	public static final String INTEGRATION_API_DROPOFF_V1 = "DROPOFF_V1";
	public static final String INTEGRATION_API_RETURN_V1 = "RETURN_V1";
	
	public static final String MULTI_BOXES = "MULTI_BOXES";
	public static final String SINGLE_BOX = "SINGLE_BOX";
	
	public static final String MULTI_ORDERS = "MULTI_ORDERS";
	public static final String SINGLE_ORDER = "SINGLE_ORDER";
	
	public static final String SMS = "SMS";
	public static final String EMAIL = "EMAIL";
	public static final String ZALO = "ZALO";
	public static final String RETURN_SMS = "RETURN_SMS";
	public static final String RETURN_EMAIL = "RETURN_EMAIL";
	
	public static final String GOOGLE_CLOUD_STORAGE = "GOOGLE_CLOUD";
	public static final String GOOGLE_DRIVE_STORAGE = "GOOGLE_DRIVE";
	
	public static final String ACCOUNT = "account";
	public static final String CUSTOMER = "customer";
	public static final String ICC = "icc";
	public static final String STAFF = "staff";
	public static final String DRIVER = "driver";
	public static final String SENDER = "sender";
	public static final String RECIPIENT = "recipient";
	public static final String HUBBER = "hubber";
	public static final String SELLER = "seller";
	public static final String VENDOR = "vendor";
	public static final String VEHICLE = "vehicle";
	public static final String TRANSACTION = "transaction";
	public static final String REVIEW = "review";	
	public static final String ORDER = "order";
	public static final String PAYMENT = "payment";
	public static final String HUB = "hub";
	public static final String BOX = "box";
	public static final String SUBBOX = "subbox";
	
	public static final String NAVIGATION = "navigation";
	public static final String NO_SIGNATURE = "0";
	public static final String SIGNATURE = "1";
	
	public static final Integer IS_ZONE_HUB = new Integer(1);
	public static final Integer IS_BUS = new Integer(2);
	public static final Integer IS_SORTING = new Integer(3);
	
	public static final String SELLER_KEYCODE = "SHOP";
	public static final String STAFF_KEYCODE = "ILG";
	public static final String WAREHOUSE_KEYCODE = "WH";
	
	// PAYMENT CODE
	public static final String CODE_DEPOSIT = "DH";
	public static final String CODE_WITHDRAW = "WH";
	public static final String CODE_ILOGIC_COMMISSION = "ICOMM";
	public static final String CODE_VAT = "VAT";
	public static final String CODE_DRIVER_COMMISSION = "DCOMM";	
	public static final String CODE_COUPON = "COUPON";
	public static final String CODE_BONUS = "DHBONUS";
	public static final String CODE_DREFUND = "DREFUND";
	
	public static final String CODE_FEE = "FEE";
	public static final String CODE_WITHDRAW_COD = "WHCOD";
	public static final String CODE_CUSTOMER_CANCEL_FEE = "CFEE";
	public static final String CODE_COMPENSATION = "COMPE";	
	
	public static final String CODE_SWEETBOX_FEE = "SFEE";
	public static final String CODE_SWEETBOX_VAT = "SVAT";
	
	public static final String CODE_CUSTOMER_FEE = "HFEE";
	public static final String CODE_CUSTOMER_VAT = "HVAT";
	
	public static final String CODE_DRIVER_COLLECT_COD = "CDDHCOD";
	public static final String CODE_ILOGIC_COLLECT_ECOD_CUSTOMER = "CDHECOD";
	public static final String CODE_ILOGIC_COLLECT_CCOD_CUSTOMER = "CDHCOD";
	public static final String CODE_ILOGIC_COLLECT_COD = "HDHCOD";
	public static final String CODE_HUBBER_COLLECT_COD = "CHDHCOD";
	
	public static final String CODE_ILOGIC_COLLECT_FEE = "DHFEE";
	public static final String CODE_ILOGIC_COLLECT_VAT = "DHVAT";
	public static final String CODE_ICC_COLLECT_FEE = "DTFEE";
	public static final String CODE_ICC_COLLECT_VAT = "DTVAT";
	public static final String CODE_ICC_COLLECT_COD = "DTDHCOD";

	
	public static final String CODE_PARTNER_FEE = "PPAYMENT";
	public static final String CODE_PARTNER_VAT = "PPVAT";
	public static final String CODE_DRIVER_CASH_ADVANCED = "IPAYMENT";
	public static final String CODE_DRIVER_PARTNER_FEE = "DPAYMENT";
	public static final String CODE_DRIVER_PARTNER_VAT = "DPVAT";
	public static final String CODE_DRIVER_REFUND = "IDPAYMENT";
	public static final String CODE_SP_FEE = "SPFEE";
	public static final String CODE_SP_VAT = "SPVAT";
	public static final String CODE_HUBBER_BONUS = "HCOMM";
	
	// SPECIAL PRICING RULES
	public static final String MIN_SHIPPING_FEE = "MIN_SHIPPING_FEE";
	public static final String DRIVER_EARNING = "DRIVER_EARNING";
    public static final String ROUND_UP_DRIVER_EARNING = "ROUND_UP_DRIVER_EARNING";
	public static final String ROUND_UP_TOTAL_FEE = "ROUND_UP_TOTAL_FEE";
	public static final String COD_FEE = "COD_FEE";
	public static final String CASH_ADVANCED_FEE = "CASH_ADVANCED_FEE";
	public static final String VAT = "VAT";
	public static final String DOOR_TO_DOOR_FEE = "DOOR_TO_DOOR_FEE";
	public static final String DRIVER_RETURNED_SENDER_EARNING = "DRIVER_RETURNED_EARNING";
	public static final String DRIVER_RETURNED_ILOGIC_EARNING = "DRIVER_RETURNED_ILOGIC_EARNING";
	public static final String DRIVER_RETURNED_HUB_EARNING = "DRIVER_RETURNED_HUB_EARNING";
	
	// TRACING
	public static final String NO_ACCOUNT_INFO = "NS_003";
	public static final String NO_CONTACT_INFO = "NS_004";
	
	// ERROR CODE
	public static final String ERR_NO_DATA = "ECS_000";
	public static final String ERR_USERNAME_NOTFOUND = "ECS_001";	
	public static final String ERR_USERNAME_LOCKED = "ECS_002";
	public static final String ERR_USERNAME_INACTIVE = "ECS_003";
	public static final String ERR_USERNAME_INVALID = "ECS_004";
	public static final String ERR_USERNAME_EXISTING = "ECS_005";	
	public static final String ERR_ACCOUNT_NOTFOUND = "ECS_006";
	public static final String ERR_OTP_NOTMATCH = "ECS_007";
	public static final String ERR_OTP_EXCEEDRETRYLIMIT = "ECS_008";
	public static final String ERR_EMAIL_NOTMATCH = "ECS_009";
	public static final String ERR_PWD_NOTMATCH = "ECS_010";
	public static final String ERR_PWDTOKEN_INVALID = "ECS_011";
	public static final String ERR_DRIVER_NOTFOUND = "ECS_012";
	public static final String ERR_KYC_APRROVED = "ECS_013";
	public static final String ERR_EMAIL_SEND = "ECS_015";
	public static final String ERR_ROLE_INVALID = "ECS_014";
	
	public static final String ERR_REFERRAL_NOTFOUND = "ECS_016";
	
	public static final String ERR_ORDER_NOT_FOUND = "ECS_100";	
	public static final String ERR_ORDERSTATUS_CHANGED = "ECS_101";	
	public static final String ERR_NOPERMISSION = "ECS_102";	
	public static final String ERR_FOORDER_INPROCESS = "ECS_103";
	public static final String ERR_ORDER_NOTSUPPORT = "ECS_104";
	public static final String ERR_ORDER_RATED = "ECS_105";
	public static final String ERR_ORDER_INVALID_STATUS = "ECS_106";
	public static final String ERR_ORDER_IS_EXISTED = "ECS_107";
	public static final String ERR_APIKEY_NOT_FOUND = "ECS_108";
	public static final String ERR_TRACKING_NOT_FOUND = "ECS_109";
	public static final String ERR_APIKEY_IS_EXPIRED = "ECS_110";
	public static final String ERR_ORDER_TYPE = "ECS_111";	
	public static final String ERR_MAX_OVERTIME = "ECS_112";
	public static final String ERR_FOORDER_ACCEPTED = "ECS_113";
	public static final String ERR_INVALID_TRANS = "ECS_114";
	public static final String ERR_PUBLICKEY_NOTFOUND = "ECS_115";
	public static final String ERR_SERVICEID_IS_EXISTED = "ECS_116";
	public static final String ERR_PARCEL_SIZE = "ECS_117";
	public static final String ERR_WAYBILL_DUPLICATED = "ECS_118";
	public static final String ERR_ORDER_INVALID_RECIPIENT = "ECS_119";
	public static final String ERR_PARTNER_NOT_FOUND = "ECS_120";	
	
	
	public static final String ERR_WAYBILL_EMPTY = "ECS_121";
	public static final String ERR_ALREADY_RETURNED_TO_SENDER = "ECS_122";
	
	public static final String ERR_PARTNER_INSTANT_ORDER_EXCEED_QUOTA = "ECS_123";
	
	public static final String ERR_ORDER_CREATION_LIMIT_REACHED = "ECS_124";
	
	public static final String ERR_ASSET_MAXSIZE = "ECS_300";	
	public static final String ERR_ASSET_UPLOAD = "ECS_301";
	public static final String ERR_ASSET_INVALID_KEY = "ECS_302";
	public static final String ERR_ASSET_NOT_FOUND = "ECS_303";
	public static final String ERR_ASSET_INVALID_STREAM = "ECS_304";
	public static final String ERR_ASSET_UNSUPPORTED_FORMAT = "ECS_305";
	public static final String ERR_PATH_INVALID = "ECS_306";
	
	public static final String ERR_OPERATION_TRACE_CLOSED = "ECS_401";
	public static final String ERR_OPERATION_TRACE_NOTFOUND = "ECS_402";
	public static final String ERR_OPERATION_TRACE_CLOSED_ALREADY = "ECS_403";
	
	public static final String ERR_SMS_SEND = "ECS_501";
	public static final String ERR_NOTIFICATION_APP = "ECS_502";
	//public static final String SUCCESS_SMS_SEND = "ECS_503";
	
	public static final String ERR_HUB_ACTIVATE_ACCOUNT_EXPIRED = "ECS_601";
	public static final String ERR_HUB_ERR_ACCOUNT_NOTFOUND_OR_NOT_ACTIVATE = "ECS_602";
	public static final String ERR_HUB_FULL_CAPACITY = "ECS_603";
	public static final String ERR_BOX_NOT_EMPTY = "ECS_604";
	public static final String ERR_BOX_SIZE_CAN_NOT_CONTAIN_ORDER = "ECS_605";
	public static final String ERR_NOT_ENOUGH_BOX_FOR_ORDER = "ECS_606";
	public static final String ERR_BOX_TOKEN_EXPIRED = "ECS_607";
	public static final String ERR_HUB_ACCOUNT_ROLE_NOT_FOUND = "ECS_608";
	public static final String ERR_HUB_ACCOUNT_UNDEFINE = "ECS_609";
	public static final String ERR_HUB_ACCOUNT_ROLE_EXISTED = "ECS_610";
	public static final String ERR_BOX_NOT_MATCH_PHONENUMBER = "ECS_611";
	public static final String ERR_BOX_NOT_MATCH_ORDER_CODE = "ECS_612";	
	public static final String ERR_BOX_NOTFOUND = "ECS_613";
	public static final String ERR_SUBBOX_NOTFOUND = "ECS_614";
	public static final String ERR_NO_BOX_AVAILABLE = "ECS_615";
	public static final String ERR_HUB_NOTFOUND = "ECS_616";
	public static final String ERR_SECURECODE_INVALID = "ECS_617";
	public static final String ERR_BOX_INVALID = "ECS_618";
	//public static final String ERR_BOX_AVAILABLE = "ECS_619";
	public static final String ERR_HUB_NOTSUPPORT = "ECS_620";
	public static final String ERR_NO_DROPOFF_BOX = "ECS_621";
	public static final String ERR_BOX_HOUR_INVALID = "ECS_622";
	public static final String ERR_HUB_INVALID = "ECS_623";
	public static final String ERR_WRONG_SERVICE = "ECS_624";
	
	public static final String ERR_NO_ENTITY= "ECS_700";
	public static final String ERR_ENTITY_DUPLICATE_UNIQUE_CODE= "ECS_701";
	
	public static final String ERR_CAMPAIGN_NOTFOUND = "ECS_800";
	
	public static final String ERR_FO_PRICING_RULE_EXISTING = "ECS_900";
	public static final String ERR_SO_PRICING_RULE_EXISTING = "ECS_901";
	public static final String ERR_EO_PRICING_RULE_EXISTING = "ECS_902";
	
	public static final String ERR_STAMP_ORDER_EXISTED = "ECS_1000";
	public static final String ERR_STAMP_IN_USED = "ECS_1001";
	public static final String ERR_STAMP_NOTFOUND = "ECS_1002";
	
	public static final String ERR_PAYMENT_INVALID = "ECS_1100";
	public static final String ERR_OFFER_INVALID = "ECS_1101";
	
	public static final String ERR_UNKNOWN= "ECS_100000";	
	
	// error code for POS
	public static final String ERR_POS_BOX_NOTFOUND = "ECS_4000";
	public static final String ERR_POS_INVALID_BOX_GOODS_STATUS = "ECS_4002";
	public static final String ERR_POS_HUB_NOTFOUND = "ECS_4003";
	public static final String ERR_POS_INVALID_PAYMENT_TRANS_ID = "ECS_4004";
	public static final String ERR_POS_INVALID_ACCOUNT = "ECS_4005";
	public static final String ERR_POS_PRODUCT_NOTFOUND = "ECS_4006";
	public static final String ERR_POS_ORDER_NOT_FOUND = "ECS_4007";
	public static final String ERR_POS_INVALID_ORDER_STATUS = "ECS_4008";
	public static final String ERR_POS_BOX_TOKEN_NOT_FOUND = "ECS_4009";
	public static final String ERR_POS_BOX_TOKEN_EXISTED = "ECS_4010";
	public static final String ERR_POS_INVALID_RECEIVER_INFO = "ECS_4011";
	public static final String ERR_POS_EXCEED_BUYING_LIMIT = "ECS_4012";
	public static final String ERR_POS_INVALID_TOKEN_STATUS = "ECS_4013";
	public static final String ERR_POS_NOT_FOUND_AVAILABLE_BOX = "ECS_4014";
//	public static final String ERR_POS_ = "ECS_400";
//	public static final String ERR_POS_ = "ECS_400";
//	public static final String ERR_POS_ = "ECS_400";
//	public static final String ERR_POS_ = "ECS_400";
//	public static final String ERR_POS_ = "ECS_400";
//	public static final String ERR_POS_ = "ECS_400";
//	public static final String ERR_POS_ = "ECS_400";
//	public static final String ERR_POS_ = "ECS_400";
	
	// error code for offer
	public static final String APPLY_OFFER_SUCCESS = "ECS_3000";
	public static final String ERR_ORDER_TYPE_NOT_APPLICABLE = "ECS_3001";
	public static final String ERR_OFFER_TYPE_EXPIRED_OR_NOT_APPLICABLE = "ECS_3002";
	public static final String ERR_OFFER_REDEMPTION_IS_EXCEEDED = "ECS_3003";
	public static final String ERR_ORDER_VALUE_IS_INVALID = "ECS_3004";
	public static final String ERR_OFFER_APPLY_RANGE_IS_NOT_APPLICABLE = "ECS_3005";
	public static final String ERR_ACC_IS_NOT_APPLIED = "ECS_3006";
	public static final String ERR_ACC_REDEMPTION_IS_EXCEEDED = "ECS_3007";
	public static final String ERR_ACC_DAILY_REDEMPTION_IS_EXCEEDED = "ECS_3008";
	public static final String ERR_ACC_WEEKLY_REDEMPTION_IS_EXCEEDED = "ECS_3009";
	public static final String ERR_ACC_MONTHLY_REDEMPTION_IS_EXCEEDED = "ECS_3010";
	public static final String ERR_TOTAL_BUDGET_IS_EXCEEDED = "ECS_3011";
	public static final String ERR_OFFER_CODE_IS_NOT_EXISTED = "ECS_3012";
	public static final String ERR_REQUEST_DATA_IS_INVALID= "ECS_3013";
	public static final String ERR_HUB_CODE_IS_NOT_APPLIED = "ECS_3014";
	public static final String ERR_PARTNER_IS_NOT_APPLIED = "ECS_3015";
	
	public static final String ERR_OFFER_CODE_EXISTED = "ECS_3100";
	public static final String ERR_OFFER_IS_ACTIVATED = "ECS_3101";
	public static final String ERR_OFFER_NOT_FOUND = "ECS_3102";
	
	public static final String ERR_LOCKER_MONITOR_PROFILE_NOT_FOUND = "ECS_3103";
	
	//SpeedLink Order Status
	public static final String SPEEDLINK_STATUS_PROCESSING = "Processing";
	public static final String SPEEDLINK_STATUS_PICKEDUP = "Picked Up";
	public static final String SPEEDLINK_STATUS_RESCHEDULE = "Reschedule";
	public static final String SPEEDLINK_STATUS_CANCELED = "Canceled";
	public static final String SPEEDLINK_STATUS_DELAYED = "Delayed";
	public static final String SPEEDLINK_STATUS_ON_DELIVERY = "On Delivery";
	public static final String SPEEDLINK_STATUS_DELIVERED = "Delivered";
	public static final Integer SPEEDLINK_CREATE_ORDER_SUCCESS = 1;
	public static final String SPEEDLINK_PAYMENT_CASH = "1";
	public static final String SPEEDLINK_PAYMENT_BANKTRANSFER = "2";
	public static final String SPEEDLINK_PAYMENT_NETOFF = "3";
	public static final String SPEEDLINK_PAYER_SHIPPER = "1";
	public static final String SPEEDLINK_PAYER_RECEIVER = "2";
	public static final String SPEEDLINK_PAYER_3RDPARTY = "3";
	public static final String SPEEDLINK_SERVICE_CODE_COD = "EE1";
	public static final String SPEEDLINK_SERVICE_CODE_NO_COD = "EE2";
	public static final int SPEEDLINK_SMALL_SIZED_WEIGHT = 1;
	public static final int SPEEDLINK_MEDIUM_SIZED_WEIGHT = 4;
	public static final int SPEEDLINK_LARGE_SIZED_WEIGHT = 11;
	
	//GHTK Order Status
	public static final String DELIVERY_SAVING_STATUS_PROCESSING = "1"; 
	public static final String DELIVERY_SAVING_STATUS_ACCEPTED = "2";
	public static final String DELIVERY_SAVING_STATUS_PICKEDUP = "3";
	public static final String DELIVERY_SAVING_STATUS_ON_DELIVERY = "4";
	public static final String DELIVERY_SAVING_STATUS_DELIVERED = "5";
	public static final String DELIVERY_SAVING_STATUS_DELIVERED_COMPLETED = "6";
	//Partner
	public static final String SPEEDLINK_PARTNER = "SpeedLink";
	public static final String GHTK_PARTNER = "Giao Hàng Tiết Kiệm";
	public static final String VIETSTAR_PARTNER = "VietStar";
	
	//Marketing
	public static final String MARKETING_FCM_TOPIC = "ilogic";
	public static final String ERR_MARKETING_NOT_APPLICABLE = "ECS_4001";
	
	//Partner Trigger Status Result
	public static final String PARTNER_STATUS_TRIGGER_SUCCESS = "SUCCESS";
	public static final String PARTNER_STATUS_NOT_TRIGGER = "NOT_TRIGGER";
	public static final String PARTNER_STATUS_TRIGGER_ERROR = "TRIGGER_ERROR";
	public static final String PARTNER_STATUS_RESOURCE_EXCEPTION = "RESOURCE_EXCEPTION";
	public static final String PARTNER_STATUS_UNKNOWN_EXCEPTION = "UNKNOWN_EXCEPTION";
	public static final String PARTNER_STATUS_CLIENT_ERROR_EXCEPTION = "CLIENT_ERROR_EXCEPTION";
	
	//Partner Trigger Keys
	public static final String PARTNER_API_SECURE_CODE = "SECURE_CODE";
	public static final String PARTNER_API_OTP = "OTP";
	public static final String PARTNER_API_PHONE_NUMBER = "PHONE_NUMBER";
	public static final String PARTNER_API_OFFLINE_SECURE_CODE = "OFFLINE_SECURE_CODE";
	
	public static final String PARTNER_API_DATAKEY_TYPE_ALL = "ALL";
	
	public static final String PARTNER_API_DATAKEY_ORDER = "ORDER";
	public static final String PARTNER_API_DATAKEY_HUB = "HUB";
	public static final String PARTNER_API_DATAKEY_BOX = "BOX";
	public static final String PARTNER_API_DATAKEY_DROPOFF = "DROPOFF";
	public static final String PARTNER_API_DATAKEY_PICKUP = "PICKUP";
	public static final String PARTNER_API_DATAKEY_CONSIGNEE_INFO = "CONSIGNEE_INFO";
	
	public static final String PARTNER_ALL_HUB = "ALL_HUB";
	
	public static final String PARTNER_COLLECT_OVERDUE_TYPE_ALL_HUB = "ALL_HUB";
	
	public static final String PARTNER_VNPOST_EXTRA_PARAM_MABC = "mabc";
	
	public static Boolean SCHEDULING_BOOKING_SERVICE = true;
	public static Boolean SCHEDULING_LOCKER_SERVICE = true;
	public static Boolean SCHEDULING_PARTNER_SERVICE = true;
	public static Boolean SCHEDULING_EXTERNAL_BOX_BOOKING_SERVICE = true;
	
	
	
	
}
