package org.naman.springbootdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringbootdemoApplication {

    public static void main(String[] args)
    {
//        SpringApplication.run(SpringbootdemoApplication.class, args);

        var orderServiceObj = new orderService(new stripePaymentService());
        orderServiceObj.placeOrder();

    }

}
