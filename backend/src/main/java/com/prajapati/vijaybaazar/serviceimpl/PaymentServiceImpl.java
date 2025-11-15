package com.prajapati.vijaybaazar.serviceimpl;

import com.prajapati.vijaybaazar.service.PaymentService;
import com.prajapati.vijaybaazar.dto.CashfreeOrderResponseDTO;
import com.prajapati.vijaybaazar.entity.Order;
import com.prajapati.vijaybaazar.repository.OrderRepository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${cashfree.api.url}") private String cashfreeApiUrl;
    @Value("${cashfree.client.id}") private String clientId;
    @Value("${cashfree.client.secret}") private String clientSecret;
    @Value("${cashfree.api.version}") private String apiVersion;

    private static final String CREATE_ORDER_PATH = "/orders";

    // 🔥 Helper - ensures no null in Cashfree payload
    private String safe(Object v) {
        return v == null ? "" : String.valueOf(v);
    }

    @Override
    @Transactional
    public CashfreeOrderResponseDTO createCashfreeOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        Double amount = order.getGrandTotal() == null ? 0.0 : order.getGrandTotal();

        if (amount <= 0) {
            throw new RuntimeException("Invalid order amount: " + amount);
        }

        return createOrderInCashfree(
                orderId,
                amount,
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getCustomerPhone(),
                order
        );
    }

    @Override
    @Transactional
    public CashfreeOrderResponseDTO createCashfreeOrder(Long orderId,
                                                        Double amount,
                                                        String customerName,
                                                        String customerEmail,
                                                        String customerPhone) {

        if (amount == null || amount <= 0) {
            throw new RuntimeException("Invalid amount from FE: " + amount);
        }

        return createOrderInCashfree(orderId, amount, customerName, customerEmail, customerPhone, null);
    }

    private CashfreeOrderResponseDTO createOrderInCashfree(Long orderId,
                                                           Double amount,
                                                           String customerName,
                                                           String customerEmail,
                                                           String customerPhone,
                                                           Order orderRef) {
        try {
            double cleanAmount = amount == null ? 0.0 : amount;

            if (cleanAmount <= 0) {
                throw new RuntimeException("Amount cannot be zero: " + cleanAmount);
            }

            // 🔥 FIX — Generate unique ID every time
            String uniqueOrderId = "VBZ-" + orderId + "-" + System.currentTimeMillis();

            // -------------------------------
            // 🔥 BUILD CASHFREE PAYLOAD SAFELY
            // -------------------------------
            Map<String, Object> payload = new HashMap<>();
            payload.put("order_id", uniqueOrderId);
            payload.put("order_amount", cleanAmount);
            payload.put("order_currency", "INR");

            Map<String, Object> customer = new HashMap<>();
            customer.put("customer_id", "user_" + orderId);
            customer.put("customer_name", safe(customerName));
            customer.put("customer_email", safe(customerEmail));
            customer.put("customer_phone", safe(customerPhone));

            payload.put("customer_details", customer);

            Map<String, Object> meta = new HashMap<>();
            meta.put("notify_url", "https://your-backend-domain.com/api/payments/webhook");
            payload.put("order_meta", meta);

            // -------------------------------
            // HEADERS
            // -------------------------------
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-client-id", clientId);
            headers.set("x-client-secret", clientSecret);
            headers.set("x-api-version", apiVersion);

            HttpEntity<Map<String, Object>> req = new HttpEntity<>(payload, headers);

            ResponseEntity<String> res = rest.exchange(
                    cashfreeApiUrl + CREATE_ORDER_PATH,
                    HttpMethod.POST,
                    req,
                    String.class
            );

            if (!res.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Cashfree failed: " + res.getBody());
            }

            // -------------------------------
            // PARSE RESPONSE
            // -------------------------------
            JsonNode root = mapper.readTree(res.getBody());
            JsonNode data = root.has("data") ? root.get("data") : root;

            String cfOrderId = data.path("order_id").asText(null);
            String token = data.path("order_token").asText(null);
            String paymentLink = data.path("payment_link").asText(null);

            if (cfOrderId == null || token == null) {
                throw new RuntimeException("Invalid Cashfree response");
            }

            // -------------------------------
            // SAVE ORDER TO DB
            // -------------------------------
            if (orderRef != null) {
                orderRef.setCfOrderId(cfOrderId);
                orderRef.setPaymentSessionId(token);
                orderRef.setPaymentLink(paymentLink);
                orderRef.setStatus("PENDING");
                orderRepository.save(orderRef);
            }

            return CashfreeOrderResponseDTO.builder()
                    .orderId(orderId)
                    .userId(orderRef != null ? orderRef.getUserId() : null)
                    .cfOrderId(cfOrderId)
                    .paymentSessionId(token)
                    .paymentLink(paymentLink)
                    .grandTotal(cleanAmount)
                    .status("PENDING")
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to create Cashfree order: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void handleWebhook(String payload, String signatureHeader) {
        try {
            JsonNode root = mapper.readTree(payload);
            JsonNode data = root.has("data") ? root.get("data") : root;

            JsonNode orderNode = data.has("order") ? data.get("order") : data;

            String cfOrderId = orderNode.path("order_id").asText(null);
            String status = orderNode.path("order_status").asText("UNKNOWN");

            if (cfOrderId == null) return;

            List<Order> list = orderRepository.findByCfOrderId(cfOrderId);
            if (list.isEmpty()) return;

            Order order = list.get(0);
            order.setStatus(status.toUpperCase());
            orderRepository.save(order);

        } catch (Exception e) {
            System.out.println("Webhook error: " + e.getMessage());
        }
    }

    @Override
    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found " + orderId));
    }
}
