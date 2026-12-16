package com.nimbleways.springboilerplate.services.exceptions;

public class OrderNotFoundException extends RuntimeException {

    /**
	 * 
	 */
	private static final long serialVersionUID = -4335947463413096240L;

	public OrderNotFoundException(Long orderId) {
        super("Order " + orderId + " not found");
    }
}
