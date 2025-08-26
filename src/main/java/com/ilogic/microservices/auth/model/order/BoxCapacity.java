package com.ilogic.microservices.auth.model.order;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import com.ilogic.microservices.auth.model.BoxSize;

@RefreshScope
@Component()
public class BoxCapacity {
	public static Map<BoxSize, Integer> Capacity = new HashMap<BoxSize, Integer>();
	@Autowired
	public BoxCapacity(@Value("${manual.box.small.size.capacity}") Integer smallSize, 
			@Value("${manual.box.medium.size.capacity}") Integer mediumSize, 
			@Value("${manual.box.large.size.capacity}") Integer largeSize ) {
		Capacity.put(BoxSize.B_SMALL, smallSize);
		Capacity.put(BoxSize.B_MEDIUM, mediumSize);
		Capacity.put(BoxSize.B_LARGE, largeSize);
	}
}
