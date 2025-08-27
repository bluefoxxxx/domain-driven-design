package com.manufacturing.testdata;

import com.manufacturing.domain.device.DeviceId;
import com.manufacturing.domain.device.DeviceType;
import com.manufacturing.domain.production.ProductionOrderId;
import com.manufacturing.eventsourcing.Event;
import com.manufacturing.eventsourcing.EventId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 测试数据构建器
 * 
 * 提供便捷的方法创建各种测试用的领域对象、事件和值对象
 * 
 * TODO: 完善测试数据构建器
 * 1. 实现设备相关测试数据构建
 * 2. 实现生产订单相关测试数据构建
 * 3. 实现事件相关测试数据构建
 * 4. 实现命令相关测试数据构建
 * 5. 提供随机数据生成功能
 */
public class TestDataBuilder {
    
    /**
     * TODO: 设备测试数据构建器
     * 
     * 实现要点：
     * 1. 支持链式调用设置各种属性
     * 2. 提供默认值
     * 3. 支持随机数据生成
     * 4. 支持批量创建
     */
    public static class DeviceBuilder {
        private DeviceId deviceId = DeviceId.generate();
        private String name = "测试设备";
        private DeviceType type = DeviceType.PRODUCTION_LINE;
        private String location = "车间A";
        private String manufacturer = "测试厂商";
        private String model = "TEST-001";
        
        public static DeviceBuilder aDevice() {
            return new DeviceBuilder();
        }
        
        public DeviceBuilder withId(DeviceId deviceId) {
            this.deviceId = deviceId;
            return this;
        }
        
        public DeviceBuilder withName(String name) {
            this.name = name;
            return this;
        }
        
        public DeviceBuilder withType(DeviceType type) {
            this.type = type;
            return this;
        }
        
        public DeviceBuilder withLocation(String location) {
            this.location = location;
            return this;
        }
        
        public DeviceBuilder withManufacturer(String manufacturer) {
            this.manufacturer = manufacturer;
            return this;
        }
        
        public DeviceBuilder withModel(String model) {
            this.model = model;
            return this;
        }
        
        /**
         * TODO: 构建设备实例
         * 
         * 实现提示：
         * 1. 使用设置的属性创建Device实例
         * 2. 如果使用工厂模式，调用相应的工厂方法
         * 3. 确保所有必需属性都已设置
         */
        public Object build() {
            // TODO: 实现设备构建逻辑
            // return Device.create(deviceId, name, type, location, manufacturer, model);
            throw new UnsupportedOperationException("需要实现设备构建逻辑");
        }
        
