package com.ilogic.microservices.auth.api;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ilogic.microservices.ResponseWrapper;
import com.ilogic.microservices.auth.model.selling.BoxSelling;
import com.ilogic.microservices.auth.model.selling.BoxSellingWrapper;
import com.ilogic.microservices.auth.model.selling.Category;
import com.ilogic.microservices.auth.model.selling.DropOffTokenWrapper;
import com.ilogic.microservices.auth.model.selling.HubSelling;
import com.ilogic.microservices.auth.model.selling.HubSellingWrapper;
import com.ilogic.microservices.auth.model.selling.OrderDetailWrapper;
import com.ilogic.microservices.auth.model.selling.PickupInfoWrapper;
import com.ilogic.microservices.auth.model.selling.PickupTokenWrapper;
import com.ilogic.microservices.auth.model.selling.Product;
import com.ilogic.microservices.auth.model.selling.ProductsWrapper;
import com.ilogic.microservices.auth.model.selling.SellingBoxToken;
import com.ilogic.microservices.auth.model.selling.SellingOrder;
import com.ilogic.microservices.auth.model.selling.SellingOrderStatus;
import com.ilogic.microservices.auth.model.selling.SellingOrderWrapper;
import com.ilogic.microservices.auth.service.exception.OrderException;
import com.ilogic.microservices.auth.service.selling.SellingService;
import com.ilogic.microservices.auth.util.AuthConstant;

@RestController
@RequestMapping("/selling")
public class SellingApi {

	private static Logger logger = LoggerFactory.getLogger(SellingApi.class);
	
	@Value("${boxselling.buying.limit}")
	protected Integer buyLimit;
	
	@Autowired
	private SellingService sellingService;
	
	@Autowired
	private AssetApi assetApi;
	
	@GetMapping("/hubs/active")
	public @ResponseBody ResponseWrapper activeHubSellings() {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			List<HubSellingWrapper> ret = sellingService.getActiveHubSellings();
			if (ret == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ret);
			}
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@GetMapping("/products/filter")
	public @ResponseBody ResponseWrapper filterProducts(
			@RequestParam(required = false) String hubCode) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			ProductsWrapper ret = sellingService.getActiveProducts(hubCode);
			if (ret == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ret.getProducts());
			}
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	
	// category begin
	@GetMapping("/categories")
	public @ResponseBody List<Category> categories() {
		return sellingService.getAllCategories();
	}
	
	@PostMapping("/categories")
	public @ResponseBody Category addCategory(@RequestBody Category category) {
		return sellingService.addCategory(category);
	}
	
	@PostMapping("/categories/{id}")
	public @ResponseBody boolean updateCategory(@PathVariable Long id,
			@RequestBody Category category) {
		return sellingService.updateCategory(id, category);
	}
	
	@PostMapping("/categories/{categoryId}/products")
	public @ResponseBody boolean addProducts(@PathVariable Long categoryId,
			@RequestBody List<Product> products) {
		return sellingService.addProducts(categoryId, products);
	}
	// category end
	
	// product begin
	@GetMapping("/products/{id}")
	public @ResponseBody ResponseWrapper getProduct(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			Product ret = sellingService.getProductById(id);
			if (ret == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ret);
			}
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/products/{id}")
	public @ResponseBody boolean updateProduct(@PathVariable Long id,
			@RequestBody Product product, 
			@RequestParam(required = false) Long categoryId) {
		return sellingService.updateProduct(id, product, categoryId);
	}
	// product end
	
	// hub selling begin
	@GetMapping("/hub-sellings")
	public @ResponseBody List<HubSelling> hubSellings() {
		return sellingService.getAllHubSellings();
	}
	
	@PostMapping("/hub-sellings")
	public @ResponseBody HubSelling addHubSelling(@RequestBody HubSelling hubSelling) {
		return sellingService.addHubSelling(hubSelling);
	}
	
	@PostMapping("/hub-sellings/{id}")
	public @ResponseBody boolean updateHubSelling(@PathVariable Long id,
			@RequestBody HubSelling hubSelling) {
		return sellingService.updateHubSelling(id, hubSelling);
	}
	
