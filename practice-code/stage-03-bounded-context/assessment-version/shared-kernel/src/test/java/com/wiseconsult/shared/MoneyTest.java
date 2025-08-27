package com.wiseconsult.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

/**
 * Money值对象测试用例
 * 
 * 这个测试类演示了如何测试DDD值对象的各个方面：
 * 1. 不可变性验证
 * 2. 值相等性验证  
 * 3. 业务规则验证
 * 4. 边界条件测试
 * 
 * 学习者可以参考这个测试类来验证自己的Money实现是否正确
 */
@DisplayName("Money值对象测试")
class MoneyTest {

    @Test
    @DisplayName("应该能够创建有效的Money对象")
    void shouldCreateValidMoney() {
        // Given
        BigDecimal amount = new BigDecimal("100.50");
        String currency = "CNY";
        
        // When
        Money money = Money.of(amount, currency);
        
        // Then
        assertNotNull(money);
        assertEquals(amount, money.getAmount());
        assertEquals(currency, money.getCurrency());
    }

    @Test
    @DisplayName("相同金额和币种的Money对象应该相等")
    void shouldBeEqualWhenSameAmountAndCurrency() {
        // Given
        Money money1 = Money.of(new BigDecimal("100.00"), "CNY");
        Money money2 = Money.of(new BigDecimal("100.00"), "CNY");
        
        // When & Then
        assertEquals(money1, money2);
        assertEquals(money1.hashCode(), money2.hashCode());
    }

    @Test
    @DisplayName("不同金额的Money对象不应该相等")
    void shouldNotBeEqualWhenDifferentAmount() {
        // Given
        Money money1 = Money.of(new BigDecimal("100.00"), "CNY");
        Money money2 = Money.of(new BigDecimal("200.00"), "CNY");
        
        // When & Then
        assertNotEquals(money1, money2);
    }

    @Test
    @DisplayName("不同币种的Money对象不应该相等")
    void shouldNotBeEqualWhenDifferentCurrency() {
        // Given
        Money money1 = Money.of(new BigDecimal("100.00"), "CNY");
        Money money2 = Money.of(new BigDecimal("100.00"), "USD");
        
        // When & Then
        assertNotEquals(money1, money2);
    }

    @Test
    @DisplayName("应该能够正确执行加法运算")
    void shouldAddCorrectly() {
        // Given
        Money money1 = Money.of(new BigDecimal("100.50"), "CNY");
        Money money2 = Money.of(new BigDecimal("50.30"), "CNY");
        
        // When
        Money result = money1.add(money2);
        
        // Then
        assertEquals(new BigDecimal("150.80"), result.getAmount());
        assertEquals("CNY", result.getCurrency());
        
        // 验证不可变性：原对象不应该被修改
        assertEquals(new BigDecimal("100.50"), money1.getAmount());
        assertEquals(new BigDecimal("50.30"), money2.getAmount());
    }

    @Test
    @DisplayName("应该能够正确执行减法运算")
    void shouldSubtractCorrectly() {
        // Given
        Money money1 = Money.of(new BigDecimal("100.50"), "CNY");
        Money money2 = Money.of(new BigDecimal("30.20"), "CNY");
        
        // When
        Money result = money1.subtract(money2);
        
        // Then
        assertEquals(new BigDecimal("70.30"), result.getAmount());
        assertEquals("CNY", result.getCurrency());
    }

    @Test
    @DisplayName("应该能够正确执行乘法运算")
    void shouldMultiplyCorrectly() {
        // Given
        Money money = Money.of(new BigDecimal("25.50"), "CNY");
        int multiplier = 3;
        
        // When
        Money result = money.multiply(multiplier);
        
        // Then
        assertEquals(new BigDecimal("76.50"), result.getAmount());
        assertEquals("CNY", result.getCurrency());
    }

    @Test
    @DisplayName("不同币种的Money对象相加应该抛出异常")
    void shouldThrowExceptionWhenAddingDifferentCurrencies() {
        // Given
        Money cnyMoney = Money.of(new BigDecimal("100.00"), "CNY");
        Money usdMoney = Money.of(new BigDecimal("100.00"), "USD");
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> cnyMoney.add(usdMoney));
        
        assertTrue(exception.getMessage().contains("币种不一致"));
    }

    @Test
    @DisplayName("负数金额应该抛出异常")
    void shouldThrowExceptionForNegativeAmount() {
        // Given
        BigDecimal negativeAmount = new BigDecimal("-10.00");
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> Money.of(negativeAmount, "CNY"));
        
        assertTrue(exception.getMessage().contains("金额不能为负数"));
    }

    @Test
    @DisplayName("null金额应该抛出异常")
    void shouldThrowExceptionForNullAmount() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> Money.of(null, "CNY"));
        
        assertTrue(exception.getMessage().contains("金额不能为空"));
    }

    @Test
    @DisplayName("空白币种应该抛出异常")
    void shouldThrowExceptionForBlankCurrency() {
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> Money.of(new BigDecimal("100.00"), ""));
        
        assertTrue(exception.getMessage().contains("币种不能为空"));
    }

    @Test
    @DisplayName("应该正确判断金额是否为零")
    void shouldCheckIfZero() {
        // Given
        Money zeroMoney = Money.of(BigDecimal.ZERO, "CNY");
        Money nonZeroMoney = Money.of(new BigDecimal("100.00"), "CNY");
        
        // When & Then
        assertTrue(zeroMoney.isZero());
        assertFalse(nonZeroMoney.isZero());
    }

    @Test
    @DisplayName("应该正确比较金额大小")
    void shouldCompareAmounts() {
        // Given
        Money smallAmount = Money.of(new BigDecimal("50.00"), "CNY");
        Money largeAmount = Money.of(new BigDecimal("100.00"), "CNY");
        
        // When & Then
        assertTrue(largeAmount.greaterThan(smallAmount));
        assertTrue(smallAmount.lessThan(largeAmount));
        assertFalse(smallAmount.greaterThan(largeAmount));
    }

    @Test
    @DisplayName("toString方法应该返回有意义的字符串")
    void shouldReturnMeaningfulToString() {
        // Given
        Money money = Money.of(new BigDecimal("123.45"), "CNY");
        
        // When
        String result = money.toString();
        
        // Then
        assertNotNull(result);
        assertTrue(result.contains("123.45"));
        assertTrue(result.contains("CNY"));
    }

    @Test
    @DisplayName("常用币种的静态工厂方法应该正常工作")
    void shouldCreateCommonCurrencies() {
        // When
        Money cnyMoney = Money.cny(new BigDecimal("100.00"));
        Money usdMoney = Money.usd(new BigDecimal("100.00"));
        
        // Then
        assertEquals("CNY", cnyMoney.getCurrency());
        assertEquals("USD", usdMoney.getCurrency());
    }

    @Test
    @DisplayName("零值常量应该正常工作")
    void shouldProvideZeroConstants() {
        // When
        Money zeroCny = Money.ZERO_CNY;
        Money zeroUsd = Money.ZERO_USD;
        
        // Then
        assertTrue(zeroCny.isZero());
        assertTrue(zeroUsd.isZero());
        assertEquals("CNY", zeroCny.getCurrency());
        assertEquals("USD", zeroUsd.getCurrency());
    }
}