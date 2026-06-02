package com.smartledger.app;

import com.smartledger.app.util.MoneyUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MoneyUtilsTest {
    @Test
    public void yuanToCents_convertsDecimalAmount() {
        assertEquals(2550, MoneyUtils.yuanToCents("25.50"));
    }

    @Test
    public void centsToPlainYuan_formatsTwoDecimals() {
        assertEquals("25.50", MoneyUtils.centsToPlainYuan(2550));
    }

    @Test(expected = IllegalArgumentException.class)
    public void yuanToCents_rejectsZero() {
        MoneyUtils.yuanToCents("0");
    }
}
