package model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(nullable = false)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal lineTotal = BigDecimal.ZERO;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "cart_id")
    private Cart cart;

    /**
     * Recalculate the line total safely.
     * Call this whenever quantity or unitPrice changes.
     */
    public void refreshLineTotal() {
        int qty = (quantity == null) ? 0 : quantity;
        BigDecimal price = (unitPrice == null) ? BigDecimal.ZERO : unitPrice;

        this.lineTotal = price.multiply(BigDecimal.valueOf(qty));
    }
}
