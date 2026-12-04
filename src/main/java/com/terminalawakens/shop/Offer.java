package com.terminalawakens.shop;

/**
 * Something for sale and its price in gold.
 */
public record Offer<T>(T product, int price) {
}
