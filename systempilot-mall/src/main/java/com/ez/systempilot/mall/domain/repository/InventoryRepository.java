package com.ez.systempilot.mall.domain.repository;

public interface InventoryRepository {

    int stockOf(Long skuId);

    /**
     * 预扣库存，要求库存足够时才扣减。
     * 
     * @return true 表示扣减成功；false 表示库存不足
     */
    boolean reserve(Long skuId, int quantity);
}
