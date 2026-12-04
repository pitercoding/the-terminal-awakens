package com.terminalawakens.util.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BarsTest {

    @Test
    void fullBarOnlyAtMaximum() {
        assertEquals(10, Bars.filledCells(100, 100, 10));
        assertEquals(9, Bars.filledCells(99, 100, 10));
    }

    @Test
    void emptyBarOnlyAtZero() {
        assertEquals(0, Bars.filledCells(0, 100, 10));
        assertEquals(1, Bars.filledCells(1, 100, 10));
    }

    @Test
    void halfIsHalf() {
        assertEquals(5, Bars.filledCells(50, 100, 10));
    }

    @Test
    void invalidValuesGiveEmptyBar() {
        assertEquals(0, Bars.filledCells(5, 0, 10));
        assertEquals(0, Bars.filledCells(-5, 100, 10));
        assertEquals(0, Bars.filledCells(5, 100, 0));
    }

    @Test
    void currentAboveMaxStaysFull() {
        assertEquals(10, Bars.filledCells(150, 100, 10));
    }

    @Test
    void unicodeBar() {
        assertEquals("[██████░░░░]", Bars.plain(60, 100, 10, true));
    }

    @Test
    void asciiBar() {
        assertEquals("[###-------]", Bars.plain(30, 100, 10, false));
    }
}
