# 现代Java特性在DDD中的应用

## 📖 本章概览

Java语言在过去几年中经历了快速的演进，从Java 8的函数式编程特性，到Java 17的LTS版本，再到Java 21的最新特性，每一次更新都为开发者带来了更强的表达力和更简洁的代码。

这些现代Java特性与DDD的理念高度契合——它们能够帮助我们构建更加富有表达力的领域模型，更好地体现业务逻辑，并减少样板代码。让我们深入探讨如何巧妙地运用这些特性来提升DDD实践的效果。

## 🎯 学习目标

- 掌握Record类在值对象设计中的最佳实践
- 理解Sealed类在状态机建模中的应用
- 学会使用模式匹配简化业务逻辑表达
- 掌握现代集合API在领域建模中的运用
- 理解Optional在空值处理中的正确使用方式

---

## 1. Record类：值对象的完美载体

### 1.1 传统值对象的繁琐

在Java 17之前，创建一个简单的值对象需要大量的样板代码：

```java
// 传统的值对象实现
public final class Money {
    private final BigDecimal amount;
    private final Currency currency;
    
    public Money(BigDecimal amount, Currency currency) {
        this.amount = Objects.requireNonNull(amount, "Amount cannot be null");
        this.currency = Objects.requireNonNull(currency, "Currency cannot be null");
        
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public Currency getCurrency() {
        return currency;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return Objects.equals(amount, money.amount) && 
               Objects.equals(currency, money.currency);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }
    
    @Override
    public String toString() {
        return "Money{" +
                "amount=" + amount +
                ", currency=" + currency +
                '}';
    }
}
```

**问题分析**：
- 大量样板代码掩盖了业务意图
- 容易出错（忘记实现equals/hashCode）
- 维护成本高（添加字段需要修改多处）

### 1.2 Record类的优雅解决方案

Java 17的Record类为值对象提供了完美的解决方案：

```java
// 使用Record的简洁实现
public record Money(BigDecimal amount, Currency currency) {
    
    // 紧凑构造函数：验证和规范化
    public Money {
        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");
        
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        
        // 标准化金额精度
        amount = amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.HALF_UP);
    }
    
    // 业务方法：体现领域行为
    public Money add(Money other) {
        validateSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }
    
    public Money subtract(Money other) {
        validateSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currency);
    }
    
    public Money multiply(BigDecimal factor) {
        return new Money(this.amount.multiply(factor), this.currency);
    }
    
    public boolean isGreaterThan(Money other) {
        validateSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }
    
    public boolean isZero() {
        return this.amount.compareTo(BigDecimal.ZERO) == 0;
    }
    
    private void validateSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                String.format("Cannot operate on different currencies: %s and %s", 
                             this.currency, other.currency));
        }
    }
    
    // 静态工厂方法：提供便捷的创建方式
    public static Money of(BigDecimal amount, String currencyCode) {
        return new Money(amount, Currency.getInstance(currencyCode));
    }
    
    public static Money of(double amount, String currencyCode) {
        return new Money(BigDecimal.valueOf(amount), Currency.getInstance(currencyCode));
    }
    
    public static final Money ZERO_CNY = Money.of(BigDecimal.ZERO, "CNY");
    public static final Money ZERO_USD = Money.of(BigDecimal.ZERO, "USD");
}
```

**Record的优势**：
- 自动生成equals、hashCode、toString
- 天然的不可变性
- 简洁的语法，突出业务逻辑
- 编译时优化

### 1.3 复杂值对象的设计模式

#### 嵌套Record结构

