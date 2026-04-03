package org.naman.springbootdemo;

public class orderService {
    public void placeOrder(){
        var paymentService = new stripePaymentService();
        paymentService.processPayment(1000);
    }
}
