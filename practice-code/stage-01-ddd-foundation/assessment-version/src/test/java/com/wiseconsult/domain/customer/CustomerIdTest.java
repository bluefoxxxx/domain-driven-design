package com.wiseconsult.domain.customer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import static org.assertj.core.api.Assertions.*;

/**
 * CustomerId值对象单元测试
 * 
 * 【值对象测试重点】：
 * 1. 构造函数验证逻辑测试
 * 2. 相等性和哈希码测试
 * 3. 不可变性验证
 * 4. 业务方法行为测试
 * 5. 边界条件和异常场景测试
 * 
 * 【学习目标】：
 * - 理解值对象测试的特点和重点
 * - 掌握参数化测试的使用方法
 * - 学会测试验证逻辑和业务行为
 */
@DisplayName("CustomerId值对象测试")
class CustomerIdTest {
    
    @Nested
    @DisplayName("构造函数验证测试")
    class ConstructorValidationTests {
        
        @Test
        @DisplayName("使用有效UUID创建CustomerId应该成功")
        void should_create_successfully_with_valid_uuid() {
            // Given: 有效的UUID字符串
            String validUuid = "123e4567-e89b-12d3-a456-426614174000";
            
            // When: 创建CustomerId
            CustomerId customerId = new CustomerId(validUuid);
            
            // Then: 验证创建成功
            assertThat(customerId.value()).isEqualTo(validUuid);
            assertThat(customerId.isSystemGenerated()).isTrue();
        }
        
        @Test
        @DisplayName("使用有效非UUID字符串创建CustomerId应该成功")
        void should_create_successfully_with_valid_non_uuid_string() {
            // Given: 有效的非UUID字符串
            String validId = "CUST-2023-001";
            
            // When: 创建CustomerId
            CustomerId customerId = new CustomerId(validId);
            
            // Then: 验证创建成功
            assertThat(customerId.value()).isEqualTo(validId);
            assertThat(customerId.isSystemGenerated()).isFalse();
        }
        
