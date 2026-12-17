package com.flowershop.order.service;

import com.flowershop.common.ApiException;
import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.common.ShopTime;
import com.flowershop.common.Texts;
import com.flowershop.order.dto.CancelOrderRequest;
import com.flowershop.order.dto.CompleteOrderRequest;
import com.flowershop.order.dto.OrderFilters;
import com.flowershop.order.dto.OrderListResponse;
import com.flowershop.order.dto.OrderResponse;
import com.flowershop.order.dto.OrderRowResponse;
import com.flowershop.order.dto.PendingCountResponse;
import com.flowershop.order.dto.RefundRequest;
import com.flowershop.order.dto.ReopenRequest;
import com.flowershop.order.entity.Order;
import com.flowershop.order.entity.OrderHistory;
import com.flowershop.order.entity.OrderItem;
import com.flowershop.order.entity.OrderStatus;
import com.flowershop.order.repository.OrderHistoryRepository;
import com.flowershop.order.repository.OrderRepository;
import com.flowershop.redis.ShopCache;
import com.flowershop.stock.service.StockService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/** Orders for the admin. Every status change is recorded in the history. */
@Service
public class AdminOrderService {
    private final OrderRepository orders;
    private final OrderHistoryRepository history;
    private final StockService stock;
    private final ShopCache cache;
    private final ShopTime time;

    public AdminOrderService(OrderRepository orders, OrderHistoryRepository history,
                             StockService stock, ShopCache cache, ShopTime time) {
        this.orders = orders;
        this.history = history;
        this.stock = stock;
        this.cache = cache;
        this.time = time;
    }

    @Transactional(readOnly = true)
    public OrderListResponse find(OrderFilters filters, PageQuery page) {
        var rows = orders.findAll(filters.toSpecification(time), page.sortedBy(Sort.by("id").descending()))
                .map(OrderRowResponse::of);
        var counts = new EnumMap<OrderStatus, Long>(OrderStatus.class);
        for (OrderStatus s : OrderStatus.values()) counts.put(s, 0L);
        orders.countEachStatus().forEach(c -> counts.put(c.status(), c.count()));
        return new OrderListResponse(PageResponse.of(rows), counts);
    }

    @Transactional(readOnly = true)
    public PendingCountResponse pendingCount() {
        return new PendingCountResponse(orders.countByStatus(OrderStatus.pending), orders.newestId());
    }

    @Transactional(readOnly = true)
    public OrderResponse findOne(long id) {
        return toResponse(orders.findById(id).orElseThrow(() -> ApiException.notFound("ការកម្ម៉ង់")));
    }

    /** Moves to preparing or delivering. Finishing has its own methods, because it needs more details. */
    @Transactional
    public OrderResponse changeStatus(long id, OrderStatus next) {
        if (next != OrderStatus.preparing && next != OrderStatus.delivering)
            throw ApiException.badRequest("INVALID_STATUS", "សូមប្រើ complete ឬ cancel ដើម្បីបញ្ចប់ការកម្ម៉ង់");
        Order order = findAndLock(id);
        move(order, next, null);
        return toResponse(order);
    }

    @Transactional
    public OrderResponse complete(long id, CompleteOrderRequest req) {
        Order order = findAndLock(id);
        String note = Texts.clean(req.note());
        if (req.cashReceivedCents() != order.getTotalCents() && note == null)
            throw ApiException.badRequest("NOTE_REQUIRED", "សូមបញ្ជាក់មូលហេតុដែលសាច់ប្រាក់ខុសពីចំនួនសរុប");
        move(order, OrderStatus.completed, note);
        order.receiveCash(req.cashReceivedCents(), note);
        cache.clear();                  // the best-selling list can change
        return toResponse(order);
    }

    @Transactional
    public OrderResponse cancel(long id, CancelOrderRequest req) {
        Order order = findAndLock(id);
        String reason = requireReason(req.reason());
        boolean hasLeftShop = order.getStatus() == OrderStatus.delivering;
        move(order, OrderStatus.cancelled, reason);
        order.cancelBecause(reason);

        // Before delivery, stock always returns. During delivery, the admin decides
        if (!hasLeftShop || req.returnStock()) {
            for (OrderItem item : sortedItems(order))
                stock.giveBack(item.getVariantId(), item.getQuantity(), id, reason);
        }
        return toResponse(order);
    }

