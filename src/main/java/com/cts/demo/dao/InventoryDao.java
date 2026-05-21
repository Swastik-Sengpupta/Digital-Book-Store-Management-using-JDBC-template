package com.cts.demo.dao;

import com.cts.demo.model.Inventory;
import java.util.List;
import java.util.Optional;

public interface InventoryDao {

    boolean addInventory(Inventory inventory);

    Optional<Inventory> getInventoryByBookId(int bookId);

    List<Inventory> getAllInventory();

    int updateQuantity(int bookId, int quantity);

    int reduceStock(int bookId, int quantity);

    int deleteInventoryByBookId(int bookId);

    boolean isStockLow(int bookId);

    boolean isOutOfStock(int bookId, int orderQuantity);
}
