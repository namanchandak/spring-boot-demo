package org.naman.springbootdemo;

public class stripePaymentService implements PaymentService {
    @Override
    public void processPayment(double amount)
    {
        System.out.println("stripe");

        System.out.println("amount "+ amount);
    }
}