        @Test
        @DisplayName("传入null值应该抛出异常")
        void should_throw_exception_when_value_is_null() {
            // When & Then: 使用null创建应该抛出异常
            assertThatThrownBy(() -> new CustomerId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("客户ID不能为空");
        }
        
        @Test
        @DisplayName("传入空字符串应该抛出异常")
        void should_throw_exception_when_value_is_empty() {
            // When & Then: 使用空字符串创建应该抛出异常
            assertThatThrownBy(() -> new CustomerId(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("客户ID不能为空字符串");
        }
        
        @Test
        @DisplayName("传入只包含空格的字符串应该抛出异常")
        void should_throw_exception_when_value_is_blank() {
            // When & Then: 使用空白字符串创建应该抛出异常
            assertThatThrownBy(() -> new CustomerId("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("客户ID不能为空字符串");
        }
        
        @Test
        @DisplayName("传入无效UUID格式应该抛出异常")
        void should_throw_exception_when_uuid_format_is_invalid() {
            // Given: 无效的UUID格式（长度对但格式错误）
            String invalidUuid = "123e4567-e89b-12d3-a456-42661417400x";
            
            // When & Then: 使用无效UUID创建应该抛出异常
            assertThatThrownBy(() -> new CustomerId(invalidUuid))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("无效的客户ID格式");
        }
        
        @Test
        @DisplayName("应该自动去除前后空格")
        void should_trim_whitespace_automatically() {
            // Given: 包含前后空格的有效ID
            String idWithSpaces = "  CUST-2023-001  ";
            String expectedId = "CUST-2023-001";
            
            // When: 创建CustomerId
            CustomerId customerId = new CustomerId(idWithSpaces);
            
            // Then: 验证空格被去除
            assertThat(customerId.value()).isEqualTo(expectedId);
        }
    }
    
    @Nested
    @DisplayName("静态工厂方法测试")
    class StaticFactoryMethodTests {
        
        @Test
        @DisplayName("generate()应该创建有效的UUID格式ID")
        void should_generate_valid_uuid_format_id() {
            // When: 调用generate方法
            CustomerId customerId = CustomerId.generate();
            
            // Then: 验证生成的ID是UUID格式
            assertThat(customerId).isNotNull();
            assertThat(customerId.value()).isNotEmpty();
            assertThat(customerId.value()).hasSize(36);
            assertThat(customerId.value()).contains("-");
            assertThat(customerId.isSystemGenerated()).isTrue();
        }
        
        @Test
        @DisplayName("多次调用generate()应该产生不同的ID")
        void should_generate_different_ids_on_multiple_calls() {
            // When: 多次调用generate方法
            CustomerId id1 = CustomerId.generate();
            CustomerId id2 = CustomerId.generate();
            CustomerId id3 = CustomerId.generate();
            
            // Then: 验证生成不同的ID
            assertThat(id1.value()).isNotEqualTo(id2.value());
            assertThat(id1.value()).isNotEqualTo(id3.value());
            assertThat(id2.value()).isNotEqualTo(id3.value());
        }
        
        @Test
        @DisplayName("fromString()应该正确创建CustomerId")
        void should_create_customer_id_from_string() {
            // Given: 有效的ID字符串
            String idString = "CUST-TEST-001";
            
            // When: 使用fromString创建
            CustomerId customerId = CustomerId.fromString(idString);
            
            // Then: 验证创建正确
            assertThat(customerId.value()).isEqualTo(idString);
            assertThat(customerId.isSystemGenerated()).isFalse();
        }
    }
    
    @Nested
    @DisplayName("业务方法测试")
    class BusinessMethodTests {
        
        @Test
        @DisplayName("isSystemGenerated()应该正确识别UUID格式ID")
        void should_correctly_identify_system_generated_id() {
            // Given: UUID格式的ID
            CustomerId systemId = CustomerId.generate();
            // Given: 非UUID格式的ID
            CustomerId externalId = CustomerId.fromString("EXT-001");
            
            // Then: 验证系统生成ID识别正确
            assertThat(systemId.isSystemGenerated()).isTrue();
            assertThat(externalId.isSystemGenerated()).isFalse();
        }
        
        @Test
        @DisplayName("getDisplayFormat()应该为UUID提供简化显示格式")
        void should_provide_simplified_display_format_for_uuid() {
            // Given: UUID格式的ID
            String uuid = "123e4567-e89b-12d3-a456-426614174000";
            CustomerId customerId = new CustomerId(uuid);
            
            // When: 获取显示格式
            String displayFormat = customerId.getDisplayFormat();
            
            // Then: 验证显示格式正确（前8位...后4位）
            assertThat(displayFormat).startsWith("123e4567");
            assertThat(displayFormat).endsWith("4000");
            assertThat(displayFormat).contains("...");
        }
        
        @Test
        @DisplayName("getDisplayFormat()应该为长ID提供截取显示格式")
        void should_provide_truncated_display_format_for_long_id() {
            // Given: 长度超过12的非UUID ID
            String longId = "VERY-LONG-CUSTOMER-ID-2023-001";
            CustomerId customerId = new CustomerId(longId);
            
            // When: 获取显示格式
            String displayFormat = customerId.getDisplayFormat();
            
            // Then: 验证显示格式被截取
            assertThat(displayFormat).startsWith("VERY-LONG");
            assertThat(displayFormat).endsWith("...");
            assertThat(displayFormat.length()).isLessThanOrEqualTo(12);
        }
        
        @Test
        @DisplayName("getDisplayFormat()应该为短ID返回原值")
        void should_return_original_value_for_short_id() {
            // Given: 长度不超过12的ID
            String shortId = "SHORT-001";
            CustomerId customerId = new CustomerId(shortId);
            
            // When: 获取显示格式
            String displayFormat = customerId.getDisplayFormat();
            
            // Then: 验证返回原值
            assertThat(displayFormat).isEqualTo(shortId);
        }
        
        @Test
        @DisplayName("asString()应该返回ID的字符串值")
        void should_return_string_value_via_asString() {
            // Given: CustomerId实例
            String idValue = "TEST-ID-001";
            CustomerId customerId = new CustomerId(idValue);
            
            // When: 调用asString方法
            String result = customerId.asString();
            
            // Then: 验证返回正确的字符串值
            assertThat(result).isEqualTo(idValue);
        }
    }
    
    @Nested
    @DisplayName("相等性和哈希码测试")
    class EqualityAndHashCodeTests {
        
        @Test
        @DisplayName("相同值的CustomerId应该相等")
        void should_be_equal_for_same_values() {
            // Given: 相同值的CustomerId
            String value = "SAME-ID-001";
            CustomerId id1 = new CustomerId(value);
            CustomerId id2 = new CustomerId(value);
            
            // Then: 验证相等性
            assertThat(id1).isEqualTo(id2);
            assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
        }
        
        @Test
        @DisplayName("不同值的CustomerId应该不相等")
        void should_not_be_equal_for_different_values() {
            // Given: 不同值的CustomerId
            CustomerId id1 = new CustomerId("ID-001");
            CustomerId id2 = new CustomerId("ID-002");
            
            // Then: 验证不相等
            assertThat(id1).isNotEqualTo(id2);
        }
        
        @Test
        @DisplayName("与null比较应该返回false")
        void should_not_be_equal_to_null() {
            // Given: CustomerId实例
            CustomerId customerId = new CustomerId("TEST-ID");
            
            // Then: 与null比较应该返回false
            assertThat(customerId).isNotEqualTo(null);
        }
        
        @Test
        @DisplayName("与其他类型对象比较应该返回false")
        void should_not_be_equal_to_other_types() {
            // Given: CustomerId实例和其他类型对象
            CustomerId customerId = new CustomerId("TEST-ID");
            String stringValue = "TEST-ID";
            
            // Then: 与字符串比较应该返回false
            assertThat(customerId).isNotEqualTo(stringValue);
        }
    }
    
    @Nested
    @DisplayName("toString测试")
    class ToStringTests {
        
        @Test
        @DisplayName("toString()应该返回有意义的字符串表示")
        void should_provide_meaningful_string_representation() {
            // Given: CustomerId实例
            String value = "TEST-ID-001";
            CustomerId customerId = new CustomerId(value);
            
            // When: 调用toString
            String result = customerId.toString();
            
            // Then: 验证字符串表示包含关键信息
            assertThat(result).contains("CustomerId");
            assertThat(result).contains(value);
        }
    }
}