//	@PostMapping("/hub-sellings/{hubCode}/box-sellings")
//	public @ResponseBody boolean addBoxSellings(@PathVariable String hubCode,
//			@RequestBody List<BoxSelling> boxSellings) {
//		return sellingService.addBoxSellings(hubCode, boxSellings);
//	}
	
	@PostMapping("/hub-sellings/{hubCode}/box-sellings")
	public @ResponseBody HubSelling addBoxSellings(@PathVariable String hubCode,
			@RequestBody List<BoxSellingWrapper> boxSellingWrappers) {
		return sellingService.addOrUpdateBoxSellings(hubCode, boxSellingWrappers);
	}
	// hub selling end
	
	// box selling begin
	@PostMapping("/box-sellings/{id}")
	public @ResponseBody boolean updateBoxSelling(@PathVariable Long id,
			@RequestBody BoxSelling boxSelling) {
		return sellingService.updateBoxSelling(id, boxSelling);
	}
	// box selling end
	
	@GetMapping("/orders/filter")
	public @ResponseBody ResponseWrapper filterOrders(
			@RequestParam(required = false) String orderCode,
			@RequestParam(required = false) SellingOrderStatus orderStatus,
			@RequestParam(required = false) String createdBy,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date from,
			@RequestParam(required = false) @DateTimeFormat(pattern = "dd-MM-yyyy") Date to,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			resp.setData(this.sellingService.filterOrders(orderCode, orderStatus, createdBy, from, to, page, size));
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@GetMapping("/buy-limit/{phoneNumber}")
	public @ResponseBody ResponseWrapper checkBuyLimit(@PathVariable String phoneNumber) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean checkBuyingLimit = sellingService.checkBuyingLimit(phoneNumber);
			if (!checkBuyingLimit) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			}
		} catch (OrderException oex) {
			logger.warn("POS:: WARN:: submitSellingOrder:: exceed buying limit - error {} - limited {}", oex.getErrorCode(), buyLimit);
			if(AuthConstant.ERR_POS_EXCEED_BUYING_LIMIT.equals(oex.getErrorCode())) {
				Map<String, Object> data = new HashMap<String, Object>();
				data.put("errorCode", oex.getErrorCode());
				data.put("params", buyLimit+"");
				resp.setSuccess(false);
				resp.setData(data);
			} else {
				resp.setError(oex.getErrorCode());
			}
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/submit-order")
	public @ResponseBody ResponseWrapper submitOrder(@RequestParam Long totalFee,
			@RequestParam Long paymentMethodId,
			@RequestParam(required = false) String paymentTransId,
			@RequestParam Long boxSellingId,
			@RequestParam(required = false) String consigneeName,
			@RequestParam(required = false) String consigneePhone, 
			@RequestParam(required = false) String consigneeEmail,
			@RequestParam(required = false, defaultValue="false") Boolean checkPayment) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			OrderDetailWrapper ord = sellingService.submitSellingOrder(
					totalFee, paymentMethodId, paymentTransId, boxSellingId, 
					consigneeName, consigneePhone, consigneeEmail, checkPayment);
			if (ord == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ord);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@GetMapping(value = "/products/{id}/image", 
			produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE, MediaType.IMAGE_GIF_VALUE})
	public @ResponseBody byte[] getProductImage(@PathVariable Long id) {
		try {
			logger.info("getProductImage - productId {}", id);
			Product ret = sellingService.getProductById(id);
			if (ret != null) {
				List<String> productImages = ret.getImages();
				String image = null;
				if(productImages != null && !productImages.isEmpty()) {
					image = productImages.get(0);
				}
				logger.info("getProductImage - productId {} - image {}", id, image);
				if(image != null) {
					return assetApi.downloadImage(image);
				}
			} else {
				logger.warn("getProductImage - product not found productId {}", id);
			}
		} catch (Exception ex) {
			logger.error("getProductImage - error '{}'", ex.getMessage());
		}
		return null;
	}
	
	// selling order begin
	@GetMapping("/orders")
	public @ResponseBody List<SellingOrder> orders() {
		return sellingService.getAllSellingOrders();
	}
	
	@GetMapping("/operation/orders/{id}")
	public @ResponseBody ResponseWrapper operationSellingOrder(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			SellingOrderWrapper ord = sellingService.operationSellingOrder(id);
			if (ord == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ord);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@GetMapping("/orders/{id}")
	public @ResponseBody ResponseWrapper orderDetail(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			OrderDetailWrapper ord = sellingService.orderDetail(id);
			if (ord == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ord);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@GetMapping("/orders/{id}/pickup-token")
	public @ResponseBody ResponseWrapper pickupToken(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			PickupTokenWrapper pickup = sellingService.pickupToken(id);
			if (pickup == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(pickup);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/orders/{id}/pickup-token/deactivate")
	public @ResponseBody ResponseWrapper deactivatePickupToken(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			SellingBoxToken pickup = sellingService.deactivePickupToken(id);
			if (pickup == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(pickup);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/orders/{id}/pickup-token/renew")
	public @ResponseBody ResponseWrapper renewPickupToken(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			SellingBoxToken ret = sellingService.renewPickupToken(id);
			if (ret == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ret);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@GetMapping("/orders/{id}/dropoff-token")
	public @ResponseBody ResponseWrapper dropoffToken(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			DropOffTokenWrapper dropOff = sellingService.dropOffToken(id);
			if (dropOff == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(dropOff);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/orders/{id}/pickup-token/send")
	public @ResponseBody ResponseWrapper sendBoxToken(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			String pickupToken = sellingService.sendPickupToken(id);
			if (pickupToken == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(pickupToken);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	// selling order end
	
	@PostMapping("/orders/{id}/complete")
	public @ResponseBody ResponseWrapper completeOrder(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean completeOrder = sellingService.completeOrder(id);
			if (!completeOrder) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/orders/{id}/cancel")
	public @ResponseBody ResponseWrapper cancelOrder(@PathVariable Long id,
			@RequestParam(required = false) String note) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			boolean cancelOrder = sellingService.cancelOrder(id, note);
			if (!cancelOrder) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/orders/{id}/assign-box/auto")
	public @ResponseBody ResponseWrapper autoAssignBox(@PathVariable Long id) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			OrderDetailWrapper ord = sellingService.autoAssignBox(id);
			if (ord == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ord);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/box-sellings/{boxId}/activate")
	public @ResponseBody ResponseWrapper activateBoxSelling(
			@PathVariable Long boxId,
			@RequestParam(required = false) Long productId,
			@RequestParam(required = false, defaultValue="false") Boolean force) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			BoxSelling boxSelling = sellingService.activateBoxSelling(boxId, productId, force);
			if (boxSelling == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(boxSelling);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/box-sellings/{boxId}/deactivate")
	public @ResponseBody ResponseWrapper deactivateBoxSelling(
			@PathVariable Long boxId,
			@RequestParam(required = false, defaultValue="false") Boolean force) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			BoxSelling boxSelling = sellingService.deactivateBoxSelling(boxId, force);
			if (boxSelling == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(boxSelling);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/box-sellings/dropoff-token/{token}/verify")
	public @ResponseBody ResponseWrapper verifyDropOffToken(@PathVariable String token) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			PickupInfoWrapper ret = this.sellingService.verifyDropOffToken(token);
			if (ret == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ret);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@GetMapping("/box-sellings/{boxId}/dropoff-token")
	public @ResponseBody ResponseWrapper dropOffTokenByBoxId(@PathVariable Long boxId) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			DropOffTokenWrapper ret = this.sellingService.dropOffTokenByBoxId(boxId);
			if (ret == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(ret);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	@PostMapping("/box-sellings/{boxId}/dropoff-token/generate")
	public @ResponseBody ResponseWrapper generateDropOffToken(
			@PathVariable Long boxId,
			@RequestParam(required = false, defaultValue="false") Boolean force) {
		ResponseWrapper resp = new ResponseWrapper(true);
		try {
			BoxSelling boxSelling = sellingService.generateDropOffToken(boxId, force);
			if (boxSelling == null) {
				resp.setError(AuthConstant.ERR_UNKNOWN);
			} else {
				resp.setData(boxSelling);
			}
		} catch (OrderException oex) {
			resp.setError(oex.getErrorCode());
		} catch (Exception ex) {
			resp.setError(AuthConstant.ERR_UNKNOWN);
		}
		return resp;
	}
	
	// debug begin
	@PostMapping("/clean-up")
	public @ResponseBody void cleanUp() {
		this.sellingService.cleanUp();
	}
	
	@PostMapping("/clean-up-order")
	public @ResponseBody void cleanUpOrder() {
		this.sellingService.cleanUpOrder();
	}
	
	@GetMapping("/box-tokens")
	public @ResponseBody List<SellingBoxToken> boxTokens() {
		return sellingService.getAllSellingBoxTokens();
	}

	@PostMapping("/box-sellings/openBox")
	public @ResponseBody Map<String, Object> openBox(
			@RequestParam String hubCode,
			@RequestParam String last4phoneNumber,
			@RequestParam String token) {
		return this.sellingService.openSellingBox(hubCode, last4phoneNumber, token);
	}
	// debug end
}