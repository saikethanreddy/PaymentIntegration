package com.paymentsorgs.paymentsIntegration.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.paymentsorgs.paymentsIntegration.model.StudentOrder;
import com.paymentsorgs.paymentsIntegration.service.StudentService;
import com.razorpay.RazorpayException;

@Controller
public class StudentController {
	
	
	
	@Autowired
	private StudentService service;
	
	@GetMapping("/")
	public String init() {
		return "index";
	}
	
	@PostMapping(value="/create-order", produces="application/json")
	@ResponseBody
	public ResponseEntity<StudentOrder> createOrder(@RequestBody StudentOrder sutdentOrder) throws RazorpayException{
		StudentOrder createdOrder=service.createOrder(sutdentOrder);
		return new ResponseEntity<>(createdOrder,HttpStatus.CREATED);
	}
	@PostMapping("/payment-callback")
	@ResponseBody
	public String handlePaymentCallback(@RequestBody Map<String,String> respPayLoad) { 
		System.out.println(respPayLoad);
		StudentOrder updateorder=service.updateOrder(respPayLoad);
		return "success";
	}
	
}
