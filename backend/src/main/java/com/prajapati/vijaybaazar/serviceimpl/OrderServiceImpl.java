package com.prajapati.vijaybaazar.serviceimpl;

import com.prajapati.vijaybaazar.service.OrderService;
import com.prajapati.vijaybaazar.dto.*;
import com.prajapati.vijaybaazar.entity.*;
import com.prajapati.vijaybaazar.repository.*;
import com.prajapati.vijaybaazar.service.PaymentService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final PaymentService paymentService;

    // Safe double
    private double safeDouble(Double v) {
        return v == null ? 0.0 : v;
    }

    // Safe string
    private String safeString(String s) {
        return (s == null) ? "" : s;
    }

    // ---------------------------------------------------------------
    // PLACE ORDER (FROM FRONTEND)
    // ---------------------------------------------------------------
    @Override
    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO request) {

        if (request.getUserId() == null)
            throw new RuntimeException("UserId missing");

        if (request.getItems() == null || request.getItems().isEmpty())
            throw new RuntimeException("Cart is empty");

        // SAFE CALCULATION
        double total = request.getItems().stream()
                .mapToDouble(i -> safeDouble(i.getPrice()) * i.getQuantity())
                .sum();

        if (total <= 0)
            throw new RuntimeException("Cart contains invalid product pricing");

        request.setTotalAmount(total);

        // SAVE ORDER
        Order order = Order.builder()
                .userId(request.getUserId())
                .customerName(safeString(request.getCustomerName()))
                .customerEmail(safeString(request.getCustomerEmail()))
                .customerPhone(safeString(request.getCustomerPhone()))
                .shippingAddress(safeString(request.getShippingAddress()))
                .grandTotal(total)
                .status("PENDING")
                .build();

        List<OrderItem> items = request.getItems().stream()
                .map(i -> OrderItem.builder()
                        .order(order)
                        .productId(i.getProductId())
                        .productName(safeString(i.getProductName()))
                        .price(safeDouble(i.getPrice()))
                        .quantity(i.getQuantity())
                        .totalPrice(safeDouble(i.getPrice()) * i.getQuantity())
                        .build()
                ).collect(Collectors.toList());

        order.setItems(items);
        orderRepository.save(order);

        // CLEAR CART
        cartRepository.findByUserId(request.getUserId()).ifPresent(c -> {
            c.getItems().clear();
            cartRepository.save(c);
        });

        // CREATE CASHFREE PAYMENT ORDER
        var cf = paymentService.createCashfreeOrder(
                order.getId(),
                total,
                safeString(order.getCustomerName()),
                safeString(order.getCustomerEmail()),
                safeString(order.getCustomerPhone())
        );

        order.setCfOrderId(cf.getCfOrderId());
        order.setPaymentLink(cf.getPaymentLink());
        order.setPaymentSessionId(cf.getPaymentSessionId());
        order.setStatus("PENDING");
        orderRepository.save(order);

        return mapToDto(order);
    }


    // ---------------------------------------------------------------
    // PLACE ORDER USING USER ID DIRECTLY
    // ---------------------------------------------------------------
    @Override
    @Transactional
    public OrderResponseDTO placeOrder(Long userId) {

        var cartOpt = cartRepository.findByUserId(userId);
        if (cartOpt.isEmpty())
            throw new RuntimeException("Cart not found");

        var cart = cartOpt.get();

        if (cart.getItems().isEmpty())
            throw new RuntimeException("Your cart is empty");

        double total = cart.getItems().stream()
                .mapToDouble(i -> safeDouble(i.getProduct().getPrice()) * i.getQuantity())
                .sum();

        if (total <= 0)
            throw new RuntimeException("Invalid product pricing in cart");

        OrderRequestDTO r = new OrderRequestDTO();
        r.setUserId(userId);
        r.setTotalAmount(total);

        r.setItems(cart.getItems().stream().map(i ->
                CartItemDTO.builder()
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .price(i.getProduct().getPrice())
                        .quantity(i.getQuantity())
                        .totalPrice(safeDouble(i.getProduct().getPrice()) * i.getQuantity())
                        .build()
        ).collect(Collectors.toList()));

        // Guest fallback
        r.setCustomerEmail("guest@example.com");
        r.setCustomerName("Guest");
        r.setCustomerPhone("9999999999");
        r.setShippingAddress("NA");

        return placeOrder(r);
    }


    // ---------------------------------------------------------------
    // GET ORDER BY ID
    // ---------------------------------------------------------------
    @Override
    public OrderResponseDTO getOrder(Long id) {
        return orderRepository.findById(id)
                .map(this::mapToDto)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Override
    public List<OrderResponseDTO> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponseDTO updateOrderStatus(Long id, String status) {
        var o = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        o.setStatus(status);
        orderRepository.save(o);
        return mapToDto(o);
    }


    // ---------------------------------------------------------------
    // DTO MAPPER
    // ---------------------------------------------------------------
    private OrderResponseDTO mapToDto(Order order) {

        var items = order.getItems().stream().map(oi ->
                CartItemDTO.builder()
                        .productId(oi.getProductId())
                        .productName(safeString(oi.getProductName()))
                        .price(safeDouble(oi.getPrice()))
                        .quantity(oi.getQuantity())
                        .totalPrice(safeDouble(oi.getTotalPrice()))
                        .build()
        ).collect(Collectors.toList());

        return OrderResponseDTO.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(items)
                .grandTotal(order.getGrandTotal())
                .paymentLink(order.getPaymentLink())
                .build();
    }
}
