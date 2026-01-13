package service.cart;

import model.CartItem;

public interface ICartItemService {
    void addItemToCart(Long cartId, Long productId, int qty);
    void removeItemFromCart(Long cartId, Long productId);
    void updateItemQuantity(Long cartId, Long productId, int qty);

    CartItem getCartItem(Long cartId, Long productId);
}
