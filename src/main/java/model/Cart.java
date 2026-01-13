package model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CartItem> lineItems = new HashSet<>();

    @OneToOne
    @JoinColumn(name = "user_id")
    private User owner;

    public void addLineItem(CartItem item) {
        lineItems.add(item);
        item.setCart(this);
        recalcTotal();
    }

    public void removeLineItem(CartItem item) {
        lineItems.remove(item);
        item.setCart(null);
        recalcTotal();
    }

    public void recalcTotal() {
        BigDecimal sum = BigDecimal.ZERO;

        for (CartItem item : lineItems) {
            BigDecimal unit = item.getUnitPrice();
            int qty = item.getQuantity() != null ? item.getQuantity() : 0;

            if (unit == null || qty <= 0) {
                continue;
            }

            sum = sum.add(unit.multiply(BigDecimal.valueOf(qty)));
        }

        this.total = sum;
    }
}
