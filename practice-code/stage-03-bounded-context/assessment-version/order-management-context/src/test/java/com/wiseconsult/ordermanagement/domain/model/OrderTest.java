package com.wiseconsult.ordermanagement.domain.model;

import com.wiseconsult.shared.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Order聚合根测试用例
 * 
 * 这个测试类演示了如何测试复杂的业务流程和状态管理：
 * 1. 订单生命周期管理
 * 2. 状态转换验证
 * 3. 业务规则执行
 * 4. 聚合内实体协调
 * 5. 金额计算验证
 * 
 * 重点关注：
 * - 测试复杂业务流程的正确执行
 * - 验证状态机的合法转换
 * - 确保业务不变性的维护
 * - 测试聚合协调多个对象的能力
 */
@DisplayName("Order聚合根测试")
class OrderTest {

    private String customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private ShippingAddress shippingAddress;

    @BeforeEach
    void setUp() {
        customerId = "CUST_001";
        customerName = "张三";
        customerEmail = "zhangsan@example.com";
        customerPhone = "13800138000";
        shippingAddress = new ShippingAddress(
            "张三", "13800138000", 
            "北京市", "朝阳区", "三里屯街道1号", "100020"
        );
    }

    @Test
    @DisplayName("应该能够创建有效的订单")
    void shouldCreateValidOrder() {
        // When
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);

