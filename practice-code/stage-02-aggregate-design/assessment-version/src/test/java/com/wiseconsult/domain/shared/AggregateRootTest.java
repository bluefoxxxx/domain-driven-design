package com.wiseconsult.domain.shared;

import com.ddd.framework.domain.DomainEvent;
import com.ddd.framework.domain.Identifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * 聚合根基类测试
 * 
 * 【测试重点】：
 * 1. 领域事件管理功能
 * 2. 版本控制机制
 * 3. 修改状态跟踪
 * 4. 业务不变性验证
 * 
 * 【学习目标】：
 * - 掌握聚合根的测试方法
 * - 理解领域事件的测试策略
 * - 学会编写行为驱动的测试用例
 */
@DisplayName("聚合根基类测试")
class AggregateRootTest {
    
    // 测试用的聚合根实现
    private TestAggregateRoot aggregate;
    private TestIdentifier testId;
    
    @BeforeEach
    void setUp() {
        testId = new TestIdentifier("test-id-001");
        aggregate = new TestAggregateRoot(testId);
    }
    
    @Nested
    @DisplayName("领域事件管理测试")
    class DomainEventManagementTests {
        
        @Test
        @DisplayName("新创建的聚合应该没有领域事件")
        void should_have_no_domain_events_when_newly_created() {
            // Then
            assertThat(aggregate.hasDomainEvents()).isFalse();
            assertThat(aggregate.getDomainEventCount()).isZero();
            assertThat(aggregate.getDomainEvents()).isEmpty();
        }
        
        @Test
        @DisplayName("添加领域事件后应该能够正确获取")
        void should_contain_event_after_adding_domain_event() {
            // Given
            TestDomainEvent event = new TestDomainEvent(testId, "测试事件");
            
            // When
            aggregate.addTestEvent(event);
            
            // Then
            assertThat(aggregate.hasDomainEvents()).isTrue();
            assertThat(aggregate.getDomainEventCount()).isEqualTo(1);
            assertThat(aggregate.getDomainEvents()).hasSize(1);
            assertThat(aggregate.getDomainEvents().get(0)).isEqualTo(event);
        }
        
        @Test
        @DisplayName("添加多个领域事件应该保持正确的顺序")
        void should_maintain_order_when_adding_multiple_events() {
            // Given
            TestDomainEvent event1 = new TestDomainEvent(testId, "第一个事件");
            TestDomainEvent event2 = new TestDomainEvent(testId, "第二个事件");
            TestDomainEvent event3 = new TestDomainEvent(testId, "第三个事件");
            
            // When
            aggregate.addTestEvent(event1);
            aggregate.addTestEvent(event2);  
            aggregate.addTestEvent(event3);
            
            // Then
            assertThat(aggregate.getDomainEventCount()).isEqualTo(3);
            assertThat(aggregate.getDomainEvents()).containsExactly(event1, event2, event3);
        }
        
        @Test
        @DisplayName("清空事件后应该没有任何事件")
        void should_have_no_events_after_clearing() {
            // Given
            aggregate.addTestEvent(new TestDomainEvent(testId, "测试事件1"));
            aggregate.addTestEvent(new TestDomainEvent(testId, "测试事件2"));
            
            // When
            aggregate.clearDomainEvents();
            
            // Then
            assertThat(aggregate.hasDomainEvents()).isFalse();
            assertThat(aggregate.getDomainEventCount()).isZero();
            assertThat(aggregate.getDomainEvents()).isEmpty();
        }
        
