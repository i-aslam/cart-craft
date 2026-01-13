package service.cart;

import exceptions.ResourceNotFoundException;
import model.Cart;
import model.CartItem;
import model.Product;
import repository.CartItemRepository;
import repository.CartRepository;
import service.product.IProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartItemService implements ICartItemService {

    private final CartItemRepository cartItems;
    private final CartRepository carts;
    private final IProductService products;
    private final ICartService cartService;

    @Override
    public void addItemToCart(Long cartId, Long productId, int qty) {
        Cart cart = cartService.getCart(cartId);
        Product product = products.getProductById(productId);

        CartItem line = cart.getLineItems()
                .stream()
                .filter(ci -> ci.getProduct() != null && ci.getProduct().getId().equals(productId))
                .findFirst()
                .orElseGet(CartItem::new);

        if (line.getId() == null) {
            line.setCart(cart);
            line.setProduct(product);
            line.setQuantity(Math.max(qty, 1));
            line.setUnitPrice(product.getUnitPrice());
            line.refreshLineTotal();
            cart.addLineItem(line);
        } else {
            int currentQty = (line.getQuantity() == null) ? 0 : line.getQuantity();
            line.setQuantity(currentQty + Math.max(qty, 1));
            line.setUnitPrice(product.getUnitPrice());
            line.refreshLineTotal();
            cart.recalcTotal();
        }

        carts.save(cart); // cascade saves/updates items because Cart has cascade ALL
    }

    @Override
    public void removeItemFromCart(Long cartId, Long productId) {
        Cart cart = cartService.getCart(cartId);
        CartItem toRemove = getCartItem(cartId, productId);

        cart.removeLineItem(toRemove);
        carts.save(cart);
        // orphanRemoval on Cart.lineItems handles deletion
    }

    @Override
    public void updateItemQuantity(Long cartId, Long productId, int qty) {
        Cart cart = cartService.getCart(cartId);
        CartItem item = getCartItem(cartId, productId);

        int safeQty = Math.max(qty, 0);
        if (safeQty == 0) {
            cart.removeLineItem(item);
        } else {
            item.setQuantity(safeQty);
            item.setUnitPrice(item.getProduct().getUnitPrice());
            item.refreshLineTotal();
            cart.recalcTotal();
        }

        carts.save(cart);
    }

    @Override
    public CartItem getCartItem(Long cartId, Long productId) {
        Cart cart = cartService.getCart(cartId);

        return cart.getLineItems()
                .stream()
                .filter(ci -> ci.getProduct() != null && ci.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
    }
}
