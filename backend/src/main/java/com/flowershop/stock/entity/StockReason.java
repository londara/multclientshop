package com.flowershop.stock.entity;

/** Why the stock changed. Lowercase names, because the database stores them this way. */
public enum StockReason { order, cancel, restock, correction }