        @Test
        @DisplayName("添加null事件应该抛出异常")
        void should_throw_exception_when_adding_null_event() {
            // When & Then
            assertThatThrownBy(() -> aggregate.addTestEvent(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("领域事件不能为null");
        }
        
        @Test
        @DisplayName("返回的事件列表应该是不可修改的")
        void should_return_unmodifiable_event_list() {
            // Given
            aggregate.addTestEvent(new TestDomainEvent(testId, "测试事件"));
            
            // When
            var events = aggregate.getDomainEvents();
            
            // Then
            assertThatThrownBy(() -> events.add(new TestDomainEvent(testId, "新事件")))
                .isInstanceOf(UnsupportedOperationException.class);
        }
    }
    
    @Nested
    @DisplayName("版本控制测试")
    class VersionControlTests {
        
        @Test
        @DisplayName("新创建的聚合版本应该从0开始")
        void should_start_with_version_zero_when_newly_created() {
            // Then
            assertThat(aggregate.getVersion()).isEqualTo(0L);
        }
        
        @Test
        @DisplayName("标记为修改后版本应该增加")
        void should_increment_version_when_marked_as_modified() {
            // Given
            Long initialVersion = aggregate.getVersion();
            
            // When
            aggregate.markAsModified();
            
            // Then
            assertThat(aggregate.getVersion()).isEqualTo(initialVersion + 1);
        }
        
        @Test
        @DisplayName("重复标记修改不应该重复增加版本")
        void should_not_increment_version_when_already_modified() {
            // Given
            aggregate.markAsModified();
            Long versionAfterFirstMark = aggregate.getVersion();
            
            // When
            aggregate.markAsModified(); // 重复标记
            
            // Then
            assertThat(aggregate.getVersion()).isEqualTo(versionAfterFirstMark);
        }
        
        @Test
        @DisplayName("添加事件应该增加版本号")
        void should_increment_version_when_adding_domain_event() {
            // Given
            Long initialVersion = aggregate.getVersion();
            
            // When
            aggregate.addTestEvent(new TestDomainEvent(testId, "测试事件"));
            
            // Then
            assertThat(aggregate.getVersion()).isGreaterThan(initialVersion);
        }
    }
    
    @Nested
    @DisplayName("修改状态跟踪测试")
    class ModificationTrackingTests {
        
        @Test
        @DisplayName("新创建的聚合应该未修改")
        void should_not_be_modified_when_newly_created() {
            // Then
            assertThat(aggregate.isModified()).isFalse();
        }
        
        @Test
        @DisplayName("标记为修改后应该是已修改状态")
        void should_be_modified_after_marking_as_modified() {
            // When
            aggregate.markAsModified();
            
            // Then
            assertThat(aggregate.isModified()).isTrue();
        }
        
        @Test
        @DisplayName("重置修改标记后应该是未修改状态")
        void should_not_be_modified_after_resetting_modification_flag() {
            // Given
            aggregate.markAsModified();
            assertThat(aggregate.isModified()).isTrue();
            
            // When
            aggregate.markAsUnmodified();
            
            // Then
            assertThat(aggregate.isModified()).isFalse();
        }
        
        @Test
        @DisplayName("添加事件应该标记为已修改")
        void should_be_modified_when_adding_domain_event() {
            // When
            aggregate.addTestEvent(new TestDomainEvent(testId, "测试事件"));
            
            // Then
            assertThat(aggregate.isModified()).isTrue();
        }
    }
    
    @Nested
    @DisplayName("生命周期管理测试")
    class LifecycleManagementTests {
        
        @Test
        @DisplayName("保存前应该验证不变性")
        void should_validate_invariants_before_save() {
            // When & Then - 应该能够正常调用而不抛出异常
            assertThatNoException().isThrownBy(() -> aggregate.beforeSave());
        }
        
        @Test
        @DisplayName("保存后应该重置修改标记和清空事件")
        void should_reset_state_after_save() {
            // Given
            aggregate.addTestEvent(new TestDomainEvent(testId, "测试事件"));
            assertThat(aggregate.isModified()).isTrue();
            assertThat(aggregate.hasDomainEvents()).isTrue();
            
            // When
            aggregate.afterSave();
            
            // Then
            assertThat(aggregate.isModified()).isFalse();
            assertThat(aggregate.hasDomainEvents()).isFalse();
        }
    }
    
    @Nested
    @DisplayName("字符串表示测试")
    class ToStringTests {
        
        @Test
        @DisplayName("toString应该包含关键信息")
        void should_contain_key_information_in_toString() {
            // Given
            aggregate.addTestEvent(new TestDomainEvent(testId, "测试事件"));
            
            // When
            String result = aggregate.toString();
            
            // Then
            assertThat(result).contains("TestAggregateRoot");
            assertThat(result).contains("id=" + testId.asString());
            assertThat(result).contains("version=1");
            assertThat(result).contains("eventCount=1");
            assertThat(result).contains("modified=true");
        }
    }
    
    // TODO: 学员需要实现以下测试类
    
    /**
     * 测试用的标识符实现
     */
    private static record TestIdentifier(String value) implements Identifier {
        @Override
        public String asString() {
            return value;
        }
    }
    
    /**
     * 测试用的领域事件实现
     */
    private static record TestDomainEvent(
        TestIdentifier aggregateId,
        String message
    ) implements DomainEvent {
        
        @Override
        public String getEventType() {
            return "TestDomainEvent";
        }
        
        @Override
        public LocalDateTime getOccurredOn() {
            return LocalDateTime.now();
        }
    }
    
    /**
     * 测试用的聚合根实现
     */
    private static class TestAggregateRoot extends AggregateRoot<TestIdentifier> {
        
        public TestAggregateRoot(TestIdentifier id) {
            super(id);
        }
        
        // 暴露protected方法用于测试
        public void addTestEvent(TestDomainEvent event) {
            addDomainEvent(event);
        }
        
        // 暴露protected方法用于测试
        @Override
        public void markAsModified() {
            super.markAsModified();
        }
        
        @Override
        protected void validateInvariants() {
            super.validateInvariants();
            // 可以添加特定的验证规则
        }
    }
}