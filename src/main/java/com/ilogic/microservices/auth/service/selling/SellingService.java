package com.ilogic.microservices.auth.service.selling;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.google.gson.Gson;
import com.ilogic.microservices.auth.model.Box;
import com.ilogic.microservices.auth.model.BoxGoodsStatus;
import com.ilogic.microservices.auth.model.Contact;
import com.ilogic.microservices.auth.model.Hub;
import com.ilogic.microservices.auth.model.payment.PaymentMethod;
import com.ilogic.microservices.auth.model.route.Location;
import com.ilogic.microservices.auth.model.selling.BoxSelling;
import com.ilogic.microservices.auth.model.selling.BoxSellingWrapper;
import com.ilogic.microservices.auth.model.selling.Category;
import com.ilogic.microservices.auth.model.selling.ContactWrapper;
import com.ilogic.microservices.auth.model.selling.DropOffTokenWrapper;
import com.ilogic.microservices.auth.model.selling.HubSelling;
import com.ilogic.microservices.auth.model.selling.HubSellingWrapper;
import com.ilogic.microservices.auth.model.selling.OrderDetailWrapper;
import com.ilogic.microservices.auth.model.selling.PickupInfoWrapper;
import com.ilogic.microservices.auth.model.selling.PickupTokenWrapper;
import com.ilogic.microservices.auth.model.selling.Product;
import com.ilogic.microservices.auth.model.selling.ProductWrapper;
import com.ilogic.microservices.auth.model.selling.ProductsWrapper;
import com.ilogic.microservices.auth.model.selling.SellingBoxToken;
import com.ilogic.microservices.auth.model.selling.SellingBoxTokenStatus;
import com.ilogic.microservices.auth.model.selling.SellingOrder;
import com.ilogic.microservices.auth.model.selling.SellingOrderDetail;
import com.ilogic.microservices.auth.model.selling.SellingOrderStatus;
import com.ilogic.microservices.auth.model.selling.SellingOrderWrapper;
import com.ilogic.microservices.auth.model.selling.TokenInfoWrapper;
import com.ilogic.microservices.auth.model.wrapper.BoxWrapper;
import com.ilogic.microservices.auth.model.wrapper.OrderBoxWrapper;
import com.ilogic.microservices.auth.repo.BoxRepo;
import com.ilogic.microservices.auth.repo.HubRepo;
import com.ilogic.microservices.auth.repo.order.PaymentMethodRepo;
import com.ilogic.microservices.auth.repo.selling.BoxSellingRepo;
import com.ilogic.microservices.auth.repo.selling.CategoryRepo;
import com.ilogic.microservices.auth.repo.selling.HubSellingRepo;
import com.ilogic.microservices.auth.repo.selling.ProductRepo;
import com.ilogic.microservices.auth.repo.selling.SellingBoxTokenRepo;
import com.ilogic.microservices.auth.repo.selling.SellingOrderDetailRepo;
import com.ilogic.microservices.auth.repo.selling.SellingOrderRepo;
import com.ilogic.microservices.auth.service.AccountService;
import com.ilogic.microservices.auth.service.ContactService;
import com.ilogic.microservices.auth.service.KeyService;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.util.AuthConstant;
import com.ilogic.microservices.auth.util.DateUtil;
import com.ilogic.microservices.auth.util.RestUtil;
import com.ilogic.microservices.auth.util.SecurityUtil;
import com.ilogic.microservices.model.order.OrderType;
import com.ilogic.microservices.model.trans.wrapper.PaymentOrderWrapper;

@Service
public class SellingService {
	
	private static Logger logger = LoggerFactory.getLogger(SellingService.class);
	
	@PersistenceContext
	private EntityManager em;

	@Value("${boxselling.buying.limit}")
	protected Integer buyLimit;
	
	@Value("${boxselling.buying.message}")
	protected String buyMessage;
	
	@Value("${boxselling.buying.otp}")
	protected Boolean sendOtp;
	
	@Autowired
	private CategoryRepo categoryRepo;

	@Autowired
	private ProductRepo productRepo;

	@Autowired
	private SellingOrderRepo sellingOrderRepo;
	
	@Autowired
	private SellingBoxTokenRepo sellingBoxTokenRepo;

	@Autowired
	private SellingOrderDetailRepo sellingOrderDetailRepo;

	@Autowired
	private HubSellingRepo hubSellingRepo;
	
	@Autowired
	private BoxSellingRepo boxSellingRepo;
	
	@Autowired
	private AccountService accountService;
	
	@Autowired
	private HubRepo hubRepo;
	
	@Autowired 
	private BoxRepo boxRepo;
	
	@Autowired 
	private KeyService keyService;
	
	@Autowired
	private PaymentMethodRepo paymentMethodRepo;
	
	@Autowired
	private ContactService contactService;
	
	@Autowired
	private Gson gs;
	
	@Autowired
	private RestUtil restUtil;
	
