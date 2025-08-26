package com.ilogic.microservices.auth.service.map;

import java.io.IOException;

import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.google.maps.DirectionsApi;
import com.google.maps.DistanceMatrixApi;
import com.google.maps.DistanceMatrixApiRequest;
import com.google.maps.GeoApiContext;
import com.google.maps.GeocodingApi;
import com.google.maps.errors.ApiException;
import com.google.maps.model.DistanceMatrix;
import com.google.maps.model.GeocodingResult;
import com.google.maps.model.LatLng;
import com.google.maps.model.TravelMode;

@Service
public class GoogleMapService{
	// The logger
	private static Logger logger = LoggerFactory
			.getLogger(GoogleMapService.class);

	private GeoApiContext context;

	private String GOOGLE_MAP_KEY_API = "AIzaSyAkTTgVvN40HuU5kskoQ_6Ra74DCOnQ2As";

	public GoogleMapService() {
		context = new GeoApiContext.Builder().apiKey(GOOGLE_MAP_KEY_API)
				.build();
	}

	public GeocodingResult parseAddress(String address) {
		try {
			GeocodingResult[] results = GeocodingApi.geocode(context, address)
					.await();
			if ((results != null) && (results.length > 0)) {
				return results[0];
			}
		} catch (IOException io) {
			logger.error("Interrupted I/O when parsing address {}", address, io);
		} catch (InterruptedException ex) {
			logger.error("Interrupted to parse address {}", address, ex);
		} catch (ApiException apiEx) {
			logger.error("Google Maps - Failed to parse address {}", address, apiEx);
		}

		return null;
	}

	/**
	 * Estimate routes (distance & time) 
	 * @param time
	 * @param isForCalculateArrivalTime
	 * @param routeRestriction
	 * @param departure
	 * @param arrivals multi-stop
	 * @return
	 */
	public DistanceMatrix estimateRouteTime(DateTime time,
			Boolean isForCalculateArrivalTime,
			DirectionsApi.RouteRestriction routeRestriction, LatLng departure,
			LatLng... arrivals) {
		try {
			DistanceMatrixApiRequest req = DistanceMatrixApi
					.newRequest(context);
			if (isForCalculateArrivalTime) {
				req.departureTime(time);
			} else {
				req.arrivalTime(time);
			}
			if (routeRestriction == null) {
				routeRestriction = DirectionsApi.RouteRestriction.TOLLS;
			}
			DistanceMatrix trix = req.origins(departure).destinations(arrivals)
					.mode(TravelMode.DRIVING).avoid(routeRestriction)
					.language("en").await();
			return trix;

		} catch (ApiException e) {
			logger.error("Google Maps - Failed to estimate route & time", e);
		} catch (IOException io) {
			logger.error("Interrupted I/O to estimate route & time", io);
		} catch (InterruptedException ie) {
			logger.error("Interrupted to estimate route & time", ie);
		}
		
		return null;
	}
}