```java
// 地址值对象
public record Address(
    String street,
    String city, 
    String province,
    String zipCode,
    Country country
) {
    public Address {
        Objects.requireNonNull(street, "Street is required");
        Objects.requireNonNull(city, "City is required");
        Objects.requireNonNull(province, "Province is required");
        Objects.requireNonNull(zipCode, "Zip code is required");
        Objects.requireNonNull(country, "Country is required");
        
        if (street.isBlank()) throw new IllegalArgumentException("Street cannot be blank");
        if (city.isBlank()) throw new IllegalArgumentException("City cannot be blank");
        if (!zipCode.matches("\\d{6}")) throw new IllegalArgumentException("Invalid zip code format");
    }
    
    public String getFullAddress() {
        return String.format("%s, %s, %s, %s, %s", 
                           street, city, province, zipCode, country.name());
    }
    
    public boolean isSameCity(Address other) {
        return this.city.equals(other.city) && this.province.equals(other.province);
    }
}

// 国家枚举
public enum Country {
    CHINA("CN", "中国"),
    USA("US", "美国"),
    JAPAN("JP", "日本");
    
    private final String code;
    private final String displayName;
    
    Country(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }
    
    public String getCode() { return code; }
    public String getDisplayName() { return displayName; }
}

// 客户信息值对象（组合多个Record）
public record CustomerInfo(
    PersonName name,
    Email email,
    PhoneNumber phone,
    Address address
) {
    public CustomerInfo {
        Objects.requireNonNull(name, "Name is required");
        Objects.requireNonNull(email, "Email is required");
        Objects.requireNonNull(phone, "Phone is required");
        Objects.requireNonNull(address, "Address is required");
    }
}

public record PersonName(String firstName, String lastName) {
    public PersonName {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
}

public record Email(String value) {
    public Email {
        if (value == null || !value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }
    
    public String getDomain() {
        return value.substring(value.indexOf('@') + 1);
    }
}
```

#### 值对象的业务行为

```java
// 订单项值对象：展示丰富的业务行为
public record OrderItem(
    ProductId productId,
    String productName,
    Quantity quantity,
    Money unitPrice
) {
    public OrderItem {
        Objects.requireNonNull(productId, "Product ID is required");
        Objects.requireNonNull(productName, "Product name is required");
        Objects.requireNonNull(quantity, "Quantity is required");
        Objects.requireNonNull(unitPrice, "Unit price is required");
        
        if (productName.isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
    }
    
    // 计算小计
    public Money getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity.value()));
    }
    
    // 应用折扣
    public OrderItem applyDiscount(BigDecimal discountRate) {
        if (discountRate.compareTo(BigDecimal.ZERO) < 0 || discountRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 1");
        }
        
        Money discountedPrice = unitPrice.multiply(BigDecimal.ONE.subtract(discountRate));
        return new OrderItem(productId, productName, quantity, discountedPrice);
    }
    
    // 检查是否为特定产品
    public boolean isProduct(ProductId targetProductId) {
        return this.productId.equals(targetProductId);
    }
    
    // 增加数量（返回新实例）
    public OrderItem increaseQuantity(int additionalQuantity) {
        if (additionalQuantity <= 0) {
            throw new IllegalArgumentException("Additional quantity must be positive");
        }
        
        return new OrderItem(
            productId, 
            productName, 
            quantity.add(additionalQuantity), 
            unitPrice
        );
    }
}

public record Quantity(int value) {
    public Quantity {
        if (value <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
    }
    
    public Quantity add(int additional) {
        return new Quantity(this.value + additional);
    }
    
    public Quantity subtract(int reduction) {
        int newValue = this.value - reduction;
        if (newValue <= 0) {
            throw new IllegalArgumentException("Resulting quantity must be positive");
        }
        return new Quantity(newValue);
    }
}
```

---

## 2. Sealed类：状态机的精确建模

### 2.1 传统状态机的问题

在传统Java中，状态机通常用枚举或继承来实现，但都有局限性：

```java
// 使用枚举的限制
public enum OrderStatus {
    DRAFT, CONFIRMED, PAID, SHIPPED, DELIVERED, CANCELLED;
    
    // 枚举无法携带状态特定的数据
    // 业务逻辑难以封装
}

// 使用继承的问题
public abstract class OrderStatus {
    // 子类可能在其他地方被创建，失去控制
}

public class DraftStatus extends OrderStatus {
    // 实现细节
}

public class PaidStatus extends OrderStatus {
    private final PaymentInfo paymentInfo; // 状态特定的数据
    // 但是类层次可能被意外扩展
}
```

### 2.2 Sealed类的优雅解决方案

Java 17的Sealed类提供了精确的状态机建模能力：

