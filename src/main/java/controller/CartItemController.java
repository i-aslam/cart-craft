package controller;

import exceptions.ResourceNotFoundException;
import response.ApiResponse;
import service.cart.ICartItemService;
import service.cart.ICartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/cart-items")
public class CartItemController {

    private final ICartItemService cartItems;
    private final ICartService carts;

    @PostMapping
    public ResponseEntity<ApiResponse> addToCart(
            @RequestParam(required = false) Long cartId,
            @RequestParam Long productId,
            @RequestParam Integer qty
    ) {
        try {
            Long currentCartId = (cartId != null) ? cartId : carts.initializeNewCart();
            cartItems.addItemToCart(currentCartId, productId, qty);

            // Return cartId so client can store it
            return ResponseEntity.ok(
                    new ApiResponse("Added to cart", Map.of("cartId", currentCartId))
            );
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/cart/{cartId}/items/{itemId}")
    public ResponseEntity<ApiResponse> deleteLineItem(
            @PathVariable Long cartId,
            @PathVariable Long itemId
    ) {
        try {
            cartItems.removeItemFromCart(cartId, itemId);
            return ResponseEntity.ok(new ApiResponse("Item removed", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PatchMapping("/cart/{cartId}/items/{itemId}")
    public ResponseEntity<ApiResponse> changeQuantity(
            @PathVariable Long cartId,
            @PathVariable Long itemId,
            @RequestParam Integer qty
    ) {
        try {
            cartItems.updateItemQuantity(cartId, itemId, qty);
            return ResponseEntity.ok(new ApiResponse("Quantity updated", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND).body(new ApiResponse(e.getMessage(), null));
        }
    }
}
