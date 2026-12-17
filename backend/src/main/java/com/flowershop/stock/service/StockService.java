package com.flowershop.stock.service;

import com.flowershop.common.ApiException;
import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.common.Texts;
import com.flowershop.product.repository.ProductVariantRepository;
import com.flowershop.redis.ShopCache;
import com.flowershop.redis.SoldOutMarks;
import com.flowershop.stock.dto.StockMovementResponse;
import com.flowershop.stock.dto.StockRequest;
import com.flowershop.stock.dto.StockResponse;
import com.flowershop.stock.entity.StockMovement;
import com.flowershop.stock.entity.StockReason;
import com.flowershop.stock.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The only place that changes stock. Every change is also recorded. */
@Service
public class StockService {
    private final ProductVariantRepository variants;
    private final StockMovementRepository movements;
    private final SoldOutMarks soldOut;
    private final ShopCache cache;

    public StockService(ProductVariantRepository variants, StockMovementRepository movements,
                        SoldOutMarks soldOut, ShopCache cache) {
        this.variants = variants;
        this.movements = movements;
        this.soldOut = soldOut;
        this.cache = cache;
    }

    /** Takes stock for an order. Returns false if not enough is left. */
    @Transactional
    public boolean take(long variantId, int quantity) {
        if (variants.changeStock(variantId, -quantity) == 1) return true;
        if (variants.stockOf(variantId) == 0) soldOut.mark(variantId);
        return false;
    }

    @Transactional
    public void recordTaken(long variantId, int quantity, long orderId, String note) {
        movements.save(new StockMovement(variantId, orderId, -quantity, StockReason.order, note));
    }

    /** Gives stock back when an order is cancelled. */
    @Transactional
    public void giveBack(long variantId, int quantity, long orderId, String note) {
        variants.changeStock(variantId, quantity);
        movements.save(new StockMovement(variantId, orderId, quantity, StockReason.cancel, note));
        stockCameBack(variantId);
    }

    public boolean wasGivenBack(long variantId, long orderId) {
        return movements.totalForOrder(orderId, variantId) == 0;
    }

    /** The admin adds new stock, or corrects a wrong number. */
    @Transactional
    public StockResponse change(long variantId, StockRequest req) {
        if (!variants.existsById(variantId)) throw ApiException.notFound("ទំហំ");
        if (req.reason() != StockReason.restock && req.reason() != StockReason.correction)
            throw ApiException.badRequest("INVALID_REASON", "មូលហេតុត្រូវតែជា restock ឬ correction");
        if (req.changeQty() == 0)
            throw ApiException.badRequest("INVALID_QUANTITY", "ចំនួនដែលប្តូរមិនអាចជាសូន្យទេ");
        if (variants.changeStock(variantId, req.changeQty()) == 0)
            throw ApiException.conflict("OUT_OF_STOCK", "ស្តុកមិនអាចតិចជាងសូន្យទេ");
        movements.save(new StockMovement(variantId, null, req.changeQty(), req.reason(), Texts.clean(req.note())));
        stockCameBack(variantId);
        return new StockResponse(variantId, variants.stockOf(variantId));
    }

    @Transactional(readOnly = true)
    public PageResponse<StockMovementResponse> history(long variantId, PageQuery page) {
        if (!variants.existsById(variantId)) throw ApiException.notFound("ទំហំ");
        return PageResponse.of(movements.findByVariant(variantId, page.unsorted()));
    }

    private void stockCameBack(long variantId) {
        soldOut.remove(variantId);
        cache.clear();
    }
}