```java
// 密封的订单状态层次
public sealed interface OrderStatus 
    permits OrderStatus.Draft, OrderStatus.Confirmed, OrderStatus.Paid, 
            OrderStatus.Shipped, OrderStatus.Delivered, OrderStatus.Cancelled {
    
    // 通用行为
    boolean canTransitionTo(OrderStatus newStatus);
    Instant getTimestamp();
    
    // 状态特定的实现
    record Draft(Instant timestamp) implements OrderStatus {
        public Draft() {
            this(Instant.now());
        }
        
        @Override
        public boolean canTransitionTo(OrderStatus newStatus) {
            return newStatus instanceof Confirmed || newStatus instanceof Cancelled;
        }
        
        @Override
        public Instant getTimestamp() {
            return timestamp;
        }
    }
    
    record Confirmed(Instant timestamp, CustomerInfo customerInfo) implements OrderStatus {
        public Confirmed(CustomerInfo customerInfo) {
            this(Instant.now(), customerInfo);
        }
        
        @Override
        public boolean canTransitionTo(OrderStatus newStatus) {
            return newStatus instanceof Paid || newStatus instanceof Cancelled;
        }
        
        @Override
        public Instant getTimestamp() {
            return timestamp;
        }
    }
    
    record Paid(Instant timestamp, PaymentInfo paymentInfo) implements OrderStatus {
        public Paid(PaymentInfo paymentInfo) {
            this(Instant.now(), paymentInfo);
        }
        
        @Override
        public boolean canTransitionTo(OrderStatus newStatus) {
            return newStatus instanceof Shipped || newStatus instanceof Cancelled;
        }
        
        @Override
        public Instant getTimestamp() {
            return timestamp;
        }
        
        // 支付状态特有的行为
        public boolean isPaymentExpired() {
            return timestamp.plus(Duration.ofHours(24)).isBefore(Instant.now());
        }
    }
    
    record Shipped(Instant timestamp, String trackingNumber) implements OrderStatus {
        public Shipped(String trackingNumber) {
            this(Instant.now(), trackingNumber);
        }
        
        @Override
        public boolean canTransitionTo(OrderStatus newStatus) {
            return newStatus instanceof Delivered;
        }
        
        @Override
        public Instant getTimestamp() {
            return timestamp;
        }
        
        // 发货状态特有的行为
        public String getTrackingUrl() {
            return "https://tracking.example.com/" + trackingNumber;
        }
    }
    
    record Delivered(Instant timestamp, String deliveryConfirmation) implements OrderStatus {
        public Delivered(String deliveryConfirmation) {
            this(Instant.now(), deliveryConfirmation);
        }
        
        @Override
        public boolean canTransitionTo(OrderStatus newStatus) {
            return false; // 已送达是最终状态
        }
        
        @Override
        public Instant getTimestamp() {
            return timestamp;
        }
    }
    
    record Cancelled(Instant timestamp, String reason) implements OrderStatus {
        public Cancelled(String reason) {
            this(Instant.now(), reason);
        }
        
        @Override
        public boolean canTransitionTo(OrderStatus newStatus) {
            return false; // 已取消是最终状态
        }
        
        @Override
        public Instant getTimestamp() {
            return timestamp;
        }
    }
}
```

### 2.3 在聚合中使用Sealed类

