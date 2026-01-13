package controller;

import dto.OrderDto;
import exceptions.ResourceNotFoundException;
import model.Order;
import response.ApiResponse;
import service.order.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/orders")
public class OrderController {

    private final IOrderService orders;

    // POST /api/v1/orders?userId=1
    @PostMapping
    public ResponseEntity<ApiResponse> checkout(@RequestParam Long userId) {
        try {
            Order created = orders.placeOrder(userId);
            return ResponseEntity.ok(new ApiResponse("Order placed", created));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("Could not place order", e.getMessage()));
        }
    }

    // GET /api/v1/orders/{orderId}
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse> getOrder(@PathVariable Long orderId) {
        try {
            OrderDto details = orders.getOrder(orderId);
            return ResponseEntity.ok(new ApiResponse("Order retrieved", details));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    // GET /api/v1/orders/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> listUserOrders(@PathVariable Long userId) {
        try {
            List<OrderDto> history = orders.getUserOrders(userId);
            return ResponseEntity.ok(new ApiResponse("Order history retrieved", history));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}
