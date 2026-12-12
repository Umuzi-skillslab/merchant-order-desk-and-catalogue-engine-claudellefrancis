
package com.PayNestApplication.app;

import com.PayNestApplication.domain.Customer;
import com.PayNestApplication.domain.Order;
import com.PayNestApplication.domain.Product;
import com.PayNestApplication.payment.PaymentMethod;
import com.PayNestApplication.payment.PayflexPayment;
import java.math.BigDecimal;

public class PayNestApplication {

    public static void main(String[] args) {

        Customer customer = new Customer(
                101,
                "Claudelle Francis",
                "claudellefrancis@umuzi.org"
        );

        Product monitor = new Product(01, "Monitor", new BigDecimal("5000"));
        Product iPad = new Product(02, "iPad", new BigDecimal("15000"));
        Product keyboard = new Product(03, "Keyboard", new BigDecimal("500"));

        Order order = new Order(001, customer);

        order.addItem(monitor, 1);
        order.addItem(iPad, 4);
        order.addItem(keyboard, 3);

        order.printSummary();

        PaymentMethod paymentMethod = new PayflexPayment(20000);

        order.checkout(paymentMethod);
    }
}
