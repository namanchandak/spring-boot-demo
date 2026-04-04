package org.naman.springbootdemo;

public class orderService {
    private PaymentService paymentService;
    public orderService(PaymentService  paymentService){
        this.paymentService = paymentService;
    }
    public void placeOrder(){
//        var paymentService = new stripePaymentService();
        paymentService.processPayment(1000);
    }
}
