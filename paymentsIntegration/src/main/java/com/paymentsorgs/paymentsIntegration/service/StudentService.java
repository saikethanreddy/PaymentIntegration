package com.paymentsorgs.paymentsIntegration.service;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.paymentsorgs.paymentsIntegration.model.StudentOrder;
import com.paymentsorgs.paymentsIntegration.repo.StudentOrderRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

@Service
public class StudentService {
	
	
	@Autowired
	private StudentOrderRepo studentrepo;
	
	@Value("${razorpay.key}")
	private String razorPayKey;
	
	
	@Value("${razorpay.secret}")//it is used to read the property from property file
	private String razorPaySecret;
	
	private RazorpayClient client;
	
	public StudentOrder createOrder(StudentOrder order) throws RazorpayException {
		
		JSONObject orderReq=new JSONObject();
		
		orderReq.put("amount", order.getAmount()*100);
		orderReq.put("currency","INR");
		orderReq.put("receipt", order.getEmail());
		this.client=new RazorpayClient(razorPayKey,razorPaySecret);
		
				
		Order razorPayOrder=client.orders.create(orderReq);
		
		System.out.println(razorPayOrder);
		
		order.setRazorpayOrderId(razorPayOrder.get("id"));
		
		order.setOrderStatus(razorPayOrder.get("status"));
		
		studentrepo.save(order);
		return order;
		
	}
	
	public StudentOrder updateOrder(Map<String, String> responsePayLoad) {
	    try {
	        JSONObject options = new JSONObject();
	        options.put("razorpay_order_id", responsePayLoad.get("razorpay_order_id"));
	        options.put("razorpay_payment_id", responsePayLoad.get("razorpay_payment_id"));
	        options.put("razorpay_signature", responsePayLoad.get("razorpay_signature"));

	        boolean isValid = Utils.verifyPaymentSignature(options, razorPaySecret);

	        StudentOrder order = studentrepo.findByRazorpayOrderId(responsePayLoad.get("razorpay_order_id"));
	        if (isValid) {
	            order.setOrderStatus("Payment completed");
	        } else {
	            order.setOrderStatus("Payment failed - Signature mismatch");
	        }
	        return studentrepo.save(order);
	    } catch (Exception e) {
	        throw new RuntimeException("Payment verification failed", e);
	    }
	}

	
}