```java
public class Order {
    private final OrderId id;
    private final CustomerId customerId;
    private final List<OrderItem> items;
    private OrderStatus status;
    private Money totalAmount;
    
    // 构造函数...
    
    // 状态转换方法：编译器确保所有状态都被处理
    public void confirm(CustomerInfo customerInfo) {
        switch (this.status) {
            case OrderStatus.Draft draft -> {
                this.status = new OrderStatus.Confirmed(customerInfo);
                publishEvent(new OrderConfirmed(this.id, customerInfo));
            }
            case OrderStatus.Confirmed confirmed -> {
                throw new IllegalStateException("Order is already confirmed");
            }
            case OrderStatus.Paid paid -> {
                throw new IllegalStateException("Cannot confirm a paid order");
            }
            case OrderStatus.Shipped shipped -> {
                throw new IllegalStateException("Cannot confirm a shipped order");
            }
            case OrderStatus.Delivered delivered -> {
                throw new IllegalStateException("Cannot confirm a delivered order");
            }
            case OrderStatus.Cancelled cancelled -> {
                throw new IllegalStateException("Cannot confirm a cancelled order");
            }
        }
    }
    
    public void processPayment(PaymentInfo paymentInfo) {
        switch (this.status) {
            case OrderStatus.Draft draft -> {
                throw new IllegalStateException("Cannot pay for draft order. Please confirm first.");
            }
            case OrderStatus.Confirmed confirmed -> {
                this.status = new OrderStatus.Paid(paymentInfo);
                publishEvent(new OrderPaid(this.id, paymentInfo));
            }
            case OrderStatus.Paid paid -> {
                throw new IllegalStateException("Order is already paid");
            }
            case OrderStatus.Shipped shipped -> {
                throw new IllegalStateException("Cannot pay for shipped order");
            }
            case OrderStatus.Delivered delivered -> {
                throw new IllegalStateException("Cannot pay for delivered order");
            }
            case OrderStatus.Cancelled cancelled -> {
                throw new IllegalStateException("Cannot pay for cancelled order");
            }
        }
    }
    
    public void ship(String trackingNumber) {
        switch (this.status) {
            case OrderStatus.Draft draft -> {
                throw new IllegalStateException("Cannot ship draft order");
            }
            case OrderStatus.Confirmed confirmed -> {
                throw new IllegalStateException("Cannot ship unpaid order");
            }
            case OrderStatus.Paid paid -> {
                if (paid.isPaymentExpired()) {
                    throw new IllegalStateException("Cannot ship order with expired payment");
                }
                this.status = new OrderStatus.Shipped(trackingNumber);
                publishEvent(new OrderShipped(this.id, trackingNumber));
            }
            case OrderStatus.Shipped shipped -> {
                throw new IllegalStateException("Order is already shipped");
            }
            case OrderStatus.Delivered delivered -> {
                throw new IllegalStateException("Cannot ship delivered order");
            }
            case OrderStatus.Cancelled cancelled -> {
                throw new IllegalStateException("Cannot ship cancelled order");
            }
        }
    }
    
    // 查询方法：利用模式匹配
    public boolean canBeCancelled() {
        return switch (this.status) {
            case OrderStatus.Draft draft -> true;
            case OrderStatus.Confirmed confirmed -> true;
            case OrderStatus.Paid paid -> !paid.isPaymentExpired();
            case OrderStatus.Shipped shipped -> false;
            case OrderStatus.Delivered delivered -> false;
            case OrderStatus.Cancelled cancelled -> false;
        };
    }
    
    public Optional<String> getTrackingNumber() {
        return switch (this.status) {
            case OrderStatus.Shipped shipped -> Optional.of(shipped.trackingNumber());
            case OrderStatus.Delivered delivered -> Optional.of("DELIVERED");
            default -> Optional.empty();
        };
    }
}
```

---

## 3. 模式匹配：业务逻辑的清晰表达

### 3.1 传统条件判断的复杂性

```java
// 传统的instanceof检查和类型转换
public Money calculateShippingCost(OrderStatus status, Address address, List<OrderItem> items) {
    if (status instanceof OrderStatus.Draft) {
        throw new IllegalStateException("Cannot calculate shipping for draft order");
    } else if (status instanceof OrderStatus.Confirmed) {
        OrderStatus.Confirmed confirmed = (OrderStatus.Confirmed) status;
        // 复杂的计算逻辑...
        return calculateBasicShipping(address, items);
    } else if (status instanceof OrderStatus.Paid) {
        OrderStatus.Paid paid = (OrderStatus.Paid) status;
        // 检查支付方式，可能有折扣
        if (paid.paymentInfo().isExpressPayment()) {
            return calculateExpressShipping(address, items);
        } else {
            return calculateBasicShipping(address, items);
        }
    } else if (status instanceof OrderStatus.Shipped) {
        return Money.ZERO_CNY; // 已发货，无需再计算
    } else {
        return Money.ZERO_CNY;
    }
}
```

### 3.2 模式匹配的优雅解决方案

Java 21的增强模式匹配提供了更清晰的表达方式：

