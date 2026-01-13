package service.order;

import dto.OrderDto;
import dto.OrderItemDto;
import enums.OrderStatus;
import exceptions.ResourceNotFoundException;
import model.Cart;
import model.CartItem;
import model.Order;
import model.OrderItem;
import model.Product;
import repository.OrderRepository;
import repository.ProductRepository;
import service.cart.ICartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService implements IOrderService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final ICartService carts;

    @Transactional
    @Override
    public Order placeOrder(Long userId) {
        Cart cart = carts.getCartByUserId(userId);
        if (cart == null) throw new ResourceNotFoundException("Cart not found for user: " + userId);

        Order order = new Order();
        order.setUser(cart.getOwner());
        order.setPlacedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.NEW);

        List<OrderItem> items = cart.getLineItems().stream().map(ci -> toOrderItem(order, ci)).toList();
        order.getItems().addAll(items);

        BigDecimal total = items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotal(total);
        order.setStatus(OrderStatus.PROCESSING);

        Order saved = orders.save(order);

        carts.clearCart(cart.getId());
        return saved;
    }

    private OrderItem toOrderItem(Order order, CartItem cartItem) {
        Product p = cartItem.getProduct();

        // reduce stock
        Integer stock = (p.getStock() == null) ? 0 : p.getStock();
        Integer qty = (cartItem.getQuantity() == null) ? 0 : cartItem.getQuantity();
        p.setStock(Math.max(stock - qty, 0));
        products.save(p);

        return new OrderItem(order, p, qty, cartItem.getUnitPrice());
    }

    @Override
    public OrderDto getOrder(Long orderId) {
        Order order = orders.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return toDto(order);
    }

    @Override
    public List<OrderDto> getUserOrders(Long userId) {
        return orders.findByUser_Id(userId).stream().map(this::toDto).toList();
    }

    private OrderDto toDto(Order order) {
        return OrderDto.builder()
                .orderId(order.getId())
                .customerId(order.getUser() != null ? order.getUser().getId() : null)
                .placedAt(order.getPlacedAt())
                .grandTotal(order.getTotal())
                .state(order.getStatus() != null ? order.getStatus().name() : null)
                .lineItems(order.getItems().stream().map(oi ->
                        OrderItemDto.builder()
                                .skuId(oi.getProduct() != null ? oi.getProduct().getId() : null)
                                .title(oi.getProduct() != null ? oi.getProduct().getTitle() : null)
                                .qty(oi.getQuantity())
                                .unitPrice(oi.getUnitPrice())
                                .build()
                ).toList())
                .build();
    }
}
