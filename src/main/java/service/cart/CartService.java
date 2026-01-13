package service.cart;

import exceptions.ResourceNotFoundException;
import model.Cart;
import repository.CartItemRepository;
import repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartService implements ICartService {

    private final CartRepository carts;
    private final CartItemRepository cartItems;

    @Override
    public Cart getCart(Long cartId) {
        Cart cart = carts.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        cart.recalcTotal();
        return carts.save(cart);
    }

    @Transactional
    @Override
    public void clearCart(Long cartId) {
        Cart cart = carts.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        cartItems.deleteAllByCart_Id(cartId);
        cart.getLineItems().clear();
        cart.setTotal(BigDecimal.ZERO);

        carts.save(cart);
    }

    @Override
    public BigDecimal getTotalPrice(Long cartId) {
        return getCart(cartId).getTotal();
    }

    @Override
    public Long initializeNewCart() {
        Cart fresh = new Cart();           // JPA will generate the ID
        fresh.setTotal(BigDecimal.ZERO);
        return carts.save(fresh).getId();
    }

    @Override
    public Cart getCartByUserId(Long userId) {
        return carts.findByOwner_Id(userId);
    }
}
