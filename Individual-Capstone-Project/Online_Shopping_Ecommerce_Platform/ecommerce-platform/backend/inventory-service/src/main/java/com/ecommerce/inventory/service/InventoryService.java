package com.ecommerce.inventory.service;

import com.ecommerce.common.entity.Inventory;
import com.ecommerce.common.entity.Product;
import com.ecommerce.common.event.OrderCreatedEvent;
import com.ecommerce.common.exception.InsufficientStockException;
import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.inventory.dto.InventoryDtos.*;
import com.ecommerce.inventory.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional(readOnly = true)
    public List<InventoryDto> getAllInventory() {
        return inventoryRepository.findAllWithProduct().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public InventoryDto getByProductId(Long productId) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found for product id: " + productId));
        return toDto(inv);
    }

    public int getAvailableQuantity(Long productId) {
        return inventoryRepository.findByProductId(productId)
                .map(Inventory::getQuantityAvailable)
                .orElse(0);
    }

    public boolean hasSufficientStock(Long productId, int quantity) {
        return getAvailableQuantity(productId) >= quantity;
    }

    public void validateAvailability(Long productId, String productName, int requestedQty) {
        int available = getAvailableQuantity(productId);
        if (available < requestedQty) {
            throw new InsufficientStockException(
                    "Insufficient stock for '" + productName + "'. Available: " + available + ", Requested: " + requestedQty);
        }
    }

    @Transactional
    public Inventory initializeInventory(Product product, int initialQuantity, int reorderLevel) {
        Inventory inv = inventoryRepository.findByProductId(product.getId()).orElseGet(() -> {
            Inventory created = new Inventory();
            created.setProduct(product);
            return created;
        });
        inv.setQuantityAvailable(Math.max(0, initialQuantity));
        inv.setReorderLevel(Math.max(0, reorderLevel));
        return inventoryRepository.save(inv);
    }

    /**
     * Concurrency-safe stock deduction using pessimistic write locking (SELECT ... FOR UPDATE).
     * Never allows negative stock.
     */
    @Transactional
    public void deductStock(Long productId, String productName, int quantity) {
        Inventory inv = inventoryRepository.findByProductIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productName));
        if (inv.getQuantityAvailable() < quantity) {
            throw new InsufficientStockException(
                    "Insufficient stock for '" + productName + "'. Available: " + inv.getQuantityAvailable()
                            + ", Requested: " + quantity);
        }
        int updated = inv.getQuantityAvailable() - quantity;
        inv.setQuantityAvailable(updated);
        inventoryRepository.save(inv);
        log.info("Stock deducted: productId={} name={} deducted={} remaining={}",
                productId, productName, quantity, updated);
    }

    /**
     * Restores stock when an eligible order is cancelled.
     */
    @Transactional
    public void restoreStock(Long productId, int quantity) {
        Inventory inv = inventoryRepository.findByProductIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product id: " + productId));
        inv.setQuantityAvailable(inv.getQuantityAvailable() + quantity);
        inventoryRepository.save(inv);
        log.info("Stock restored: productId={} restored={} newQty={}",
                productId, quantity, inv.getQuantityAvailable());
    }

    @Transactional
    public InventoryDto updateInventory(Long productId, UpdateInventoryRequest request) {
        Inventory inv = inventoryRepository.findByProductIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory record not found for product id: " + productId));
        inv.setQuantityAvailable(request.quantityAvailable());
        if (request.reorderLevel() != null) {
            inv.setReorderLevel(request.reorderLevel());
        }
        Inventory saved = inventoryRepository.save(inv);
        log.info("Admin updated inventory: productId={} qty={}", productId, saved.getQuantityAvailable());
        return toDto(saved);
    }

    @EventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("[InventoryService Listener] Received OrderCreatedEvent for order={} with {} items",
                event.orderNumber(), event.items().size());
    }

    private InventoryDto toDto(Inventory inv) {
        Product p = inv.getProduct();
        return new InventoryDto(
                inv.getId(),
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getCategory() != null ? p.getCategory().getName() : "",
                inv.getQuantityAvailable(),
                inv.getReservedQuantity(),
                inv.getReorderLevel(),
                inv.getQuantityAvailable() <= inv.getReorderLevel(),
                inv.getUpdatedAt()
        );
    }
}