        /**
         * TODO: 批量构建设备
         */
        public List<Object> buildList(int count) {
            List<Object> devices = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                devices.add(this.withId(DeviceId.generate())
                              .withName(name + "-" + i)
                              .build());
            }
            return devices;
        }
    }
    
    /**
     * TODO: 生产订单测试数据构建器
     */
    public static class ProductionOrderBuilder {
        private ProductionOrderId orderId = ProductionOrderId.generate();
        private String productId = "PROD-" + UUID.randomUUID().toString().substring(0, 8);
        private String productName = "测试产品";
        private int targetQuantity = 100;
        private Instant plannedStartTime = Instant.now();
        
        public static ProductionOrderBuilder aProductionOrder() {
            return new ProductionOrderBuilder();
        }
        
        public ProductionOrderBuilder withId(ProductionOrderId orderId) {
            this.orderId = orderId;
            return this;
        }
        
        public ProductionOrderBuilder withProductId(String productId) {
            this.productId = productId;
            return this;
        }
        
        public ProductionOrderBuilder withProductName(String productName) {
            this.productName = productName;
            return this;
        }
        
        public ProductionOrderBuilder withTargetQuantity(int quantity) {
            this.targetQuantity = quantity;
            return this;
        }
        
        public ProductionOrderBuilder withPlannedStartTime(Instant startTime) {
            this.plannedStartTime = startTime;
            return this;
        }
        
        /**
         * TODO: 构建生产订单实例
         */
        public Object build() {
            // TODO: 实现生产订单构建逻辑
            throw new UnsupportedOperationException("需要实现生产订单构建逻辑");
        }
    }
    
    /**
     * TODO: 事件测试数据构建器
     */
    public static class EventBuilder {
        private EventId eventId = EventId.generate();
        private String aggregateId = UUID.randomUUID().toString();
        private String aggregateType = "TestAggregate";
        private String eventType = "TestEvent";
        private int eventVersion = 1;
        private Instant timestamp = Instant.now();
        private String initiatedBy = "test-user";
        private Object eventData = new Object();
        
        public static EventBuilder anEvent() {
            return new EventBuilder();
        }
        
        public EventBuilder withId(EventId eventId) {
            this.eventId = eventId;
            return this;
        }
        
        public EventBuilder withAggregateId(String aggregateId) {
            this.aggregateId = aggregateId;
            return this;
        }
        
        public EventBuilder withAggregateType(String aggregateType) {
            this.aggregateType = aggregateType;
            return this;
        }
        
        public EventBuilder withEventType(String eventType) {
            this.eventType = eventType;
            return this;
        }
        
        public EventBuilder withEventVersion(int version) {
            this.eventVersion = version;
            return this;
        }
        
        public EventBuilder withTimestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public EventBuilder withInitiatedBy(String initiator) {
            this.initiatedBy = initiator;
            return this;
        }
        
        public EventBuilder withEventData(Object data) {
            this.eventData = data;
            return this;
        }
        
        /**
         * TODO: 构建事件实例
         */
        public Event build() {
            // TODO: 实现事件构建逻辑
            return new TestEvent(
                eventId, 
                aggregateId, 
                aggregateType,
                eventType,
                eventVersion,
                timestamp,
                initiatedBy,
                eventData
            );
        }
        
        /**
         * TODO: 构建事件序列
         */
        public List<Event> buildSequence(int count) {
            List<Event> events = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                events.add(this.withEventVersion(i + 1)
                              .withEventId(EventId.generate())
                              .build());
            }
            return events;
        }
    }
    
    /**
     * 测试用事件实现
     */
    private static class TestEvent implements Event {
        private final EventId eventId;
        private final String aggregateId;
        private final String aggregateType;
        private final String eventType;
        private final int eventVersion;
        private final Instant timestamp;
        private final String initiatedBy;
        private final Object eventData;
        
        public TestEvent(EventId eventId, String aggregateId, String aggregateType,
                        String eventType, int eventVersion, Instant timestamp,
                        String initiatedBy, Object eventData) {
            this.eventId = eventId;
            this.aggregateId = aggregateId;
            this.aggregateType = aggregateType;
            this.eventType = eventType;
            this.eventVersion = eventVersion;
            this.timestamp = timestamp;
            this.initiatedBy = initiatedBy;
            this.eventData = eventData;
        }
        
        @Override
        public EventId getEventId() { return eventId; }
        
        @Override
        public String getAggregateId() { return aggregateId; }
        
        @Override
        public String getAggregateType() { return aggregateType; }
        
        @Override
        public String getEventType() { return eventType; }
        
        @Override
        public int getEventVersion() { return eventVersion; }
        
        @Override
        public Instant getTimestamp() { return timestamp; }
        
        @Override
        public String getInitiatedBy() { return initiatedBy; }
        
        @Override
        public Object getEventData() { return eventData; }
    }
    
    /**
     * TODO: 随机测试数据生成器
     * 
     * 实现要点：
     * 1. 生成随机的设备名称、位置等
     * 2. 生成随机的时间范围
     * 3. 生成随机的业务数据
     */
    public static class RandomDataGenerator {
        
        private static final String[] DEVICE_NAMES = {
            "生产线A", "机械臂B", "传送带C", "质检设备D", "包装机E"
        };
        
        private static final String[] LOCATIONS = {
            "车间A", "车间B", "仓库1", "仓库2", "质检区"
        };
        
        public static String randomDeviceName() {
            return DEVICE_NAMES[(int) (Math.random() * DEVICE_NAMES.length)];
        }
        
        public static String randomLocation() {
            return LOCATIONS[(int) (Math.random() * LOCATIONS.length)];
        }
        
        public static DeviceType randomDeviceType() {
            DeviceType[] types = DeviceType.values();
            return types[(int) (Math.random() * types.length)];
        }
        
        public static Instant randomTimestamp() {
            long now = System.currentTimeMillis();
            long randomTime = now - (long) (Math.random() * 86400000L); // 随机时间在过去24小时内
            return Instant.ofEpochMilli(randomTime);
        }
    }
}