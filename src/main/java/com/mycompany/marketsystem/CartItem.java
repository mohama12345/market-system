package com.mycompany.marketsystem;

import java.math.BigDecimal;

public record CartItem(Product product, int quantity) {
    public BigDecimal total() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}