```java
// 使用模式匹配的清晰实现
public Money calculateShippingCost(OrderStatus status, Address address, List<OrderItem> items) {
    return switch (status) {
        case OrderStatus.Draft draft -> {
            throw new IllegalStateException("Cannot calculate shipping for draft order");
        }
        
        case OrderStatus.Confirmed confirmed -> {
            yield calculateBasicShipping(address, items);
        }
        
        case OrderStatus.Paid paid -> {
            if (paid.paymentInfo().isExpressPayment()) {
                yield calculateExpressShipping(address, items);
            } else {
                yield calculateBasicShipping(address, items);
            }
        }
        
        case OrderStatus.Shipped shipped, 
             OrderStatus.Delivered delivered, 
             OrderStatus.Cancelled cancelled -> Money.ZERO_CNY;
    };
}

// 支付处理的模式匹配示例
public PaymentResult processPayment(PaymentMethod paymentMethod, Money amount) {
    return switch (paymentMethod) {
        case CreditCard(var cardNumber, var expiryDate, var cvv) -> {
            validateCreditCard(cardNumber, expiryDate, cvv);
            yield processCreditCardPayment(amount, cardNumber);
        }
        
        case BankTransfer(var accountNumber, var bankCode) -> {
            validateBankAccount(accountNumber, bankCode);
            yield processBankTransfer(amount, accountNumber);
        }
        
        case DigitalWallet(var walletType, var accountId) when walletType.equals("ALIPAY") -> {
            yield processAlipayPayment(amount, accountId);
        }
        
        case DigitalWallet(var walletType, var accountId) when walletType.equals("WECHAT") -> {
            yield processWeChatPayment(amount, accountId);
        }
        
        case DigitalWallet(var walletType, var accountId) -> {
            throw new UnsupportedPaymentException("Unsupported wallet type: " + walletType);
        }
    };
}

// 定义支付方式的Sealed接口
public sealed interface PaymentMethod 
    permits CreditCard, BankTransfer, DigitalWallet {
}

public record CreditCard(String cardNumber, LocalDate expiryDate, String cvv) 
    implements PaymentMethod {
    
    public CreditCard {
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Invalid card number");
        }
        if (expiryDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Card is expired");
        }
    }
}

public record BankTransfer(String accountNumber, String bankCode) 
    implements PaymentMethod {
    
    public BankTransfer {
        Objects.requireNonNull(accountNumber, "Account number is required");
        Objects.requireNonNull(bankCode, "Bank code is required");
    }
}

public record DigitalWallet(String walletType, String accountId) 
    implements PaymentMethod {
    
    public DigitalWallet {
        Objects.requireNonNull(walletType, "Wallet type is required");
        Objects.requireNonNull(accountId, "Account ID is required");
    }
}
```

### 3.3 复杂业务场景的模式匹配

```java
// 订单折扣计算：多重条件的优雅处理
public Money calculateDiscount(Customer customer, Order order, List<Promotion> availablePromotions) {
    return availablePromotions.stream()
        .map(promotion -> calculatePromotionDiscount(promotion, customer, order))
        .reduce(Money.ZERO_CNY, Money::add);
}

private Money calculatePromotionDiscount(Promotion promotion, Customer customer, Order order) {
    return switch (promotion) {
        case NewCustomerPromotion(var discountRate, var maxDiscount) 
            when customer.isNewCustomer() -> {
            Money discount = order.getTotalAmount().multiply(discountRate);
            yield discount.isGreaterThan(maxDiscount) ? maxDiscount : discount;
        }
        
        case VipPromotion(var tier, var discountRate) 
            when customer.getVipTier().equals(tier) -> {
            yield order.getTotalAmount().multiply(discountRate);
        }
        
        case CategoryPromotion(var category, var discountRate) 
            when order.hasItemsInCategory(category) -> {
            Money categoryTotal = order.getTotalAmountForCategory(category);
            yield categoryTotal.multiply(discountRate);
        }
        
        case QuantityPromotion(var minQuantity, var discountAmount) 
            when order.getTotalQuantity() >= minQuantity -> {
            yield discountAmount;
        }
        
        case SeasonalPromotion(var season, var discountRate) 
            when isCurrentSeason(season) -> {
            yield order.getTotalAmount().multiply(discountRate);
        }
        
        default -> Money.ZERO_CNY;
    };
}

// 促销活动的Sealed接口
public sealed interface Promotion 
    permits NewCustomerPromotion, VipPromotion, CategoryPromotion, 
            QuantityPromotion, SeasonalPromotion {
}

public record NewCustomerPromotion(BigDecimal discountRate, Money maxDiscount) 
    implements Promotion { }

public record VipPromotion(VipTier tier, BigDecimal discountRate) 
    implements Promotion { }

public record CategoryPromotion(ProductCategory category, BigDecimal discountRate) 
    implements Promotion { }

public record QuantityPromotion(int minQuantity, Money discountAmount) 
    implements Promotion { }

public record SeasonalPromotion(Season season, BigDecimal discountRate) 
    implements Promotion { }
```

