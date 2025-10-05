package com.paymentsorgs.paymentsIntegration.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.paymentsorgs.paymentsIntegration.model.StudentOrder;
@Repository
public interface StudentOrderRepo extends JpaRepository<StudentOrder,Integer> {
	public StudentOrder findByRazorpayOrderId(String orderId);

}
