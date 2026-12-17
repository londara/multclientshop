package com.flowershop.checkout.service;

import com.flowershop.checkout.dto.OrderPlacedResponse;
import com.flowershop.checkout.dto.PlaceOrderRequest;
import com.flowershop.common.ApiException;
import com.flowershop.common.ShopTime;
import com.flowershop.customer.repository.CustomerRepository;
import com.flowershop.customer.service.PhoneNumber;
import com.flowershop.order.entity.Order;
import com.flowershop.order.entity.OrderHistory;
import com.flowershop.order.entity.OrderItem;
import com.flowershop.order.entity.OrderStatus;
import com.flowershop.order.repository.OrderHistoryRepository;
import com.flowershop.order.repository.OrderRepository;
import com.flowershop.product.entity.ProductVariant;
import com.flowershop.product.repository.ProductVariantRepository;
import com.flowershop.settings.entity.DeliverySlot;
import com.flowershop.settings.repository.DeliverySlotRepository;
import com.flowershop.settings.repository.ShopSettingsRepository;
import com.flowershop.stock.service.StockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.stream.Collectors;

@Service
public class CheckoutService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final OrderRepository orders;
    private final OrderHistoryRepository history;
    private final ProductVariantRepository variants;
    private final StockService stock;
    private final CustomerRepository customers;
    private final ShopSettingsRepository settings;
    private final DeliverySlotRepository slots;
    private final ShopTime time;

    public CheckoutService(OrderRepository orders, OrderHistoryRepository history,
                           ProductVariantRepository variants, StockService stock,
                           CustomerRepository customers, ShopSettingsRepository settings,
                           DeliverySlotRepository slots, ShopTime time) {
        this.orders = orders;
        this.history = history;
        this.variants = variants;
        this.stock = stock;
        this.customers = customers;
        this.settings = settings;
        this.slots = slots;
        this.time = time;
    }

    /** Everything in this method is saved together, or nothing is saved. */
    @Transactional
    public OrderPlacedResponse placeOrder(PlaceOrderRequest req) {

        // 1. Same checkout sent twice: return the first order
        var existing = orders.findByCheckoutKey(req.checkoutKey());
        if (existing.isPresent()) return OrderPlacedResponse.of(existing.get());

        // 2. Check the phone number, date and delivery time
        String phone = PhoneNumber.standardize(req.phone());
        DeliverySlot slot = slots.findById(req.deliverySlotId())
                .filter(s -> s.isAvailable(req.deliveryDate(), time.now()))
                .orElseThrow(() -> ApiException.conflict("SLOT_UNAVAILABLE", "សូមជ្រើសរើសម៉ោងដឹកជញ្ជូនផ្សេង"));

        // 3. Read names and prices from the database, never from the browser
        var order = new Order(req, phone, slot, orders.nextOrderNumber(), newTrackingCode());
        addItems(order, req);

        // 4. Calculate the totals. The customer must have seen the same total
        long subtotal = order.getItems().stream().mapToLong(OrderItem::getLineTotalCents).sum();
        order.setTotals(OrderTotals.of(subtotal, settings.get()));
        if (order.getTotalCents() != req.expectedTotalCents())
            throw ApiException.conflict("TOTAL_CHANGED", "តម្លៃបានផ្លាស់ប្តូរ សូមពិនិត្យចំនួនសរុបថ្មី");

        // 5. Take the stock. If one item is sold out, the whole order is undone
        for (OrderItem item : order.getItems()) {
            if (!stock.take(item.getVariantId(), item.getQuantity()))
                throw ApiException.conflict("OUT_OF_STOCK",
                        item.getProductName() + " (" + item.getSizeName() + ") មិនមានស្តុកគ្រប់គ្រាន់ទេ");
        }

        // 6. Save the customer, order, history and stock records
        customers.saveByPhone(req.name().strip(), phone, req.address().strip());
        order.setCustomer(customers.findByPhone(phone).orElseThrow().getId());
        orders.save(order);
        history.save(new OrderHistory(order.getId(), null, OrderStatus.pending, null));
        order.getItems().forEach(i ->
                stock.recordTaken(i.getVariantId(), i.getQuantity(), order.getId(), null));
        return OrderPlacedResponse.of(order);
    }

    private void addItems(Order order, PlaceOrderRequest req) {
        var quantities = Quantities.of(req.items());
        var found = variants.findWithProduct(quantities.keySet()).stream()
                .collect(Collectors.toMap(ProductVariant::getId, v -> v));
        quantities.forEach((variantId, quantity) -> {
            ProductVariant variant = found.get(variantId);
            if (variant == null || !variant.isOnSale())
                throw ApiException.conflict("ITEM_UNAVAILABLE", "មានទំនិញមួយឈប់លក់ហើយ");
            order.addItem(variant, quantity);
        });
    }

    private static String newTrackingCode() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