---

## 4. Optional：空值处理的最佳实践

### 4.1 领域建模中的空值语义

在DDD中，Optional的使用需要考虑业务语义：

```java
public class Customer {
    private final CustomerId id;
    private final PersonName name;
    private final Email email;
    private Optional<PhoneNumber> phoneNumber; // 可选信息
    private Optional<Address> billingAddress; // 可能没有账单地址
    private Optional<VipLevel> vipLevel; // 不是所有客户都是VIP
    
    // 构造函数
    public Customer(CustomerId id, PersonName name, Email email) {
        this.id = requireNonNull(id);
        this.name = requireNonNull(name);
        this.email = requireNonNull(email);
        this.phoneNumber = Optional.empty();
        this.billingAddress = Optional.empty();
        this.vipLevel = Optional.empty();
    }
    
    // 业务方法：体现Optional的业务价值
    public boolean canReceiveSmsNotification() {
        return phoneNumber.isPresent();
    }
    
    public Money getShippingDiscount() {
        return vipLevel
            .map(VipLevel::getShippingDiscountRate)
            .map(rate -> Money.of(rate, "CNY"))
            .orElse(Money.ZERO_CNY);
    }
    
    public Address getEffectiveShippingAddress(Optional<Address> orderAddress) {
        return orderAddress
            .or(() -> this.billingAddress) // 尝试使用账单地址
            .orElseThrow(() -> new IllegalStateException("No shipping address available"));
    }
    
    public void updatePhoneNumber(PhoneNumber newPhoneNumber) {
        this.phoneNumber = Optional.of(requireNonNull(newPhoneNumber));
    }
    
    public void removePhoneNumber() {
        this.phoneNumber = Optional.empty();
    }
    
    public void promoteToVip(VipLevel level) {
        this.vipLevel = Optional.of(requireNonNull(level));
    }
}
```

### 4.2 仓储查询中的Optional使用

```java
public interface CustomerRepository {
    Optional<Customer> findById(CustomerId id);
    Optional<Customer> findByEmail(Email email);
    List<Customer> findByVipLevel(VipLevel level); // 返回列表，不用Optional
    
    // 复杂查询：体现业务意图
    Optional<Customer> findTopSpendingCustomer(LocalDate from, LocalDate to);
    List<Customer> findCustomersWithPendingOrders();
}

@Repository
public class JpaCustomerRepository implements CustomerRepository {
    
    @Override
    public Optional<Customer> findById(CustomerId id) {
        CustomerJpaEntity entity = entityManager.find(CustomerJpaEntity.class, id.getValue());
        return Optional.ofNullable(entity).map(this::toDomainObject);
    }
    
    @Override
    public Optional<Customer> findByEmail(Email email) {
        try {
            CustomerJpaEntity entity = entityManager
                .createQuery("SELECT c FROM CustomerJpaEntity c WHERE c.email = :email", 
                           CustomerJpaEntity.class)
                .setParameter("email", email.getValue())
                .getSingleResult();
            return Optional.of(toDomainObject(entity));
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }
}
```

### 4.3 应用服务中的Optional处理

```java
@Service
public class CustomerApplicationService {
    
    private final CustomerRepository customerRepository;
    private final NotificationService notificationService;
    
    // 展示Optional在业务流程中的使用
    public void sendWelcomeMessage(CustomerId customerId) {
        customerRepository.findById(customerId)
            .ifPresentOrElse(
                customer -> {
                    // 客户存在，发送个性化欢迎消息
                    String message = createWelcomeMessage(customer);
                    
                    // 根据客户联系方式选择通知渠道
                    customer.getPhoneNumber()
                        .ifPresentOrElse(
                            phone -> notificationService.sendSms(phone, message),
                            () -> notificationService.sendEmail(customer.getEmail(), message)
                        );
                },
                () -> {
                    // 客户不存在，记录错误
                    log.warn("Attempted to send welcome message to non-existent customer: {}", customerId);
                }
            );
    }
    
    public CustomerInfo getCustomerProfile(CustomerId customerId) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));
        
        return CustomerInfo.builder()
            .id(customer.getId())
            .name(customer.getName())
            .email(customer.getEmail())
            .phoneNumber(customer.getPhoneNumber()) // 保持Optional
            .vipLevel(customer.getVipLevel()) // 保持Optional
            .build();
    }
    
    // 处理可选的业务操作
    public void updateCustomerProfile(CustomerId customerId, UpdateCustomerProfileCommand command) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));
        
        // 处理可选的更新字段
        command.getPhoneNumber().ifPresent(customer::updatePhoneNumber);
        command.getBillingAddress().ifPresent(customer::updateBillingAddress);
        command.getVipLevel().ifPresent(customer::promoteToVip);
        
        customerRepository.save(customer);
    }
}

// 命令对象中的Optional使用
public record UpdateCustomerProfileCommand(
    CustomerId customerId,
    Optional<PhoneNumber> phoneNumber,
    Optional<Address> billingAddress,
    Optional<VipLevel> vipLevel
) {
    public UpdateCustomerProfileCommand {
        Objects.requireNonNull(customerId, "Customer ID is required");
        Objects.requireNonNull(phoneNumber, "Phone number option is required");
        Objects.requireNonNull(billingAddress, "Billing address option is required");
        Objects.requireNonNull(vipLevel, "VIP level option is required");
    }
}
```