    /** Records cash given back. The order stays completed. */
    @Transactional
    public OrderResponse refund(long id, RefundRequest req) {
        Order order = findAndLock(id);
        String reason = requireReason(req.reason());
        if (order.getStatus() != OrderStatus.completed)
            throw ApiException.conflict("INVALID_STATUS", "អាចសងប្រាក់វិញបានតែការកម្ម៉ង់ដែលបានបញ្ចប់ប៉ុណ្ណោះ");
        if (order.isRefunded())
            throw ApiException.conflict("ALREADY_REFUNDED", "ការកម្ម៉ង់នេះបានសងប្រាក់វិញរួចហើយ");
        if (req.amountCents() > order.getCashReceivedCents())
            throw ApiException.badRequest("REFUND_TOO_LARGE", "ប្រាក់សងវិញច្រើនជាងសាច់ប្រាក់ដែលបានទទួល");
        order.refund(req.amountCents(), reason);
        return toResponse(order);
    }

    /** Corrects a mistake: a finished order goes back to the status it had before. */
    @Transactional
    public OrderResponse reopen(long id, ReopenRequest req) {
        Order order = findAndLock(id);
        String reason = requireReason(req.reason());
        OrderStatus finished = order.getStatus();
        if (finished != OrderStatus.completed && finished != OrderStatus.cancelled)
            throw ApiException.conflict("INVALID_STATUS", "ការកម្ម៉ង់នេះមិនទាន់បញ្ចប់ទេ");
        if (order.isRefunded())
            throw ApiException.conflict("ALREADY_REFUNDED", "ការកម្ម៉ង់ដែលបានសងប្រាក់វិញ មិនអាចបើកឡើងវិញបានទេ");

        OrderStatus earlier = history.findFirstByOrderIdAndToStatusOrderByIdDesc(id, finished)
                .orElseThrow(() -> ApiException.notFound("ប្រវត្តិការកម្ម៉ង់")).getFromStatus();
        if (finished == OrderStatus.cancelled) takeStockAgain(order, reason);
        order.reopen(earlier);
        history.save(new OrderHistory(id, finished, earlier, reason));
        cache.clear();
        return toResponse(order);
    }

    private void takeStockAgain(Order order, String reason) {
        for (OrderItem item : sortedItems(order)) {
            if (!stock.wasGivenBack(item.getVariantId(), order.getId())) continue;
            if (!stock.take(item.getVariantId(), item.getQuantity()))
                throw ApiException.conflict("OUT_OF_STOCK",
                        item.getProductName() + " (" + item.getSizeName() + ") មិនមានស្តុកគ្រប់គ្រាន់ទេ");
            stock.recordTaken(item.getVariantId(), item.getQuantity(), order.getId(), reason);
        }
    }

    private void move(Order order, OrderStatus next, String note) {
        if (!order.getStatus().canMoveTo(next))
            throw ApiException.conflict("INVALID_STATUS",
                    "ការកម្ម៉ង់មិនអាចប្តូរពី «" + order.getStatus().khmer() + "» ទៅ «" + next.khmer() + "» បានទេ");
        history.save(new OrderHistory(order.getId(), order.getStatus(), next, note));
        order.moveTo(next);        // JPA saves this change when the transaction ends
    }

    private Order findAndLock(long id) {
        return orders.findForUpdate(id).orElseThrow(() -> ApiException.notFound("ការកម្ម៉ង់"));
    }

    /** Always the same order as checkout, so two transactions never block each other. */
    private static List<OrderItem> sortedItems(Order order) {
        return order.getItems().stream().sorted(Comparator.comparing(OrderItem::getVariantId)).toList();
    }

    private static String requireReason(String text) {
        String reason = Texts.clean(text);
        if (reason == null) throw ApiException.badRequest("REASON_REQUIRED", "សូមបញ្ចូលមូលហេតុ");
        return reason;
    }

    private OrderResponse toResponse(Order order) {
        orders.flush();         // sets the change date and author
        return OrderResponse.of(order, history.findByOrderIdOrderById(order.getId()));
    }
}