        // Then
        assertNotNull(order);
        assertNotNull(order.getId());
        assertNotNull(order.getOrderNumber());
        assertEquals(customerId, order.getCustomerId());
        assertEquals(customerName, order.getCustomerName());
        assertEquals(customerEmail, order.getCustomerEmail());
        assertEquals(customerPhone, order.getCustomerPhone());
        assertEquals(shippingAddress, order.getShippingAddress());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertNotNull(order.getCreatedAt());
        assertTrue(order.getOrderLines().isEmpty());
    }

    @Test
    @DisplayName("创建订单时应该生成唯一订单号")
    void shouldGenerateUniqueOrderNumber() {
        // When
        Order order1 = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        Order order2 = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);

        // Then
        assertNotEquals(order1.getOrderNumber(), order2.getOrderNumber());
        assertTrue(order1.getOrderNumber().startsWith("ORD"));
        assertTrue(order2.getOrderNumber().startsWith("ORD"));
    }

    @Test
    @DisplayName("应该能够添加订单明细")
    void shouldAddOrderLine() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        String productId = "PROD_001";
        String skuCode = "SKU_001";
        String productName = "iPhone 15 Pro";
        Money unitPrice = Money.cny(new BigDecimal("8999"));
        int quantity = 2;

        // When
        order.addOrderLine(productId, skuCode, productName, unitPrice, quantity);

        // Then
        assertEquals(1, order.getOrderLines().size());
        OrderLine orderLine = order.getOrderLines().get(0);
        assertEquals(productId, orderLine.getProductId());
        assertEquals(skuCode, orderLine.getSkuCode());
        assertEquals(productName, orderLine.getProductName());
        assertEquals(unitPrice, orderLine.getUnitPrice());
        assertEquals(quantity, orderLine.getQuantity());
        assertEquals(Money.cny(new BigDecimal("17998")), orderLine.getLineAmount());
    }

    @Test
    @DisplayName("相同产品的订单明细应该合并数量")
    void shouldMergeQuantityForSameProduct() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        String productId = "PROD_001";
        String skuCode = "SKU_001";
        String productName = "iPhone 15 Pro";
        Money unitPrice = Money.cny(new BigDecimal("8999"));

        // When
        order.addOrderLine(productId, skuCode, productName, unitPrice, 2);
        order.addOrderLine(productId, skuCode, productName, unitPrice, 1);

        // Then
        assertEquals(1, order.getOrderLines().size());
        OrderLine orderLine = order.getOrderLines().get(0);
        assertEquals(3, orderLine.getQuantity());
        assertEquals(Money.cny(new BigDecimal("26997")), orderLine.getLineAmount());
    }

    @Test
    @DisplayName("应该能够删除订单明细")
    void shouldRemoveOrderLine() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);
        order.addOrderLine("PROD_002", "SKU_002", "产品2", Money.cny(new BigDecimal("200")), 1);

        // When
        order.removeOrderLine("PROD_001", "SKU_001");

        // Then
        assertEquals(1, order.getOrderLines().size());
        assertFalse(order.getOrderLine("PROD_001", "SKU_001").isPresent());
        assertTrue(order.getOrderLine("PROD_002", "SKU_002").isPresent());
    }

    @Test
    @DisplayName("不应该能够删除最后一个订单明细")
    void shouldNotRemoveLastOrderLine() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> order.removeOrderLine("PROD_001", "SKU_001"));
        
        assertTrue(exception.getMessage().contains("订单至少要保留一个商品"));
    }

    @Test
    @DisplayName("应该能够确认订单")
    void shouldConfirmOrder() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);

        // When
        order.confirm();

        // Then
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertNotNull(order.getConfirmedAt());
        assertTrue(order.isInventoryReserved() == false); // 初始状态应该是未预留
    }

    @Test
    @DisplayName("确认订单前应该验证前置条件")
    void shouldValidatePreConditionsBeforeConfirm() {
        // Given - 空订单
        Order emptyOrder = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> emptyOrder.confirm());
        assertTrue(exception.getMessage().contains("订单必须包含至少一个商品"));

        // Given - 无收货地址
        Order orderWithoutAddress = Order.create(customerId, customerName, customerEmail, customerPhone, null);
        orderWithoutAddress.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);

        // When & Then
        BusinessException addressException = assertThrows(BusinessException.class,
            () -> orderWithoutAddress.confirm());
        assertTrue(addressException.getMessage().contains("订单必须指定收货地址"));
    }

    @Test
    @DisplayName("应该能够标记库存已预留")
    void shouldMarkInventoryReserved() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);
        order.confirm();

        // When
        order.markInventoryReserved();

        // Then
        assertTrue(order.isInventoryReserved());
    }

    @Test
    @DisplayName("应该能够确认支付")
    void shouldConfirmPayment() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);
        order.confirm();
        order.markInventoryReserved();
        
        String paymentId = "PAY_001";
        Money paidAmount = Money.cny(new BigDecimal("100"));

        // When
        order.confirmPayment(paymentId, paidAmount);

        // Then
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(paymentId, order.getPaymentId());
        assertNotNull(order.getPaidAt());
        assertTrue(order.isPaymentCompleted());
    }

    @Test
    @DisplayName("确认支付前应该验证前置条件")
    void shouldValidatePreConditionsBeforePayment() {
        // Given - 未确认的订单
        Order unconfirmedOrder = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        unconfirmedOrder.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> unconfirmedOrder.confirmPayment("PAY_001", Money.cny(new BigDecimal("100"))));
        assertTrue(exception.getMessage().contains("只有已确认且库存已预留的订单可以确认支付"));
    }

    @Test
    @DisplayName("应该能够发货订单")
    void shouldShipOrder() {
        // Given
        Order order = createPaidOrder();
        String trackingNumber = "SF123456789";
        String shippingCompany = "顺丰速运";
        LocalDateTime expectedDelivery = LocalDateTime.now().plusDays(3);

        // When
        order.ship(trackingNumber, shippingCompany, expectedDelivery);

        // Then
        assertEquals(OrderStatus.SHIPPED, order.getStatus());
        assertNotNull(order.getShippedAt());
        assertEquals(expectedDelivery, order.getExpectedDeliveryDate());
    }

    @Test
    @DisplayName("应该能够完成订单")
    void shouldDeliverOrder() {
        // Given
        Order order = createPaidOrder();
        order.ship("SF123456789", "顺丰速运", LocalDateTime.now().plusDays(3));
        
        LocalDateTime actualDeliveryTime = LocalDateTime.now();
        String recipient = "张三";

        // When
        order.deliver(actualDeliveryTime, recipient);

        // Then
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        assertEquals(actualDeliveryTime, order.getDeliveredAt());
    }

    @Test
    @DisplayName("应该能够取消订单")
    void shouldCancelOrder() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);
        order.confirm();
        
        String reason = "客户主动取消";

        // When
        order.cancel(reason);

        // Then
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertNotNull(order.getCancelledAt());
    }

    @Test
    @DisplayName("已发货的订单不能取消")
    void shouldNotCancelShippedOrder() {
        // Given
        Order order = createPaidOrder();
        order.ship("SF123456789", "顺丰速运", LocalDateTime.now().plusDays(3));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class,
            () -> order.cancel("测试取消"));
        assertTrue(exception.getMessage().contains("已发货的订单不能取消"));
    }

    @Test
    @DisplayName("应该正确计算订单总金额")
    void shouldCalculateTotalAmountCorrectly() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 2);
        order.addOrderLine("PROD_002", "SKU_002", "产品2", Money.cny(new BigDecimal("50")), 3);

        // When
        order.confirm(); // 确认时会计算总金额

        // Then
        Money expectedSubtotal = Money.cny(new BigDecimal("350")); // 100*2 + 50*3
        assertEquals(expectedSubtotal, order.getTotalAmount());
    }

    @Test
    @DisplayName("应该能够获取订单商品总数量")
    void shouldGetTotalQuantity() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 2);
        order.addOrderLine("PROD_002", "SKU_002", "产品2", Money.cny(new BigDecimal("50")), 3);

        // When
        int totalQuantity = order.getTotalQuantity();

        // Then
        assertEquals(5, totalQuantity);
    }

    @Test
    @DisplayName("应该能够通过产品ID和SKU代码获取订单明细")
    void shouldGetOrderLineByProductIdAndSkuCode() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        String productId = "PROD_001";
        String skuCode = "SKU_001";
        order.addOrderLine(productId, skuCode, "产品1", Money.cny(new BigDecimal("100")), 2);

        // When
        Optional<OrderLine> orderLine = order.getOrderLine(productId, skuCode);

        // Then
        assertTrue(orderLine.isPresent());
        assertEquals(productId, orderLine.get().getProductId());
        assertEquals(skuCode, orderLine.get().getSkuCode());
    }

    @Test
    @DisplayName("订单状态转换应该遵循业务规则")
    void shouldFollowStatusTransitionRules() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);

        // 待确认 -> 已确认
        order.confirm();
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        // 已确认 -> 已支付
        order.markInventoryReserved();
        order.confirmPayment("PAY_001", Money.cny(new BigDecimal("100")));
        assertEquals(OrderStatus.PAID, order.getStatus());

        // 已支付 -> 已发货
        order.ship("SF123456", "顺丰", LocalDateTime.now().plusDays(3));
        assertEquals(OrderStatus.SHIPPED, order.getStatus());

        // 已发货 -> 已送达
        order.deliver(LocalDateTime.now(), "张三");
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    @DisplayName("toString方法应该返回有意义的信息")
    void shouldReturnMeaningfulToString() {
        // Given
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);

        // When
        String result = order.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("Order"));
        assertTrue(result.contains(order.getOrderNumber()));
        assertTrue(result.contains(customerName));
        assertTrue(result.contains(OrderStatus.PENDING.name()));
    }

    private Order createPaidOrder() {
        Order order = Order.create(customerId, customerName, customerEmail, customerPhone, shippingAddress);
        order.addOrderLine("PROD_001", "SKU_001", "产品1", Money.cny(new BigDecimal("100")), 1);
        order.confirm();
        order.markInventoryReserved();
        order.confirmPayment("PAY_001", Money.cny(new BigDecimal("100")));
        return order;
    }
}