---

## 5. Stream API在领域建模中的应用

### 5.1 集合操作的业务表达

```java
public class Order {
    private final List<OrderItem> items;
    
    // 使用Stream表达业务逻辑
    public Money calculateTotal() {
        return items.stream()
            .map(OrderItem::getSubtotal)
            .reduce(Money.ZERO_CNY, Money::add);
    }
    
    public Money calculateTotalForCategory(ProductCategory category) {
        return items.stream()
            .filter(item -> item.belongsToCategory(category))
            .map(OrderItem::getSubtotal)
            .reduce(Money.ZERO_CNY, Money::add);
    }
    
    public boolean hasExpensiveItems(Money threshold) {
        return items.stream()
            .anyMatch(item -> item.getUnitPrice().isGreaterThan(threshold));
    }
    
    public List<OrderItem> getLargeQuantityItems(int threshold) {
        return items.stream()
            .filter(item -> item.getQuantity().getValue() >= threshold)
            .collect(Collectors.toUnmodifiableList());
    }
    
    public Map<ProductCategory, Money> getTotalByCategory() {
        return items.stream()
            .collect(Collectors.groupingBy(
                OrderItem::getCategory,
                Collectors.mapping(
                    OrderItem::getSubtotal,
                    Collectors.reducing(Money.ZERO_CNY, Money::add)
                )
            ));
    }
    
    public Optional<OrderItem> findMostExpensiveItem() {
        return items.stream()
            .max(Comparator.comparing(OrderItem::getUnitPrice));
    }
    
    // 复杂的业务查询
    public List<OrderItem> getDiscountEligibleItems(DiscountRule rule) {
        return items.stream()
            .filter(rule::isEligible)
            .sorted(Comparator.comparing(OrderItem::getSubtotal).reversed())
            .limit(rule.getMaxItems())
            .collect(Collectors.toUnmodifiableList());
    }
}

// 折扣规则的函数式接口
@FunctionalInterface
public interface DiscountRule {
    boolean isEligible(OrderItem item);
    
    default int getMaxItems() {
        return Integer.MAX_VALUE;
    }
    
    // 预定义的常用规则
    static DiscountRule forCategory(ProductCategory category) {
        return item -> item.belongsToCategory(category);
    }
    
    static DiscountRule forMinimumPrice(Money minimumPrice) {
        return item -> item.getUnitPrice().isGreaterThan(minimumPrice);
    }
    
    static DiscountRule forBrand(String brand) {
        return item -> item.getBrand().equals(brand);
    }
    
    // 规则组合
    default DiscountRule and(DiscountRule other) {
        return item -> this.isEligible(item) && other.isEligible(item);
    }
    
    default DiscountRule or(DiscountRule other) {
        return item -> this.isEligible(item) || other.isEligible(item);
    }
}
```

### 5.2 领域服务中的函数式编程

