package org.naman.springbootdemo;

public class paypalPayment implements PaymentService{

    @Override
    public void processPayment(double amount) {

        System.out.println("paypal");

        System.out.println("amount"+ amount);
    }
}