	public List<HubSellingWrapper> getActiveHubSellings() {
		List<HubSellingWrapper> ret = new ArrayList<HubSellingWrapper>();
		try {
			List<HubSelling> activeHubs = this.hubSellingRepo.getActiveHubs();
			for(HubSelling hubSelling : activeHubs) {
				String hubCode = hubSelling.getHubCode();
				Hub hub = hubRepo.findHubByHubCode(hubCode);
				if(hub != null) {
					HubSellingWrapper hubSellingWrapper = this.convertToHubSellingWrapper(hubSelling, hub);
					ret.add(hubSellingWrapper);
				} else {
					logger.error("POS:: WARN:: getActiveHubSellings:: not found hubCode {}", hubCode);
				}
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: getActiveHubSellings:: error {}", ex.getMessage());
		}
		logger.info("getActiveHubSellings:: ret size {}", ret.size());
		return ret;
	}
	
	public Category addCategory(Category category) {
		return this.categoryRepo.save(category);
	}
	
	public List<Category> getAllCategories() {
		return this.categoryRepo.findAll();
	}
	
	public boolean addProducts(Long categoryId, List<Product> products) {
		boolean result = false;
		try {
			Category category = this.getCategoryById(categoryId);
			if(category != null) {
				List<Product> currentProducts = category.getProducts();
				for(Product product : products) {
					product.setCategory(category);
					currentProducts.add(product);
				}
				this.categoryRepo.save(category);
				result = true;
			} else {
				logger.warn("POS:: WARN:: addProducts:: not found category with id {}", categoryId);
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: addProducts:: error {}", ex.getMessage());
		}
		logger.info("addProducts:: categoryId {} - result {}", categoryId, result);
		return result;
	}
	
	public HubSelling addHubSelling(HubSelling hubSelling) {
		return this.hubSellingRepo.save(hubSelling);
	}
	
	public List<HubSelling> getAllHubSellings() {
		return this.hubSellingRepo.findAll();
	}
	
	public HubSelling addOrUpdateBoxSellings(String hubCode, List<BoxSellingWrapper> boxSellingWrappers) {
		HubSelling hubSelling = this.hubSellingRepo.findByHubCode(hubCode);
		try {
			if(hubSelling != null) {
				List<BoxSelling> boxSellings = hubSelling.getBoxSellings();
				Map<Long, BoxSelling> boxSellingsMap = new HashMap<Long, BoxSelling>();
				for(BoxSelling boxSelling: boxSellings) {
					Long boxId = boxSelling.getBoxId();
					boxSellingsMap.put(boxId, boxSelling);
				}
				
				for(BoxSellingWrapper boxSellingWrapper : boxSellingWrappers) {
					String boxCode = boxSellingWrapper.getBoxCode();
					List<Box> boxes = this.boxRepo.findBoxByHubCodeAndBoxCode(hubCode, boxCode);
					Long boxId = null;
					if(boxes != null && !boxes.isEmpty()) {
						Box box = boxes.get(0);
						boxId = box.getId();
					}
					
					if(boxId != null) {
						Long productId = boxSellingWrapper.getProductId();
						BoxGoodsStatus boxGoodsStatus = boxSellingWrapper.getBoxGoodsStatus();
						Boolean isActive = boxSellingWrapper.getIsActive();
						
						BoxSelling boxSelling = boxSellingsMap.get(boxId);
						if(boxSelling == null) {
							boxSelling = new BoxSelling();
							boxSellings.add(boxSelling);
							boxSelling.setHubSelling(hubSelling);
						}
						
						boxSelling.setBoxId(boxId);
						
						if(productId != null) {
							boxSelling.setProductId(productId);
						}
						if(boxGoodsStatus != null) {
							boxSelling.setBoxGoodsStatus(boxGoodsStatus);
						}
						if(isActive != null) {
							boxSelling.setIsActive(isActive);
						}
					}
				}
				hubSelling = this.hubSellingRepo.save(hubSelling);
			} else {
				logger.warn("POS:: WARN:: addOrUpdateBoxSellings:: not found hubSelling with hubCode {}", hubCode);
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: addOrUpdateBoxSellings:: error {}", ex.getMessage());
		}
		return this.hubSellingRepo.findByHubCode(hubCode);
	}
	
	public boolean addBoxSellings(String hubCode, List<BoxSelling> boxSellings) {
		boolean result = false;
		try {
			HubSelling hubSelling = this.hubSellingRepo.findByHubCode(hubCode);
			if(hubSelling != null) {
				List<BoxSelling> currentBoxSellings = hubSelling.getBoxSellings();
				for(BoxSelling boxSelling : boxSellings) {
					boxSelling.setHubSelling(hubSelling);
					currentBoxSellings.add(boxSelling);
				}
				this.hubSellingRepo.save(hubSelling);
				result = true;
			} else {
				logger.warn("POS:: WARN:: addBoxSellings:: not found hubSelling with hubCode {}", hubCode);
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: addBoxSellings:: error {}", ex.getMessage());
		}
		logger.info("addBoxSellings:: hubCode {} - result {}", hubCode, result);
		return result;
	}
	
	public Category getCategoryById(Long id) {
		return this.categoryRepo.findOne(id);
	}
	
	public Product getProductById(Long id) {
		return this.productRepo.findOne(id);
	}

	public HubSelling getHubSellingById(Long id) {
		return this.hubSellingRepo.findOne(id);
	}
	
	public SellingOrder getSellingOrderById(Long id) {
		return this.sellingOrderRepo.findOne(id);
	}
	
	public BoxSelling getBoxSellingById(Long id) {
		return this.boxSellingRepo.findOne(id);
	}
	
	public boolean removeBoxSelling(Long boxId) {
		boolean result = false;
		try {
			BoxSelling boxSelling = this.boxSellingRepo.findByBoxId(boxId);
			this.boxSellingRepo.delete(boxSelling);
			result = true;
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: removeBoxSelling:: error {}", ex.getMessage());
		}
		logger.info("removeBoxSelling:: boxId {} - result {}", boxId, result);
		return result;
	}
	
	public boolean updateCategory(Long id, Category category) {
		return this.updateCategory(category.getId(), category.getName(), category.getDescription());
	}
	
	public boolean updateCategory(Long id, String name, String description) {
		boolean result = false;
		try {
			Category category = this.getCategoryById(id);
			if(category != null) {
				if(name != null && !name.isEmpty()) {
					category.setName(name);
				}
				if(description != null && !description.isEmpty()) {
					category.setDescription(description);
				}
				result = true;
			} else {
				logger.warn("POS:: WARN:: updateCategory:: not found category with id {}", id);
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: updateCategory:: error {}", ex.getMessage());
		}
		logger.info("updateCategory:: id {} - name {} - description {} - result {}", 
				id, name, description, result);
		return result;
	}
	
	public boolean updateProduct(Long id, Product product, Long categoryId) {
		return this.updateProduct(id, product.getName(), product.getPrice(), product.getDiscountedPrice(), 
				product.getDiscount(), product.getDescription(), product.getImages(), product.getIsActive(),
				categoryId);
	}
	
	public boolean updateProduct(Long id, String name, Long price, Long discountedPrice, String discount,
			String description, List<String> images, Boolean isActive, Long categoryId) {
		boolean result = false;
		try {
			Product product = this.getProductById(id);
			if(product != null) {
				if(name != null && !name.isEmpty()) {
					product.setName(name);
				}
				if(price != null) {
					product.setPrice(price);
				}
				if(discountedPrice != null) {
					product.setDiscountedPrice(discountedPrice);
				}
				if(discount != null) {
					product.setDiscount(discount);
				}
				if(description != null && !description.isEmpty()) {
					product.setDescription(description);
				}
				if(images != null) {
					product.setImages(images);
				}
				if(isActive != null) {
					product.setIsActive(isActive);
				}
				if(categoryId != null) {
					Category category = this.getCategoryById(categoryId);
					if(category != null) {
						product.setCategory(category);
					} else {
						logger.warn("POS:: WARN:: updateProduct:: not found catagory {}", category);
					}
				}
				this.productRepo.save(product);
				result = true;
			} else {
				logger.warn("POS:: WARN:: updateProduct:: not found product with id {}", id);
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: updateProduct:: error {}", ex.getMessage());
		}
		logger.info("updateProduct:: id {} - name {} - price {} - description {} - images {} - isActive {} - categoryId {} - result {}", 
				id, name,  price, description, gs.toJson(images), isActive, categoryId, result);
		return result;
	}
	
	public boolean updateHubSelling(Long id, HubSelling hubSelling) {
		return this.updateHubSelling(id, hubSelling.getHubCode(), hubSelling.getIsActive());
	}
	
	public boolean updateHubSelling(Long id, String hubCode, Boolean isActive) {
		boolean result = false;
		try {
			HubSelling hubSelling = this.getHubSellingById(id);
			if(hubSelling != null) {
				if(hubCode != null) {
					hubSelling.setHubCode(hubCode);
				}
				if(isActive != null) {
					hubSelling.setIsActive(isActive);
				}
				this.hubSellingRepo.save(hubSelling);
				result = true;
			} else {
				logger.warn("POS:: WARN:: updateHubSelling:: not found hubSelling with id {}", id);
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: updateHubSelling:: error {}", ex.getMessage());
		}
		logger.info("updateHubSelling:: id {} - hubCode {} - isActive {} - result {}", 
				id, hubCode, isActive, result);
		return result;
	}
	
	public boolean updateBoxSelling(Long id, BoxSelling boxSelling) {
		return this.updateBoxSelling(id, boxSelling.getBoxId(),
				boxSelling.getProductId(), boxSelling.getBoxGoodsStatus(), boxSelling.getIsActive());
	}
	
	public boolean updateBoxSelling(Long id, Long boxId, Long productId, BoxGoodsStatus boxGoodsStatus, Boolean isActive) {
		boolean result = false;
		try {
			BoxSelling boxSelling = this.getBoxSellingById(id);
			if(boxSelling != null) {
				if(boxId != null) {
					boxSelling.setBoxId(boxId);
				}
				if(productId != null) {
					boxSelling.setProductId(productId);
				}
				if(boxGoodsStatus != null) {
					boxSelling.setBoxGoodsStatus(boxGoodsStatus);
				}
				if(isActive != null) {
					boxSelling.setIsActive(isActive);
				}
				this.boxSellingRepo.save(boxSelling);
				result = true;
			} else {
				logger.warn("POS:: WARN:: updateBoxSelling:: not found boxSelling with boxId {}", boxId);
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: updateBoxSelling:: error {}", ex.getMessage());
		}
		logger.info("updateBoxSelling:: boxId {} - productId {} - boxGoodsStatus {} - isActive {} - result {}",
				boxId, productId, boxGoodsStatus, isActive, result);
		return result;
	}
	
//	public ProductsWrapper getActiveProducts(String code) {
//		ProductsWrapper ret = new ProductsWrapper();
//		logger.info("getActiveProducts:: hubCode {}", code);
//
//		List<ProductWrapper> products = new ArrayList<ProductWrapper>();
//		ret.setProducts(products);
//
//		List<BoxSelling> boxSellings = this.boxSellingRepo.getActiveBoxSelling(BoxGoodsStatus.NOTHING);
//		logger.info("getActiveProducts:: boxSellings.size {}", boxSellings.size());
//
//		// productId:hubCode
//		Map<Long, List<String>> productHubsMap = new HashMap<Long, List<String>>();
//		Map<Long, Product> productsMap = new HashMap<Long, Product>();
//
//		for (BoxSelling boxSelling : boxSellings) {
//
//			HubSelling hubSelling = boxSelling.getHubSelling();
//
//			String hubCode = hubSelling.getHubCode();
//
//			Long productId = boxSelling.getProductId();
//
//			List<String> hubCodes = productHubsMap.get(productId);
//			if (hubCodes == null) {
//				hubCodes = new ArrayList<String>();
//				productHubsMap.put(productId, hubCodes);
//			}
//
//			if (!hubCodes.contains(hubCode)) {
//				hubCodes.add(hubCode);
//			}
//
//			Product product = productsMap.get(productId);
//			if (product == null) {
//				product = this.getProductById(productId);
//			}
//
//			if (product != null) {
//				productsMap.put(productId, product);
//				products.add(this.convertToProductWrapper(product));
//			}
//		}
//		logger.info("getActiveProducts:: ret {}", this.gs.toJson(ret));
//		return ret;
//	}

	public ProductsWrapper getActiveProducts(String hubCode) {
		ProductsWrapper ret = new ProductsWrapper();
		List<ProductWrapper> products = new ArrayList<ProductWrapper>();
		ret.setProducts(products);

		try {
			Map<Long, Product> productsMap = new HashMap<Long, Product>();
			
			HubSelling hubSelling = this.hubSellingRepo.findByHubCode(hubCode);
			if(hubSelling != null) {
				List<BoxSelling> boxSellings = hubSelling.getBoxSellings();
				for(BoxSelling boxSelling : boxSellings) {
					Long boxSellingId = boxSelling.getId();
					Long productId = boxSelling.getProductId();
					BoxGoodsStatus boxStatus = boxSelling.getBoxGoodsStatus();
					logger.info("getActiveProducts:: productId {} - boxStatus {}", productId, boxStatus);
					if(productId != null && boxStatus == BoxGoodsStatus.SOMETHING) {
						if(productsMap.containsKey(productId)) {
							continue;
						}
						Product product = this.getProductById(productId);
						productsMap.put(productId, product);
						
						if(product != null && product.getIsActive() != null && product.getIsActive()) {
							ProductWrapper productWrapper = this.convertToProductWrapper(product);
							productWrapper.setBoxSellingId(boxSellingId);
							products.add(productWrapper);
						} else {
							logger.info("getActiveProducts:: skip product - productId {}", productId);
						}
					} else {
						logger.info("getActiveProducts:: skip box - boxSellingId {}", boxSellingId);
					}
				}
			}
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: getActiveProducts:: err {}", ex.getMessage());
		}
		logger.info("getActiveProducts:: ret {}", this.gs.toJson(ret));
		return ret;
	}
	
	private SellingOrderDetail convertToSellingOrderDetail(Product product) {
		SellingOrderDetail ret = new SellingOrderDetail();
		ret.setProductId(product.getId());
		ret.setProductName(product.getName());
		ret.setProductPrice(product.getPrice());
		ret.setProductDiscountedPrice(product.getDiscountedPrice());
		ret.setProductDiscount(product.getDiscount());
		ret.setProductDescription(product.getDescription());
		List<String> images = product.getImages();
		List<String> clonedImages = new ArrayList<String>();
		for(String image : images) {
			clonedImages.add(image);
		}
		ret.setProductImages(clonedImages);
		return ret;
	}
	
	public ProductWrapper convertToProductWrapper(Product product) {
		ProductWrapper ret = new ProductWrapper();
		ret.setId(product.getId());
		ret.setName(product.getName());
		ret.setPrice(product.getPrice());
		ret.setDiscountedPrice(product.getDiscountedPrice());
		ret.setDiscount(product.getDiscount());
		ret.setDescription(product.getDescription());
		ret.setImages(product.getImages());
		return ret;
	}
	
	private ProductWrapper convertToProductWrapper(SellingOrderDetail sellingOrderDetail) {
		ProductWrapper ret = new ProductWrapper();
		ret.setId(sellingOrderDetail.getId());
		ret.setName(sellingOrderDetail.getProductName());
		ret.setPrice(sellingOrderDetail.getProductPrice());
		ret.setDiscountedPrice(sellingOrderDetail.getProductDiscountedPrice());
		ret.setDiscount(sellingOrderDetail.getProductDiscount());
		ret.setDescription(sellingOrderDetail.getProductDescription());
		ret.setImages(sellingOrderDetail.getProductImages());
		return ret;
	}
	
	public List<SellingOrder> getAllSellingOrders() {
		return this.sellingOrderRepo.findAll();
	}
	
	public boolean checkBuyingLimit(String createdBy) throws OrderException {
		logger.info("POS:: INFO:: checkBuyingLimit:: createdBy {} - limited {}", createdBy, buyLimit);
		int limited = 10;
		if(buyLimit != null) {
			limited = buyLimit;
		}
		List<SellingOrderWrapper> createdOrders = this.filterOrders(null, null, createdBy, null, null, 0, 50);
		if(createdOrders != null && createdOrders.size() >= limited) {
			logger.warn("POS:: WARN:: submitSellingOrder:: exceed buying limit - createdBy {} - limited {}", createdBy, limited);
			throw new OrderException(AuthConstant.ERR_POS_EXCEED_BUYING_LIMIT);
		}
		return true;
	}
	
	
	public BoxSelling findAvailableBoxSelling(BoxSelling boxSelling) throws OrderException {
		Long boxSellingId = boxSelling.getId();
		Long productId = boxSelling.getProductId();
		HubSelling hubSelling = boxSelling.getHubSelling();
		String hubCode = hubSelling.getHubCode();
		
		logger.info("POS:: findAvailableBoxSelling:: hubCode {} - boxSellingId {} - productId {}", 
				hubCode, boxSellingId, productId);
		
		BoxSelling ret = null;
		List<BoxSelling> boxSellings = hubSelling.getBoxSellings();
		if(boxSellings != null && !boxSellings.isEmpty()) {
			for(BoxSelling bSelling : boxSellings) {
				if(bSelling.getIsActive() 
						&& bSelling.getBoxGoodsStatus() == BoxGoodsStatus.SOMETHING
						&& bSelling.getProductId().longValue() == productId.longValue()) {
					ret = bSelling;
					break;
				}
			}
		}
		if(ret != null) {
			logger.info("POS:: findAvailableBoxSelling:: result:: hubCode {} - productId {} - boxId {}", 
					hubCode, productId, ret.getBoxId());
		} else {
			logger.warn("POS:: findAvailableBoxSelling:: not found available box - hubCode {} - productId {}", 
					hubCode, productId);
		}
		return ret;
	}
	
	public OrderDetailWrapper submitSellingOrder(Long totalFee, Long paymentMethodId, String paymentTransId, 
			Long boxSellingId, 
			String consigneeName, String consigneePhone, String consigneeEmail,
			Boolean checkPayment) throws OrderException {
		logger.info("submitSellingOrder:: totalFee {} - paymentMethodId {} - paymentTransId {} - boxSellingId {} - consigneeName {} - consigneePhone {} - consigneeEmail {}", 
				totalFee, paymentMethodId, paymentTransId, boxSellingId, consigneeName, consigneePhone, consigneeEmail);
		
		BoxSelling boxSelling = this.getBoxSellingById(boxSellingId);
		if(boxSelling == null || boxSelling.getIsActive() == null || !boxSelling.getIsActive()) {
			logger.warn("POS:: WARN:: submitSellingOrder:: not found boxSelling - boxSellingId {}", boxSellingId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		// in case we let user create order first
		// after driver drop off parcel, we will manually send OTP to customer
		SellingOrderStatus orderStatus = SellingOrderStatus.WAITING_FOR_COLLECTION;
		BoxGoodsStatus boxGoodsStatus = boxSelling.getBoxGoodsStatus();
		if(boxGoodsStatus != BoxGoodsStatus.SOMETHING) {
			BoxSelling availableBox = this.findAvailableBoxSelling(boxSelling);
			// trying to find another available box
			if(availableBox != null) {
				logger.warn("POS:: WARN:: replace BoxSelling id {} - BoxSelling id {}");
				boxSelling = availableBox;
				boxSellingId = boxSelling.getId();
			} else {
				logger.warn("POS:: WARN:: submitSellingOrder:: boxStatus must be {} - boxGoodStatus {}", 
						BoxGoodsStatus.SOMETHING, boxGoodsStatus);
				// this order will be manually assigned later, after ilogic's driver dropped off parcel into box
				// so we won't throw exception anymore
//				throw new OrderException(AuthConstant.ERR_POS_INVALID_BOX_GOODS_STATUS);
				orderStatus = SellingOrderStatus.WAITING_FOR_DROP_OFF;
			}
		}
		
		
		HubSelling hubSelling = boxSelling.getHubSelling();
		if(hubSelling == null || hubSelling.getIsActive() == null || !hubSelling.getIsActive()) {
			logger.warn("POS:: WARN:: submitSellingOrder:: not found hubSelling");
			throw new OrderException(AuthConstant.ERR_POS_HUB_NOTFOUND);
		}
		
		PaymentMethod paymentMethod = this.paymentMethodRepo.findOne(paymentMethodId);
		if (paymentMethod == null) {
			logger.warn("POS:: WARN:: submitSellingOrder:: invalid payment method:: paymentMethodId {}", paymentMethodId);
			throw new OrderException(AuthConstant.ERR_PAYMENT_INVALID);
		}
		
		// used for testing
//		if ((paymentTransId == null) && (totalFee == null || totalFee.longValue() == 0)) {
//			logger.info("Generate manual transaction - total fee {}", totalFee);
//			paymentTransId = restUtil.generateManualTransaction().toString();
//		}
		
		if(!checkPayment) {
			boolean isPaymentValid = this.validatePaymentTransaction(paymentTransId, totalFee);
			if(!isPaymentValid) {
				logger.error("POS:: WARN:: submitSellingOrder:: payment is invalid - paymentTransId {} - totalFee {}", 
						paymentTransId, totalFee);
				throw new OrderException(AuthConstant.ERR_POS_INVALID_PAYMENT_TRANS_ID);
			}
		}
		
		Contact receiverInfo = null;
		String createdBy = null;
		boolean isAnonymousUser = SecurityUtil.isAnonymousUser();
		if(isAnonymousUser) {
			// anonymousUser
			if(consigneePhone == null) {
				logger.warn("POS:: WARN:: submitSellingOrder:: invalid receiver info");
				throw new OrderException(AuthConstant.ERR_POS_INVALID_RECEIVER_INFO);
			}
			if(consigneeName == null || consigneeName.isEmpty()) {
				consigneeName = consigneePhone;
			}
			// in case anonymous user --> createdBy must be consigneePhone
			createdBy = consigneePhone;
			receiverInfo = this.contactService.saveContact(consigneeName, consigneePhone);
		} else {
			String userName = SecurityUtil.getCurrentUserName();
			if(consigneePhone == null) {
				consigneePhone = userName;
			}
			if(consigneeName == null || consigneeName.isEmpty()) {
				consigneeName = consigneePhone;
			}
			// in case authenticated user --> createdBy will be username
			createdBy = userName;
			receiverInfo = this.contactService.saveContact(consigneeName, consigneePhone);
		}
		
		// check createdBy
		this.checkBuyingLimit(createdBy);
		
		// will remove later
//		Account account = this.accountService.retrieveAccountByUsername(username);
//		if(AuthConstant.ILOGIC_SYSTEM.equals(username) || account == null) {
//			logger.warn("POS:: WARN:: submitSellingOrder:: account is invalid - username {}", username);
//			throw new OrderException(AuthConstant.ERR_POS_INVALID_ACCOUNT);
//		}
		
		Long productId = boxSelling.getProductId();
		Product product = this.productRepo.findOne(productId);
		if(product == null || product.getIsActive() == null || !product.getIsActive()) {
			logger.warn("POS:: WARN:: submitSellingOrder:: not found product - id {}", productId);
			throw new OrderException(AuthConstant.ERR_POS_PRODUCT_NOTFOUND);
		}
		
		SellingOrder sellingOrder = new SellingOrder();
		
		SellingOrderDetail sellingOrderDetail = this.convertToSellingOrderDetail(product);
		sellingOrderDetail.setSellingOrder(sellingOrder);
		sellingOrder.getSellingOrderDetails().add(sellingOrderDetail);

		sellingOrder.setTotalFee(totalFee);
		sellingOrder.setPaymentType(paymentMethod.getType());
		List<String> paymentIds = new ArrayList<String>();
		paymentIds.add(paymentTransId);
		sellingOrder.setPaymentIds(paymentIds);
		sellingOrder.setCreatedBy(createdBy);
		sellingOrder.setReceiverInfo(receiverInfo);
		sellingOrder.setCreated(new Date());
		sellingOrder.setBoxSellingId(boxSellingId);
		
		sellingOrder.setOrderType(OrderType.POS);
		sellingOrder.setOrderStatus(orderStatus);
		
		sellingOrder = this.sellingOrderRepo.save(sellingOrder);
		
		// update box to REVERSED
		boxSelling.setBoxGoodsStatus(BoxGoodsStatus.RESERVED);
		this.boxSellingRepo.save(boxSelling);
	
		sellingOrder = this.generateOrderCode(sellingOrder);

		if(orderStatus == SellingOrderStatus.WAITING_FOR_COLLECTION) {
			this.generatePickupToken(sellingOrder, consigneePhone);
			this.sendPickupToken(sellingOrder.getId());
		}
		
		OrderDetailWrapper ret = this.orderDetail(sellingOrder.getId());
		
		// send pickup token to anonymous user
		if(isAnonymousUser && orderStatus == SellingOrderStatus.WAITING_FOR_COLLECTION) {
			PickupTokenWrapper pickupToken = this.tokenInfo(sellingOrder, false).getPickup();
			ret.setPickupToken(pickupToken);
		}
		
		logger.info("submitSellingOrder:: ret {} ", this.gs.toJson(ret));
		return ret;
	}
	
	public OrderDetailWrapper orderDetail(Long sellingOrderId) throws OrderException {
		OrderDetailWrapper ret = null;
		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
		
		if(sellingOrder == null) {
			throw new OrderException(AuthConstant.ERR_POS_ORDER_NOT_FOUND);
		}
		
		ret = new OrderDetailWrapper();
		ret.setId(sellingOrderId);
		ret.setOrderCode(sellingOrder.getOrderCode());
		ret.setTotalFee(sellingOrder.getTotalFee());
		ret.setStatus(sellingOrder.getOrderStatus());
		ret.setCreated(sellingOrder.getCreated());
		
		List<ProductWrapper> products = new ArrayList<ProductWrapper>();
		ret.setProducts(products);
		
		List<SellingOrderDetail> details = sellingOrder.getSellingOrderDetails();
		for(SellingOrderDetail detail : details) {
			products.add(this.convertToProductWrapper(detail));
		}
		
		ret.setPickupInfo(this.pickupInfo(sellingOrder));
		
		SellingOrderStatus orderStatus = sellingOrder.getOrderStatus();
		if(!SecurityUtil.isAnonymousUser() 
				&& orderStatus == SellingOrderStatus.WAITING_FOR_COLLECTION) {
			PickupTokenWrapper pickupToken = this.pickupToken(sellingOrderId);
			ret.setPickupToken(pickupToken);
		}
		
		logger.info("orderDetail:: sellingOrderId {} - ret {} ", sellingOrderId, this.gs.toJson(ret));
		return ret;
	}
	
	
	public SellingOrderWrapper operationSellingOrder(Long sellingOrderId) throws OrderException {
		SellingOrderWrapper ret = null;
		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
		
		ret = this.convertToSellingOrderWrapper(sellingOrder);
		
		SellingBoxToken sellingBoxToken = this.sellingBoxTokenRepo.findBySellingOrderId(sellingOrderId);
		if(sellingBoxToken != null) {
			PickupTokenWrapper pickupToken = this.convertToPickupToken(sellingBoxToken);
			DropOffTokenWrapper dropOffToken = this.convertToDropOffToken(sellingBoxToken);
			
			ret.setPickupToken(pickupToken);
			ret.setDropOffToken(dropOffToken);
		}
		logger.info("operationSellingOrder:: boxSellingId {} - ret {} ", 
				sellingOrderId, this.gs.toJson(ret));
		return ret;
	}
	
	public PickupInfoWrapper pickupInfo(SellingOrder sellingOrder) {
		PickupInfoWrapper pickupInfoWrapper = null;
		Long boxSellingId = sellingOrder.getBoxSellingId();
		if(boxSellingId != null) {
			BoxSelling boxSelling = this.getBoxSellingById(boxSellingId);
			if(boxSelling != null) {
				pickupInfoWrapper = this.pickupInfo(boxSelling);
			}
		}
		logger.info("pickupInfo:: boxSellingId {} - ret {} ", 
				boxSellingId, this.gs.toJson(pickupInfoWrapper));
		return pickupInfoWrapper;
	}
	
	public PickupInfoWrapper pickupInfo(BoxSelling boxSelling) {
		PickupInfoWrapper pickupInfoWrapper = new PickupInfoWrapper();
		Long boxId = boxSelling.getBoxId();
		
		// hub info
		String hubCode = boxSelling.getHubSelling().getHubCode();
		Hub hub = hubRepo.findHubByHubCode(hubCode);
		if(hub != null) {
			Location location = hub.getLocation();
			pickupInfoWrapper.setLocation(location);
		}
		pickupInfoWrapper.setHubCode(hubCode);
		
		// box info
		pickupInfoWrapper.setBoxId(boxId);
		String boxCode = null;
		Box box = this.boxRepo.findOne(boxId);
		if(box != null) {
			boxCode = box.getCode();
			pickupInfoWrapper.setBoxCode(boxCode);
		}
		return pickupInfoWrapper;
	}
	
	public PickupTokenWrapper pickupToken(Long id) throws OrderException {
		TokenInfoWrapper tokenInfoWrapper = this.tokenInfo(this.getSellingOrderById(id), true);
		return tokenInfoWrapper.getPickup();
	}
	
	public DropOffTokenWrapper dropOffToken(Long id) throws OrderException {
		TokenInfoWrapper tokenInfoWrapper = this.tokenInfo(this.getSellingOrderById(id), false);
		return tokenInfoWrapper.getDropOff();
	}
	
	private TokenInfoWrapper tokenInfo(SellingOrder sellingOrder, boolean checkOwner) throws OrderException {
		if(sellingOrder == null) {
			throw new OrderException(AuthConstant.ERR_POS_ORDER_NOT_FOUND);
		}
		
		Long sellingOrderId = sellingOrder.getId();
		TokenInfoWrapper ret = null;
		String username = SecurityUtil.getCurrentUserName();
		String createdBy = sellingOrder.getCreatedBy();
		if(checkOwner) {
			if(createdBy != null && !createdBy.equals(username)) {
				logger.info("POS:: WARN:: tokenInfo:: sellingOrderId {} - username {} - createdBy {}", 
						sellingOrderId, username, createdBy);
				throw new OrderException(AuthConstant.ERR_NOPERMISSION);
			}
		}
		
		SellingBoxToken sellingBoxToken = this.sellingBoxTokenRepo.findBySellingOrderId(sellingOrderId);
		if(sellingBoxToken == null) {
			logger.info("POS:: WARN:: tokenInfo:: not found sellingBoxToken - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_TOKEN_NOT_FOUND);
		}
		
		ret = new TokenInfoWrapper();
		ret.setPickup(this.convertToPickupToken(sellingBoxToken));
		ret.setDropOff(this.convertToDropOffToken(sellingBoxToken));
		
		logger.info("tokenInfo:: sellingOrderId {} - username {} - createdBy {} - ret {}", 
				sellingOrderId, username, createdBy, this.gs.toJson(ret));
		return ret;
	}
	
	public boolean completeOrder(Long sellingOrderId) throws OrderException {
		logger.info("completeOrder:: sellingOrderId {}", sellingOrderId);
		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
		if(sellingOrder == null) {
			logger.warn("POS:: WARN:: completeOrder:: not found sellingOrder - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_ORDER_NOT_FOUND);
		}
		
		Long boxSellingId = sellingOrder.getBoxSellingId();
		BoxSelling boxSelling = this.getBoxSellingById(boxSellingId);
		if(boxSelling == null) {
			logger.warn("POS:: WARN:: completeOrder:: not found boxSelling - boxSellingId {}", boxSellingId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		SellingBoxToken sellingBoxToken = this.sellingBoxTokenRepo.findBySellingOrderId(sellingOrderId);
		if(sellingBoxToken == null) {
			logger.warn("POS:: WARN:: completeOrder:: not found sellingBoxToken - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_TOKEN_NOT_FOUND);
		}
		
		SellingOrderStatus orderStatus = sellingOrder.getOrderStatus();
		if(orderStatus != SellingOrderStatus.WAITING_FOR_COLLECTION) {
			logger.warn("POS:: WARN:: completeOrder:: CANNOT complete order - orderStatus must be {} - sellingOrderId {} - orderStatus {}", 
					SellingOrderStatus.WAITING_FOR_COLLECTION, sellingOrderId, orderStatus);
			throw new OrderException(AuthConstant.ERR_POS_INVALID_ORDER_STATUS);
		}
		
		// change box status boxSelling
//		boxSelling.setProductId(null);
		boxSelling.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
		boxSelling.setDropOffToken(null);
		boxSelling.setDropOffTokenCreated(null);
		this.boxSellingRepo.save(boxSelling);
		
		// mark used box token
		// this will be changed to open box step
//		this.markUsedBoxToken(sellingBoxToken);
		
		// change status sellingOrder
		sellingOrder.setDelivered(new Date());
		sellingOrder.setOrderStatus(SellingOrderStatus.COMPLETED);
		this.sellingOrderRepo.save(sellingOrder);
		
		return true;
	}
	
	public boolean cancelOrder(Long sellingOrderId, String note) throws OrderException {
		logger.info("cancelOrder:: sellingOrderId {}", sellingOrderId);
		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
		if(sellingOrder == null) {
			logger.warn("POS:: WARN:: cancelOrder:: not found sellingOrder - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_ORDER_NOT_FOUND);
		}
		
		Long boxSellingId = sellingOrder.getBoxSellingId();
		BoxSelling boxSelling = this.getBoxSellingById(boxSellingId);
		if(boxSelling == null) {
			logger.warn("POS:: WARN:: cancelOrder:: not found boxSelling - boxSellingId {}", boxSellingId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		SellingBoxToken sellingBoxToken = this.sellingBoxTokenRepo.findBySellingOrderId(sellingOrderId);
		if(sellingBoxToken == null) {
			logger.warn("POS:: WARN:: cancelOrder:: not found sellingBoxToken - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_TOKEN_NOT_FOUND);
		}
		
		SellingOrderStatus orderStatus = sellingOrder.getOrderStatus();
		if(orderStatus == SellingOrderStatus.COMPLETED) {
			logger.warn("POS:: WARN:: cancelOrder:: CANNOT cancel order - orderStatus must not be {} - sellingOrderId {} - orderStatus {}", 
					SellingOrderStatus.COMPLETED, sellingOrderId, orderStatus);
			throw new OrderException(AuthConstant.ERR_POS_INVALID_ORDER_STATUS);
		}
		
		// change box status boxSelling
		this.markBoxSellingNothing(boxSelling);
		
		// mark used box token
		// this will be changed to open box step
		this.markNotUsedBoxToken(sellingBoxToken);
		
		// change status sellingOrder
		sellingOrder.setNote(note);
		sellingOrder.setDelivered(null);
		sellingOrder.setOrderStatus(SellingOrderStatus.CANCELED);
		this.sellingOrderRepo.save(sellingOrder);
		
		return true;
	}
	
	public OrderDetailWrapper autoAssignBox(Long sellingOrderId) throws OrderException {
		logger.info("autoAssignBox:: sellingOrderId {}", sellingOrderId);
		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
		if(sellingOrder == null) {
			logger.warn("POS:: WARN:: autoAssignBox:: not found sellingOrder - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_ORDER_NOT_FOUND);
		}
		
		Long boxSellingId = sellingOrder.getBoxSellingId();
		BoxSelling boxSelling = this.getBoxSellingById(boxSellingId);
		if(boxSelling == null) {
			logger.warn("POS:: WARN:: autoAssignBox:: not found boxSelling - boxSellingId {}", boxSellingId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		SellingOrderStatus orderStatus = sellingOrder.getOrderStatus();
		if(orderStatus != SellingOrderStatus.WAITING_FOR_DROP_OFF) {
			logger.warn("POS:: WARN:: autoAssignBox:: invalid order status - orderStatus must be {} - sellingOrderId {} - current is orderStatus {}", 
					SellingOrderStatus.WAITING_FOR_DROP_OFF, sellingOrderId, orderStatus);
			
		}
		
		BoxSelling availableBox = this.findAvailableBoxSelling(boxSelling);
		if(availableBox == null) {
			logger.warn("POS:: WARN:: autoAssignBox:: not found available box - orderId {}", sellingOrder.getId());
			throw new OrderException(AuthConstant.ERR_POS_NOT_FOUND_AVAILABLE_BOX);
		}
		
		boxSelling = availableBox;
		boxSellingId = boxSelling.getId();
		
		sellingOrder.setNote("assigned box by " + SecurityUtil.getCurrentUserName());
		sellingOrder.setBoxSellingId(boxSellingId);
		sellingOrder.setOrderStatus(SellingOrderStatus.WAITING_FOR_COLLECTION);
		sellingOrder = this.sellingOrderRepo.save(sellingOrder);
		
		// update box to REVERSED
		boxSelling.setBoxGoodsStatus(BoxGoodsStatus.RESERVED);
		boxSelling = this.boxSellingRepo.save(boxSelling);
		
		// generate pickup token
		String consigneePhone = sellingOrder.getReceiverInfo().getPhoneNumber();
		this.generatePickupToken(sellingOrder, consigneePhone);
//		this.sendPickupToken(sellingOrder.getId());
		
		OrderDetailWrapper ret = this.orderDetail(sellingOrder.getId());
		PickupTokenWrapper pickupToken = this.tokenInfo(sellingOrder, false).getPickup();
		ret.setPickupToken(pickupToken);
		
		logger.info("autoAssignBox:: ret {} ", this.gs.toJson(ret));
		return ret;
	}
	
	private void markBoxSellingNothing(BoxSelling boxSelling) {
//		boxSelling.setProductId(null);
		boxSelling.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
		boxSelling.setDropOffToken(null);
		boxSelling.setDropOffTokenCreated(null);
		this.boxSellingRepo.save(boxSelling);
	}
	
	private void markNotUsedBoxToken(SellingBoxToken sellingBoxToken) {
		sellingBoxToken.setTokenStatus(SellingBoxTokenStatus.NOT_USED);
		sellingBoxToken.setActive(false);
		this.sellingBoxTokenRepo.save(sellingBoxToken);
	}
	
	private void markUsedBoxToken(SellingBoxToken sellingBoxToken) {
		sellingBoxToken.setTokenStatus(SellingBoxTokenStatus.USED);
		sellingBoxToken.setUsed(new Date());
		sellingBoxToken.setActive(false);
		this.sellingBoxTokenRepo.save(sellingBoxToken);
	}
	
//	private void renewBoxToken(Long sellingOrderId) {
//		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
//		this.generateBoxToken(sellingOrder);
//	}
	
	public List<SellingBoxToken> getAllSellingBoxTokens() {
		return this.sellingBoxTokenRepo.findAll();
	}
	
	private SellingOrder generateOrderCode(SellingOrder sellingOrder) {
		Long id = sellingOrder.getId();
		try {
			String orderCode = keyService.generateOrderCode(sellingOrder);
			sellingOrder.setOrderCode(orderCode);
			sellingOrder = this.sellingOrderRepo.save(sellingOrder);
			logger.info("generateOrderCode:: id {} - orderCode {}", id, orderCode);
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: generateOrderCode:: id {} - ex {}", id, ex.getMessage());
		}
		return sellingOrder;
	}
	
	public String sendPickupToken(Long sellingOrderId) throws OrderException {
		logger.info("sendPickupToken:: sellingOrderId {}", sellingOrderId);
		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
		TokenInfoWrapper tokenWrapper = this.tokenInfo(sellingOrder, false);
		PickupTokenWrapper pickupToken = tokenWrapper.getPickup();
		PickupInfoWrapper pickupInfo = this.pickupInfo(sellingOrder);
		
		SellingOrderStatus orderStatus = sellingOrder.getOrderStatus();
		if(orderStatus != SellingOrderStatus.WAITING_FOR_COLLECTION) {
			logger.warn("sendPickupToken:: sellingOrderId {} - orderStatus must be {} - current is {}", 
					sellingOrderId, SellingOrderStatus.WAITING_FOR_COLLECTION, orderStatus);
			return null;
		}
		
		String token = pickupToken.getToken();
//		String hubCode = pickupInfo.getHubCode();
		String placeName = pickupInfo.getLocation().getPlaceName();
		
		String phoneNumber = pickupToken.getPhoneNumber();
		String message = buyMessage;
		message = message.replace("{token}", token);
		message = message.replace("{place_name}", placeName);
		
		String smsCodeResult = null;
//		if(sendOtp != null && sendOtp && "0938674470".equals(phoneNumber)) {
		if(sendOtp != null && sendOtp) {
			smsCodeResult = restUtil.sendSms("", phoneNumber, message);
		} else {
			logger.warn("POS:: WARN:: sendPickupToken:: send otp is disabled - sendOtp {}", sendOtp);
		}
		logger.info("sendPickupToken:: sellingOrderId {} - phoneNumber {} - message {} - smsCodeResult {}", 
				sellingOrderId, phoneNumber, message, smsCodeResult);
		return smsCodeResult;
	}
	
	private String generatePickupToken() {
		return keyService.generateOtp(6);
	}
	
	private SellingBoxToken generatePickupToken(SellingOrder sellingOrder, String consigneePhone) throws OrderException {
		Long sellingOrderId = sellingOrder.getId();
		SellingBoxToken sellingBoxToken = this.sellingBoxTokenRepo.findBySellingOrderId(sellingOrderId);
		if(sellingBoxToken != null) {
			logger.warn("POS:: WARN:: generateBoxToken:: sellingBoxToken is existed - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_TOKEN_EXISTED);
		}
		
		sellingBoxToken = new SellingBoxToken();
		sellingBoxToken.setSellingOrder(sellingOrder);
		sellingBoxToken.setToken(generatePickupToken());
		sellingBoxToken.setCreated(sellingOrder.getCreated());
		sellingBoxToken.setPhoneNumber(consigneePhone);
		sellingBoxToken.setActive(true);
		sellingBoxToken.setTokenStatus(SellingBoxTokenStatus.WAITING_FOR_PICK_UP);
		sellingBoxToken = this.sellingBoxTokenRepo.save(sellingBoxToken);
		
		logger.info("generateBoxToken:: sellingBoxToken:: token {} - phoneNumber {} - isActive {} - createdDate {}", 
				sellingBoxToken.getToken(), sellingBoxToken.getPhoneNumber(), sellingBoxToken.isActive());
		return sellingBoxToken;
	}
	
	public SellingBoxToken renewPickupToken(Long sellingOrderId) throws OrderException {
		logger.info("renewPickupToken:: sellingOrderId {}", sellingOrderId);
		
		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
		if(sellingOrder == null) {
			logger.warn("POS:: WARN:: renewPickupToken:: not found sellingOrder - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_ORDER_NOT_FOUND);
		}
		
		SellingBoxToken sellingBoxToken = this.sellingBoxTokenRepo.findBySellingOrderId(sellingOrderId);
		if(sellingBoxToken == null) {
			logger.info("POS:: WARN:: renewPickupToken:: not found sellingBoxToken - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_TOKEN_NOT_FOUND);
		}
		
		SellingBoxTokenStatus tokenStatus = sellingBoxToken.getTokenStatus();
		if(tokenStatus != SellingBoxTokenStatus.USED) {
			logger.warn("POS:: WARN:: renewPickupToken:: sellingOrderId {} - invalid token status: current is {} - expected {}", 
					sellingOrderId, tokenStatus, SellingBoxTokenStatus.USED);
			throw new OrderException(AuthConstant.ERR_POS_INVALID_TOKEN_STATUS);
		}
		
		SellingOrderStatus orderStatus = sellingOrder.getOrderStatus();
		if(orderStatus != SellingOrderStatus.WAITING_FOR_COLLECTION) {
			logger.warn("POS:: WARN:: renewPickupToken:: sellingOrderId {} - invalid order status: current is {} - expected {}", 
					sellingOrderId, orderStatus, SellingOrderStatus.WAITING_FOR_COLLECTION);
			throw new OrderException(AuthConstant.ERR_POS_INVALID_ORDER_STATUS);
		}
		
		sellingBoxToken.setUpdated(new Date());
		sellingBoxToken.setToken(this.generatePickupToken());
		sellingBoxToken.setTokenStatus(SellingBoxTokenStatus.WAITING_FOR_PICK_UP);
		sellingBoxToken.setUsed(null);
		sellingBoxToken.setSmsCodeResult(null);
		sellingBoxToken.setActive(true);
		
		sellingBoxToken = this.sellingBoxTokenRepo.save(sellingBoxToken);
		
		return sellingBoxToken;
	}
	
	public SellingBoxToken deactivePickupToken(Long sellingOrderId) throws OrderException {
		logger.info("deactivePickupToken:: sellingOrderId {}", sellingOrderId);
		
		SellingOrder sellingOrder = this.getSellingOrderById(sellingOrderId);
		if(sellingOrder == null) {
			logger.warn("POS:: WARN:: deactivePickupToken:: not found sellingOrder - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_ORDER_NOT_FOUND);
		}
		
		
		SellingBoxToken sellingBoxToken = this.sellingBoxTokenRepo.findBySellingOrderId(sellingOrderId);
		if(sellingBoxToken == null) {
			logger.info("POS:: WARN:: deactivePickupToken:: not found sellingBoxToken - sellingOrderId {}", sellingOrderId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_TOKEN_NOT_FOUND);
		}
		
		sellingBoxToken.setUpdated(new Date());
		sellingBoxToken.setToken(null);
		sellingBoxToken.setTokenStatus(SellingBoxTokenStatus.NOT_USED);
		sellingBoxToken.setActive(false);
		
		return sellingBoxToken;
	}
	
//	private SellingBoxToken generateDropOffToken(SellingOrder sellingOrder, String consigneePhone) throws OrderException {
//		Long sellingOrderId = sellingOrder.getId();
//		SellingBoxToken sellingBoxToken = this.sellingBoxTokenRepo.findBySellingOrderId(sellingOrderId);
//		if(sellingBoxToken != null) {
//			logger.warn("POS:: WARN:: generateBoxToken:: sellingBoxToken is existed - sellingOrderId {}", sellingOrderId);
//			throw new OrderException(AuthConstant.ERR_POS_BOX_TOKEN_EXISTED);
//		}
//		
//		sellingBoxToken = new SellingBoxToken();
//		sellingBoxToken.setSellingOrder(sellingOrder);
//		sellingBoxToken.setToken(keyService.generateOtp(6));
//		sellingBoxToken.setCreated(sellingOrder.getCreated());
//		sellingBoxToken.setPhoneNumber(consigneePhone);
//		sellingBoxToken.setActive(true);
//		
//		sellingBoxToken = this.sellingBoxTokenRepo.save(sellingBoxToken);
//		
//		logger.info("generateBoxToken:: sellingBoxToken:: token {} - phoneNumber {} - isActive {} - createdDate {}", 
//				sellingBoxToken.getToken(), sellingBoxToken.getPhoneNumber(), sellingBoxToken.isActive());
//		return sellingBoxToken;
//	}
	
	private PaymentOrderWrapper getPaymentDetail(String paymentTransId) {
		return restUtil.getPaymentDetail(Long.parseLong(paymentTransId));
	}
	
	private boolean validatePaymentTransaction(String paymentTransId, Long orderFee) {
		logger.warn("POS:: validatePaymentTransaction:: paymentTransId {} - orderFee {}", paymentTransId, orderFee);
		
		boolean result = true;
		
		if(paymentTransId == null) {
			logger.error("POS:: WARN:: submitSellingOrder:: payment is invalid - paymentTransId {}", paymentTransId);
			return false;
		}
		
		PaymentOrderWrapper paymentOrderWrapper = paymentTransId != null? 
				this.getPaymentDetail(paymentTransId) : null;
		if(paymentOrderWrapper == null) {
			logger.warn("POS:: WARN:: validatePaymentTransaction:: not found paymentTransId: transId {}", paymentTransId);
			return false;
		}
		
		// if user paid by MoMo or VNPay, then the order totalFee MUST BE equal with payment totalFee
		long paymentTotalFee = Long.parseLong(paymentOrderWrapper.getAmount());
		if(orderFee != paymentTotalFee) {
			logger.warn("POS:: WARN:: validatePaymentTransaction:: inconsistent between order and payment:: orderFee {} - paymentFee {}", 
					orderFee, paymentTotalFee);
			return false;
		}
		
//		// we should check the paymentTransactionId which has never been used by any other order
//		List<OrderBooking> orderBookingsByPaymentTransId = this.orderBookingRepo.findByPaymentTransId(paymentTransId);
//		if(orderBookingsByPaymentTransId != null && !orderBookingsByPaymentTransId.isEmpty()) {
//			OrderBooking orderBooking = orderBookingsByPaymentTransId.get(0);
//			logger.error("POS:: ERROR:: validateTransaction:: error: paymentTransId {} has already been used by orderCode {}", 
//					paymentTransId, orderBooking.getOrderCode());
//			return AuthConstant.ERR_PAYMENT_INVALID;
//		}
		return result;
	}
	
	public void cleanUp() {
		this.boxSellingRepo.deleteAll();
		this.hubSellingRepo.deleteAll();
		
		this.productRepo.deleteAll();
		this.categoryRepo.deleteAll();
	}
	
	public void cleanUpOrder() {
		this.sellingBoxTokenRepo.deleteAll();
		this.sellingOrderDetailRepo.deleteAll();
		this.sellingOrderRepo.deleteAll();
	}
	
	public Map<String, Object> openSellingBox(String hubCode, String last4phoneNumber, String token) {
		try {
			logger.info("openSellingBox:: hubCode {} - last4PhoneNo {} - token {}", 
					hubCode, last4phoneNumber, token);
			SellingBoxToken boxToken = this.sellingBoxTokenRepo.getToken(token);
			if (boxToken == null) {
				logger.warn("POS:: WARN:: openSellingBox:: not found boxToken: token {}", token);
				return null;
			}
			
			Long boxTokenId = boxToken.getId();
			SellingBoxTokenStatus tokenStatus = boxToken.getTokenStatus();
			if(tokenStatus != SellingBoxTokenStatus.WAITING_FOR_PICK_UP) {
				logger.warn("POS:: WARN:: openSellingBox:: boxTokenId {} - invalid token status: current is {} - expected {}", 
						boxTokenId, tokenStatus, SellingBoxTokenStatus.WAITING_FOR_PICK_UP);
				return null;
			}
			
			String phoneNumber = boxToken.getPhoneNumber();
			if (!StringUtils.endsWithIgnoreCase(phoneNumber, last4phoneNumber)) {
				logger.warn("POS:: WARN:: openSellingBox:: boxTokenId {} - last4phoneNumber {} does not match with {}", 
						boxTokenId, last4phoneNumber, phoneNumber);
				return null;
			}
			
			SellingOrder sellingOrder = boxToken.getSellingOrder();
			SellingOrderStatus orderStatus = sellingOrder.getOrderStatus();
			if(orderStatus != SellingOrderStatus.WAITING_FOR_COLLECTION) {
				logger.warn("POS:: WARN:: openSellingBox:: orderStatus is invalid - orderStatus must be {} - current is {}", 
						SellingOrderStatus.WAITING_FOR_COLLECTION, orderStatus);
				return null;
			}
			
			OrderDetailWrapper orderDetail = this.orderDetail(sellingOrder.getId());
			
			Map<String, Object> ret = new HashMap<String, Object>();
			
			BoxWrapper b = new BoxWrapper();
			b.setCode(orderDetail.getPickupInfo().getBoxCode());
			
			OrderBoxWrapper ord = new OrderBoxWrapper();
			ord.setOrderId(sellingOrder.getId());
			ord.setOrderCode(sellingOrder.getOrderCode());
			ord.setOrderType(sellingOrder.getOrderType());
			
			ret.put(AuthConstant.BOX, b);
			ret.put(AuthConstant.ORDER, ord);	
			
			// mark used box token
			this.markUsedBoxToken(boxToken);
			
			logger.info("openSellingBox:: ret {}", this.gs.toJson(ret));
			return ret;
		} catch(Exception ex) {
			logger.error("POS:: ERROR:: openSellingBox:: error {}", ex.getMessage());
		}
		return null;
	}
	
	public BoxSelling activateBoxSelling(Long boxId, Long productId, Boolean force) throws OrderException {
		logger.info("activateBoxSelling:: boxId {} - productId {} - force {}", 
				boxId, productId, force);
		
		BoxSelling boxSelling = this.boxSellingRepo.findByBoxId(boxId);
		if(boxSelling == null) {
			logger.warn("POS:: WARN:: activateBoxSelling:: not found boxSelling - boxId {}", boxId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		BoxGoodsStatus boxGoodsStatus = boxSelling.getBoxGoodsStatus();
		if(!force && boxGoodsStatus != BoxGoodsStatus.NOTHING) {
			logger.warn("POS:: WARN:: activateBoxSelling:: boxId {} - to activate, boxGoodsStatus must be {} - current is {}", 
					boxId, BoxGoodsStatus.NOTHING, boxGoodsStatus);
			throw new OrderException(AuthConstant.ERR_POS_INVALID_BOX_GOODS_STATUS);
		}
		
//		if(productId != null) {
//			Product product = this.getProductById(productId);
//			if(product == null) {
//				logger.error("POS:: WARN:: activateBoxSelling:: product not found - productId {}", productId);
//				throw new OrderException(AuthConstant.ERR_POS_PRODUCT_NOTFOUND);
//			}
//			boxGoodsStatus = BoxGoodsStatus.SOMETHING;
//			boxSelling.setProductId(productId);
//		} else {
//			boxGoodsStatus = BoxGoodsStatus.NOTHING;
//		}
		boxSelling.setBoxGoodsStatus(BoxGoodsStatus.SOMETHING);
		boxSelling.setIsActive(true);
		
		boxSelling = this.boxSellingRepo.save(boxSelling);
		return boxSelling;
	}
	
	public BoxSelling deactivateBoxSelling(Long boxId, Boolean force) throws OrderException {
		logger.info("deactivateBoxSelling:: boxId {} - force {}", boxId, force);
		
		BoxSelling boxSelling = this.boxSellingRepo.findByBoxId(boxId);
		if(boxSelling == null) {
			logger.warn("POS:: WARN:: activateBoxSelling:: not found boxSelling - boxId {}", boxId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		BoxGoodsStatus boxGoodsStatus = boxSelling.getBoxGoodsStatus();
		if(!force && boxGoodsStatus != BoxGoodsStatus.NOTHING) {
			logger.warn("POS:: WARN:: deactivateBoxSelling:: boxId {} - to deactivate, boxGoodsStatus must be {} - current is {}", 
					boxId, BoxGoodsStatus.NOTHING, boxGoodsStatus);
			throw new OrderException(AuthConstant.ERR_POS_INVALID_BOX_GOODS_STATUS);
		}
		
//		boxSelling.setProductId(null);
		boxSelling.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
		boxSelling.setIsActive(false);
		
		boxSelling = this.boxSellingRepo.save(boxSelling);
		return boxSelling;
	}
	
	public List<SellingOrderWrapper> filterOrders(String orderCode, 
			SellingOrderStatus orderStatus,
			String createdBy, 
			Date fromDate, Date toDate,
			int page, int size) {
		logger.info("filterOrders:: orderCode {} - ordStatus {} - createdBy {} - from {} - to {} - page {} - size {}", 
				orderCode, orderStatus, createdBy, fromDate, toDate, page, size);
		
		final CriteriaBuilder cb = em.getCriteriaBuilder();
		final CriteriaQuery<SellingOrder> query = cb
				.createQuery(SellingOrder.class);

		final Root<SellingOrder> root = query.from(SellingOrder.class);

		List<Predicate> conditions = new ArrayList<Predicate>();
		if (!StringUtils.isEmpty(orderCode)) {
			conditions.add(cb.like(root.get("orderCode"), "%"
					+ orderCode.trim() + "%"));
		} else {
			if (!StringUtils.isEmpty(orderStatus)) {
				conditions.add(cb.equal(root.get("orderStatus"), orderStatus));
			}
			
			if (!StringUtils.isEmpty(createdBy)) {
				conditions.add(cb.like(root.get("createdBy"), "%"
						+ createdBy.trim() + "%"));
			}
			
			if (fromDate != null) {
				conditions.add(cb.greaterThanOrEqualTo(root.<Date>get("created"), DateUtil.beginOfDay(fromDate)));
			}
			
			if(toDate != null) {
				conditions.add(cb.lessThanOrEqualTo(root.<Date>get("created"), DateUtil.endOfDay(toDate)));
			}
		}
		
		query.select(root).distinct(true)
			.where(cb.and(conditions.toArray(new Predicate[0])))
				.orderBy(cb.desc(root.get("created")));
		final List<SellingOrder> ordList = em.createQuery(query)
				.setFirstResult((page) * size).setMaxResults(size)
				.getResultList();
		
		return this.convertToSellingOrdersWrapper(ordList);
	}
	
	public DropOffTokenWrapper dropOffTokenByBoxId(Long boxId) throws OrderException {
//		TokenInfoWrapper tokenInfoWrapper = this.tokenInfo(this.getSellingOrderById(id), false);
//		return tokenInfoWrapper.getDropOff();
		logger.info("dropOffTokenByBoxId:: boxId {}", boxId);
		
		BoxSelling boxSelling = this.boxSellingRepo.findByBoxId(boxId);
		if(boxSelling == null) {
			logger.warn("POS:: WARN:: dropOffTokenByBoxId:: not found boxSelling - boxId {}", boxId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		DropOffTokenWrapper dropOffTokenWrapper = new DropOffTokenWrapper();
		dropOffTokenWrapper.setToken(boxSelling.getDropOffToken());
		
		return dropOffTokenWrapper;
	}
	
	public BoxSelling generateDropOffToken(Long boxId, boolean force) throws OrderException {
		logger.info("generateDropOffKey:: boxId {} - force {}", boxId, force);
		
		BoxSelling boxSelling = this.boxSellingRepo.findByBoxId(boxId);
		if(boxSelling == null) {
			logger.warn("POS:: WARN:: generateDropOffKey:: not found boxSelling - boxId {}", boxId);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		BoxGoodsStatus boxGoodsStatus = boxSelling.getBoxGoodsStatus();
		if(!force && boxGoodsStatus != BoxGoodsStatus.NOTHING) {
			logger.warn("POS:: WARN:: generateDropOffKey:: boxId {} - to generate, boxGoodsStatus must be {} - current is {}", 
					boxId, BoxGoodsStatus.NOTHING, boxGoodsStatus);
			throw new OrderException(AuthConstant.ERR_POS_INVALID_BOX_GOODS_STATUS);
		}
		
//		boxSelling.setProductId(null);
		boxSelling.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
		boxSelling.setDropOffToken(keyService.generateRandomKey(10));
		// debug code begin
//		boxSelling.setDropOffToken(boxId.toString());
		// debug code end
		boxSelling.setDropOffTokenCreated(new Date());
		boxSelling = this.boxSellingRepo.save(boxSelling);
		return boxSelling;
	}
	
	public PickupInfoWrapper verifyDropOffToken(String token) throws OrderException {
		logger.info("generateDropOffKey:: token {}", token);
		
		BoxSelling boxSelling = this.boxSellingRepo.findByDropOffToken(token);
		if(boxSelling == null) {
			logger.warn("POS:: WARN:: generateDropOffKey:: not found boxSelling - token {}", token);
			throw new OrderException(AuthConstant.ERR_POS_BOX_NOTFOUND);
		}
		
		BoxGoodsStatus boxGoodsStatus = boxSelling.getBoxGoodsStatus();
		if(boxGoodsStatus != BoxGoodsStatus.NOTHING) {
			logger.warn("POS:: WARN:: generateDropOffKey:: invalid drop off token, boxGoodsStatus must be {} - current is {}", 
					BoxGoodsStatus.NOTHING, boxGoodsStatus);
			throw new OrderException(AuthConstant.ERR_POS_INVALID_BOX_GOODS_STATUS);
		}
		
		// check in table selling_box_token
		// implement later
		
		return this.pickupInfo(boxSelling);
	}
	
	private List<SellingOrderWrapper> convertToSellingOrdersWrapper(List<SellingOrder> sellingOrders) {
		List<SellingOrderWrapper> ret = new ArrayList<SellingOrderWrapper>();
		for(SellingOrder sellingOrder : sellingOrders) {
			ret.add(this.convertToSellingOrderWrapper(sellingOrder));
		}
		return ret;
	}
	
	private SellingOrderWrapper convertToSellingOrderWrapper(SellingOrder sellingOrder) {
		SellingOrderWrapper ret = new SellingOrderWrapper();
		ret.setId(sellingOrder.getId());
		ret.setOrderCode(sellingOrder.getOrderCode());
		ret.setTotalFee(sellingOrder.getTotalFee());
		ret.setPaymentType(sellingOrder.getPaymentType());
		ret.setCreated(sellingOrder.getCreated());
		ret.setDelivered(sellingOrder.getDelivered());
		ret.setOrderStatus(sellingOrder.getOrderStatus());
		ret.setOrderType(sellingOrder.getOrderType());
		
		List<ProductWrapper> products = new ArrayList<ProductWrapper>();
		ret.setProducts(products);
		
		List<SellingOrderDetail> details = sellingOrder.getSellingOrderDetails();
		for(SellingOrderDetail detail : details) {
			products.add(this.convertToProductWrapper(detail));
		}
		
		List<String> paymentIds = sellingOrder.getPaymentIds();
		String paymentId = null;
		if(paymentIds != null && !paymentIds.isEmpty()) {
			paymentId = paymentIds.get(0);
		}
		
		if(paymentId != null) {
			ret.setPaymentTransId(paymentId);
			PaymentOrderWrapper paymentDetail = this.getPaymentDetail(paymentId);
			ret.setPaymentDetail(paymentDetail);
		}
		
		ContactWrapper senderWrapper = new ContactWrapper(sellingOrder.getCreatedBy());
		ContactWrapper receiverWrapper = null;
		Contact receiverInfo = sellingOrder.getReceiverInfo();
		if(receiverInfo != null) {
			receiverWrapper = new ContactWrapper(receiverInfo.getPhoneNumber());
		}
		
		ret.setSender(senderWrapper);
		ret.setReceiver(receiverWrapper);
		
		ret.setPickupInfo(this.pickupInfo(sellingOrder));
		
		return ret;
	}
	
	private PickupTokenWrapper convertToPickupToken(SellingBoxToken sellingBoxToken) {
		PickupTokenWrapper pickupTokenWrapper = new PickupTokenWrapper();
		pickupTokenWrapper.setPhoneNumber(sellingBoxToken.getPhoneNumber());
		pickupTokenWrapper.setToken(sellingBoxToken.getToken());
		pickupTokenWrapper.setStatus(sellingBoxToken.getTokenStatus());
		return pickupTokenWrapper;
	}
	
	private DropOffTokenWrapper convertToDropOffToken(SellingBoxToken sellingBoxToken) {
		DropOffTokenWrapper dropOffTokenWrapper = new DropOffTokenWrapper();
		dropOffTokenWrapper.setToken(sellingBoxToken.getDropOffToken());
		dropOffTokenWrapper.setStatus(sellingBoxToken.getTokenStatus());
		return dropOffTokenWrapper;
	}
	
	public HubSellingWrapper convertToHubSellingWrapper(HubSelling hubSelling) {
		return this.convertToHubSellingWrapper(hubSelling, null);
	}
	
	public HubSellingWrapper convertToHubSellingWrapper(HubSelling hubSelling, Hub hub) {
		HubSellingWrapper ret = new HubSellingWrapper();
		ret.setHubCode(hub.getCode());
		ret.setName(hub.getName());
		ret.setIsActive(hubSelling.getIsActive());
		if(hub != null) {
			ret.setLocation(hub.getLocation());
		}
		return ret;
	}
	
	public List<BoxSellingWrapper> convertToBoxSellingWrapper(List<BoxSelling> boxSellings) {
		List<BoxSellingWrapper> ret = new ArrayList<BoxSellingWrapper>();
		for(BoxSelling boxSelling : boxSellings) {
			ret.add(this.convertToBoxSellingWrapper(boxSelling));
		}
		return ret;
	}
	
	public BoxSellingWrapper convertToBoxSellingWrapper(BoxSelling boxSelling) {
		BoxSellingWrapper ret = new BoxSellingWrapper();
		ret.setId(boxSelling.getId());
		ret.setBoxId(boxSelling.getBoxId());
		ret.setProductId(boxSelling.getProductId());
		ret.setBoxGoodsStatus(boxSelling.getBoxGoodsStatus());
		ret.setUpdated(boxSelling.getUpdated());
		ret.setUpdated(boxSelling.getUpdated());
		ret.setDropOffToken(boxSelling.getDropOffToken());
		ret.setDropOffTokenCreated(boxSelling.getDropOffTokenCreated());
		ret.setIsActive(boxSelling.getIsActive());
		return ret;
	}
	
	// main testing begin
	public static void main(String[] args) {
//		Gson gs = new Gson();
//		
//		// category
//		Category category = new Category();
//		category.setName("abc");
//		category.setDescription("def");
//		
//		System.out.println(gs.toJson(category));
//		
//		// product
//		Product product = new Product();
//		product.setName("abc");
//		product.setPrice(10000L);
//		product.setDescription("def");
//		List<String> images = new ArrayList<String>();
//		images.add("img01.png");
//		images.add("img02.png");
//		product.setImages(images);
//		product.setIsActive(true);
//		
//		System.out.println(gs.toJson(product));
//		
//		// hubselling
//		HubSelling hubSelling = new HubSelling();
//		hubSelling.setHubCode("HQ1-03");
//		hubSelling.setIsActive(true);
//		
//		System.out.println(gs.toJson(hubSelling));
//		
//		// boxselling
//		BoxSelling boxSelling = new BoxSelling();
//		boxSelling.setBoxId(15L);
//		boxSelling.setProductId(50L);
//		boxSelling.setBoxGoodsStatus(BoxGoodsStatus.NOTHING);
//		boxSelling.setIsActive(true);
//		
//		System.out.println(gs.toJson(boxSelling));
		
		for(int i=3164; i<3250; i++) {
			System.out.println(i);
		}
	}
	// main testing end
}