```java
@DomainService
public class OrderPricingService {
    
    public OrderPricing calculatePricing(Order order, Customer customer, List<Promotion> promotions) {
        // 基础金额
        Money baseAmount = order.calculateTotal();
        
        // 计算所有适用的折扣
        Money totalDiscount = promotions.stream()
            .filter(promotion -> promotion.isApplicableTo(order, customer))
            .map(promotion -> promotion.calculateDiscount(order, customer))
            .reduce(Money.ZERO_CNY, Money::add);
        
        // 计算税费
        Money taxAmount = calculateTax(baseAmount.subtract(totalDiscount), order.getShippingAddress());
        
        // 计算运费
        Money shippingCost = calculateShippingCost(order, customer);
        
        return OrderPricing.builder()
            .baseAmount(baseAmount)
            .discountAmount(totalDiscount)
            .taxAmount(taxAmount)
            .shippingAmount(shippingCost)
            .finalAmount(baseAmount.subtract(totalDiscount).add(taxAmount).add(shippingCost))
            .build();
    }
    
    private Money calculateShippingCost(Order order, Customer customer) {
        return customer.getVipLevel()
            .map(vip -> vip.hasFreshipping() ? Money.ZERO_CNY : getStandardShipping(order))
            .orElseGet(() -> getStandardShipping(order));
    }
    
    private Money getStandardShipping(Order order) {
        return order.getItems().stream()
            .map(OrderItem::getWeight)
            .reduce(Weight.ZERO, Weight::add)
            .calculateShippingCost();
    }
}
```

---

## 📝 自我检测

### 检测题1：Record类最佳实践
以下哪个Record设计更符合DDD原则？

```java
// 选项A
public record CustomerDto(String id, String name, String email) {}

// 选项B  
public record CustomerInfo(CustomerId id, PersonName name, Email email) {
    public CustomerInfo {
        Objects.requireNonNull(id, "Customer ID is required");
        Objects.requireNonNull(name, "Name is required");
        Objects.requireNonNull(email, "Email is required");
    }
    
    public String getDisplayName() {
        return name.getFullName() + " <" + email.getValue() + ">";
    }
}
```

### 检测题2：Sealed类应用
设计一个表示支付状态的Sealed接口，包含：待支付、支付中、支付成功、支付失败四种状态，并且支付成功需要包含支付时间和交易ID。

### 检测题3：Optional使用判断
以下Optional使用方式中，哪些是正确的？

```java
// A. 作为字段类型
private Optional<Address> billingAddress;

// B. 作为方法参数
public void updateAddress(Optional<Address> newAddress) {}

// C. 作为返回值
public Optional<Customer> findById(CustomerId id) {}

// D. 链式调用处理
return repository.findById(id)
    .filter(Customer::isActive)
    .map(Customer::getVipDiscount)
    .orElse(Money.ZERO);
```

### 答案与解析

**检测题1答案**：选项B更符合DDD原则
- 使用强类型的值对象（CustomerId、PersonName、Email）
- 包含业务验证逻辑
- 提供了有业务意义的方法

**检测题2答案**：
```java
public sealed interface PaymentStatus 
    permits Pending, Processing, Success, Failed {
    
    record Pending(Instant createdAt) implements PaymentStatus {}
    record Processing(Instant startedAt, String processingId) implements PaymentStatus {}
    record Success(Instant completedAt, String transactionId) implements PaymentStatus {}
    record Failed(Instant failedAt, String errorMessage) implements PaymentStatus {}
}
```

**检测题3答案**：A、C、D是正确的
- A：Optional作为字段表示可选属性是合适的
- C：Optional作为返回值表示可能不存在是合适的  
- D：链式调用是Optional的推荐用法
- B：不推荐Optional作为方法参数，应该提供重载方法

---

## 🎯 章节总结

**现代Java特性在DDD中的价值**：
- **Record类**：为值对象提供简洁、安全的实现方式
- **Sealed类**：精确建模状态机和类型层次
- **模式匹配**：让业务逻辑表达更加清晰直观
- **Optional**：正确处理可选值的业务语义
- **Stream API**：函数式风格表达复杂的业务逻辑

**最佳实践原则**：
1. **类型安全优先**：使用强类型值对象替代基础类型
2. **业务语义清晰**：代码应该直接反映业务概念
3. **不变性原则**：优先使用不可变对象
4. **编译时检查**：利用类型系统发现错误

**现代Java的DDD优势**：
- 减少样板代码，突出业务逻辑
- 编译时保证更多约束
- 函数式编程提升代码可读性
- 更好的空值安全处理

掌握了这些现代Java特性在DDD中的应用，你就能够构建更加优雅、安全、富有表达力的领域模型。下一章，我们将通过一个完整的案例来演示如何将所有这些理论和技术整合在一起。