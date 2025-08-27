package com.wiseconsult.domain.customer;

import com.wiseconsult.domain.shared.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import static org.assertj.core.api.Assertions.*;

/**
 * Customer实体单元测试
 * 
 * 【DDD测试理念】：
 * 1. 测试业务行为而非技术实现
 * 2. 使用业务语言描述测试场景
 * 3. 验证业务不变性约束
 * 4. 测试领域事件发布（在后续阶段）
 * 5. 覆盖正常流程和异常场景
 * 
 * 【测试组织原则】：
 * - 按业务功能分组测试用例
 * - 使用@DisplayName提供业务化的测试描述
 * - Given-When-Then结构清晰地组织测试逻辑
 * - 使用AssertJ的流式断言提高可读性
 * 
 * 【学习目标】：
 * - 学会为充血模型编写业务行为测试
 * - 掌握JUnit 5和AssertJ的使用方法
 * - 理解测试驱动开发的价值和实践方法
 * - 体验高质量单元测试的编写技巧
 */
@DisplayName("Customer实体业务行为测试")
class CustomerTest {
    
    // 测试数据准备
    private CustomerName validCustomerName;
    private Email validEmail;
    private Customer customer;
    
    @BeforeEach
    void setUp() {
        // TODO: 完成测试数据准备
        // 1. 创建validCustomerName = CustomerName.create("智慧科技有限公司")
        // 2. 创建validEmail = Email.create("contact@wistech.com")
        // 3. 创建customer = Customer.create(validCustomerName, validEmail)
        
        // 提示：这些测试会在你完成相应的实现后才能运行成功
    }
    
    @Nested
    @DisplayName("客户创建相关测试")
    class CustomerCreationTests {
        
        @Test
        @DisplayName("使用有效信息创建客户时应该成功")
        void should_create_customer_successfully_with_valid_info() {
            // Given: 有效的客户名称和邮箱
            var customerName = CustomerName.create("测试企业");
            var email = Email.create("test@company.com");
            
            // When: 创建客户
            var newCustomer = Customer.create(customerName, email);
            
            // Then: 验证客户创建成功且状态正确
            assertThat(newCustomer).isNotNull();
            assertThat(newCustomer.getId()).isNotNull();
            assertThat(newCustomer.getName()).isEqualTo(customerName);
            assertThat(newCustomer.getEmail()).isEqualTo(email);
            assertThat(newCustomer.getStatus()).isEqualTo(CustomerStatus.PROSPECTIVE);
            assertThat(newCustomer.getDigitalMaturityLevel()).isEqualTo(DigitalMaturityLevel.BEGINNER);
            assertThat(newCustomer.getPriority()).isEqualTo(CustomerPriority.NORMAL);
            assertThat(newCustomer.getTotalConsultingProjects()).isZero();
        }
        
        @Test
        @DisplayName("创建客户时名称为空应该抛出异常")
        void should_throw_exception_when_create_customer_with_null_name() {
            // Given: 空的客户名称
            CustomerName nullName = null;
            var email = Email.create("test@company.com");
            
            // When & Then: 创建客户应该抛出异常
            assertThatThrownBy(() -> Customer.create(nullName, email))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("客户名称不能为空");
        }
        
        @Test
        @DisplayName("创建客户时邮箱为空应该抛出异常")
        void should_throw_exception_when_create_customer_with_null_email() {
            // Given: 空的邮箱地址
            var customerName = CustomerName.create("测试企业");
            Email nullEmail = null;
            
            // When & Then: 创建客户应该抛出异常
            assertThatThrownBy(() -> Customer.create(customerName, nullEmail))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("邮箱地址不能为空");
        }
    }
    
    @Nested
    @DisplayName("客户基本信息更新测试")
    class CustomerInfoUpdateTests {
        
        @Test
        @DisplayName("激活客户更新基本信息时应该成功")
        void should_update_basic_info_successfully_for_active_customer() {
            // Given: 激活状态的客户
            customer.activate();
            var newName = CustomerName.create("智慧科技集团有限公司");
            
            // When: 更新基本信息
            customer.updateBasicInfo(newName, "13800138000", "信息技术", 1500);
            
            // Then: 验证信息更新成功
            assertThat(customer.getName()).isEqualTo(newName);
            assertThat(customer.getPhoneNumber()).isEqualTo("13800138000");
            assertThat(customer.getIndustry()).isEqualTo("信息技术");
            assertThat(customer.getEmployeeCount()).isEqualTo(1500);
            assertThat(customer.getPriority()).isEqualTo(CustomerPriority.HIGH); // 大企业自动升级优先级
        }
        
        @Test
        @DisplayName("暂停状态客户不能更新基本信息")
        void should_not_allow_info_update_for_suspended_customer() {
            // Given: 客户被暂停
            customer.activate();
            customer.suspend("业务调整");
            
            var newName = CustomerName.create("新企业名称");
            
            // When & Then: 尝试更新信息应该失败
            assertThatThrownBy(() -> 
                customer.updateBasicInfo(newName, "phone", "industry", 100)
            ).isInstanceOf(IllegalStateException.class)
             .hasMessageContaining("客户当前状态不允许更新信息");
        }
        
        @Test
        @DisplayName("更新信息时员工数量为负数应该抛出异常")
        void should_throw_exception_when_update_with_negative_employee_count() {
            // Given: 激活状态的客户
            customer.activate();
            var newName = CustomerName.create("测试企业");
            
            // When & Then: 使用负数员工数量应该抛出异常
            assertThatThrownBy(() -> 
                customer.updateBasicInfo(newName, "phone", "industry", -1)
            ).isInstanceOf(IllegalArgumentException.class)
             .hasMessageContaining("员工数量不能为负数");
        }
    }
    
    @Nested
    @DisplayName("客户状态管理测试")
    class CustomerStatusManagementTests {
        
        @Test
        @DisplayName("潜在客户激活时应该成功")
        void should_activate_prospective_customer_successfully() {
            // Given: 新创建的潜在客户
            assertThat(customer.getStatus()).isEqualTo(CustomerStatus.PROSPECTIVE);
            
            // When: 激活客户
            customer.activate();
            
            // Then: 验证状态变更
            assertThat(customer.getStatus()).isEqualTo(CustomerStatus.ACTIVE);
            assertThat(customer.isActiveCustomer()).isTrue();
        }
        
        @Test
        @DisplayName("已激活客户不能重复激活")
        void should_not_allow_activate_already_active_customer() {
            // Given: 已激活的客户
            customer.activate();
            
            // When & Then: 再次激活应该失败
            assertThatThrownBy(() -> customer.activate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("只有潜在客户可以被激活");
        }
        
        @Test
        @DisplayName("激活客户暂停服务时应该成功")
        void should_suspend_active_customer_successfully() {
            // Given: 激活状态的客户
            customer.activate();
            
            // When: 暂停客户
            customer.suspend("客户主动要求暂停");
            
            // Then: 验证状态变更
            assertThat(customer.getStatus()).isEqualTo(CustomerStatus.SUSPENDED);
            assertThat(customer.isActiveCustomer()).isFalse();
        }
        
        @Test
        @DisplayName("潜在客户不能直接暂停")
        void should_not_allow_suspend_prospective_customer() {
            // Given: 潜在客户（新创建时的默认状态）
            assertThat(customer.getStatus()).isEqualTo(CustomerStatus.PROSPECTIVE);
            
            // When & Then: 暂停潜在客户应该失败
            assertThatThrownBy(() -> customer.suspend("测试暂停"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("只有激活状态的客户可以被暂停");
        }
    }
    
    @Nested
    @DisplayName("数字化成熟度评估测试")
    class DigitalMaturityAssessmentTests {
        
        @Test
        @DisplayName("评估数字化成熟度时应该成功更新")
        void should_assess_digital_maturity_successfully() {
            // Given: 初始为初级水平的客户
            assertThat(customer.getDigitalMaturityLevel()).isEqualTo(DigitalMaturityLevel.BEGINNER);
            
            // When: 评估为中级水平
            customer.assessDigitalMaturity(DigitalMaturityLevel.INTERMEDIATE, "经过评估，已具备中级数字化能力");
            
            // Then: 验证成熟度更新
            assertThat(customer.getDigitalMaturityLevel()).isEqualTo(DigitalMaturityLevel.INTERMEDIATE);
        }
        
        @Test
        @DisplayName("数字化成熟度提升时应该考虑优先级升级")
        void should_consider_priority_upgrade_when_maturity_improves() {
            // Given: 普通优先级的初级客户
            customer.activate();
            assertThat(customer.getPriority()).isEqualTo(CustomerPriority.NORMAL);
            
            // When: 评估为高级水平
            customer.assessDigitalMaturity(DigitalMaturityLevel.ADVANCED, "数字化水平显著提升");
            
            // Then: 验证优先级自动升级
            assertThat(customer.getPriority()).isEqualTo(CustomerPriority.HIGH);
        }
        
        @Test
        @DisplayName("评估成熟度时评估理由为空应该抛出异常")
        void should_throw_exception_when_assess_maturity_with_null_reason() {
            // When & Then: 评估理由为空应该抛出异常
            assertThatThrownBy(() -> 
                customer.assessDigitalMaturity(DigitalMaturityLevel.INTERMEDIATE, null)
            ).isInstanceOf(NullPointerException.class)
             .hasMessageContaining("评估理由不能为空");
        }
    }
    
    @Nested
    @DisplayName("咨询项目管理测试")
    class ConsultingProjectManagementTests {
        
        @Test
        @DisplayName("激活客户记录新咨询项目时应该成功")
        void should_record_new_consulting_project_for_active_customer() {
            // Given: 激活状态的客户
            customer.activate();
            
            // When: 记录新的咨询项目
            customer.recordNewConsultingProject();
            
            // Then: 验证项目统计更新
            assertThat(customer.getTotalConsultingProjects()).isEqualTo(1);
            assertThat(customer.getCompletedProjects()).isZero();
        }
        
        @Test
        @DisplayName("非激活客户不能开始新的咨询项目")
        void should_not_allow_new_project_for_inactive_customer() {
            // Given: 潜在客户（未激活）
            assertThat(customer.isActiveCustomer()).isFalse();
            
            // When & Then: 记录新项目应该失败
            assertThatThrownBy(() -> customer.recordNewConsultingProject())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("非激活客户不能开始新的咨询项目");
        }
        
        @Test
        @DisplayName("完成多个咨询项目时应该自动升级优先级")
        void should_auto_upgrade_priority_after_multiple_projects() {
            // Given: 激活的普通客户
            customer.activate();
            assertThat(customer.getPriority()).isEqualTo(CustomerPriority.NORMAL);
            
            // When: 记录5个咨询项目
            for (int i = 0; i < 5; i++) {
                customer.recordNewConsultingProject();
            }
            
            // Then: 验证自动升级为高优先级
            assertThat(customer.getPriority()).isEqualTo(CustomerPriority.HIGH);
        }
        
        @Test
        @DisplayName("完成咨询项目时应该更新统计信息")
        void should_update_statistics_when_complete_project() {
            // Given: 有咨询项目的客户
            customer.activate();
            customer.recordNewConsultingProject();
            customer.recordNewConsultingProject();
            
            // When: 完成一个项目，满意度为4分
            customer.completeConsultingProject(4);
            
            // Then: 验证统计信息更新
            assertThat(customer.getCompletedProjects()).isEqualTo(1);
            assertThat(customer.getProjectCompletionRate()).isEqualTo(0.5); // 1/2 = 0.5
        }
        
        @Test
        @DisplayName("高满意度完成多个项目时应该升级为VIP客户")
        void should_upgrade_to_vip_after_high_satisfaction_projects() {
            // Given: 激活的客户
            customer.activate();
            
            // 先记录3个项目
            for (int i = 0; i < 3; i++) {
                customer.recordNewConsultingProject();
            }
            
            // When: 以高满意度完成3个项目
            for (int i = 0; i < 3; i++) {
                customer.completeConsultingProject(5); // 最高满意度
            }
            
            // Then: 验证升级为VIP客户
            assertThat(customer.getPriority()).isEqualTo(CustomerPriority.VIP);
        }
        
        @Test
        @DisplayName("满意度评分超出范围时应该抛出异常")
        void should_throw_exception_for_invalid_satisfaction_score() {
            // Given: 有项目的激活客户
            customer.activate();
            customer.recordNewConsultingProject();
            
            // When & Then: 满意度评分超出范围应该抛出异常
            assertThatThrownBy(() -> customer.completeConsultingProject(6))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("满意度评分必须在1-5之间");
                
            assertThatThrownBy(() -> customer.completeConsultingProject(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("满意度评分必须在1-5之间");
        }
    }
    
    @Nested
    @DisplayName("客户业务查询测试")
    class CustomerBusinessQueriesTests {
        
        @Test
        @DisplayName("高价值客户识别测试")
        void should_identify_high_value_customers() {
            customer.activate();
            
            // Case 1: 基于完成项目数量
            for (int i = 0; i < 3; i++) {
                customer.recordNewConsultingProject();
                customer.completeConsultingProject(4);
            }
            assertThat(customer.isHighValueCustomer()).isTrue();
            
            // Case 2: 基于企业规模
            var largeCompanyCustomer = Customer.create(
                CustomerName.create("大型企业集团"), 
                Email.create("contact@large-corp.com")
            );
            largeCompanyCustomer.activate();
            largeCompanyCustomer.updateBasicInfo(
                CustomerName.create("大型企业集团"), "phone", "制造业", 800
            );
            assertThat(largeCompanyCustomer.isHighValueCustomer()).isTrue();
            
            // Case 3: 基于数字化成熟度
            customer.assessDigitalMaturity(DigitalMaturityLevel.ADVANCED, "高级评估");
            assertThat(customer.isHighValueCustomer()).isTrue();
        }
        
        @Test
        @DisplayName("客户类型描述测试")
        void should_provide_correct_customer_type_description() {
            // 企业客户但非高价值
            String description = customer.getCustomerTypeDescription();
            assertThat(description).isEqualTo("企业客户");
            
            // 高价值企业客户
            customer.activate();
            for (int i = 0; i < 3; i++) {
                customer.recordNewConsultingProject();
                customer.completeConsultingProject(4);
            }
            description = customer.getCustomerTypeDescription();
            assertThat(description).isEqualTo("高价值客户");
        }
        
        @Test
        @DisplayName("成熟度重新评估需求判断测试")
        void should_determine_maturity_reassessment_need() {
            customer.activate();
            
            // 新客户无需重新评估
            assertThat(customer.needsMaturityReassessment()).isFalse();
            
            // 完成3个项目后需要重新评估
            for (int i = 0; i < 3; i++) {
                customer.recordNewConsultingProject();
                customer.completeConsultingProject(4);
            }
            assertThat(customer.needsMaturityReassessment()).isTrue();
        }
        
        @Test
        @DisplayName("项目完成率计算测试")
        void should_calculate_project_completion_rate_correctly() {
            customer.activate();
            
            // 无项目时完成率为0
            assertThat(customer.getProjectCompletionRate()).isEqualTo(0.0);
            
            // 记录5个项目，完成2个
            for (int i = 0; i < 5; i++) {
                customer.recordNewConsultingProject();
            }
            for (int i = 0; i < 2; i++) {
                customer.completeConsultingProject(4);
            }
            
            // 完成率应为 2/5 = 0.4
            assertThat(customer.getProjectCompletionRate()).isEqualTo(0.4);
        }
    }
    
    @Nested
    @DisplayName("实体相等性测试")
    class EntityEqualityTests {
        
        @Test
        @DisplayName("相同ID的客户实体应该相等")
        void should_be_equal_for_customers_with_same_id() {
            // Given: 两个具有相同ID但不同属性的客户实体
            CustomerId customerId = CustomerId.generate();
            Customer customer1 = Customer.reconstitute(
                customerId, 
                CustomerName.create("客户1"), 
                Email.create("customer1@test.com"),
                CustomerStatus.ACTIVE,
                DigitalMaturityLevel.BEGINNER
            );
            
            Customer customer2 = Customer.reconstitute(
                customerId, 
                CustomerName.create("客户2"), 
                Email.create("customer2@test.com"),
                CustomerStatus.SUSPENDED,
                DigitalMaturityLevel.ADVANCED
            );
            
            // Then: 应该相等（实体相等性基于ID）
            assertThat(customer1).isEqualTo(customer2);
            assertThat(customer1.hashCode()).isEqualTo(customer2.hashCode());
        }
        
        @Test
        @DisplayName("不同ID的客户实体应该不相等")
        void should_not_be_equal_for_customers_with_different_ids() {
            // Given: 两个具有不同ID的客户实体
            Customer customer1 = Customer.create(
                CustomerName.create("客户"), 
                Email.create("customer@test.com")
            );
            
            Customer customer2 = Customer.create(
                CustomerName.create("客户"), 
                Email.create("customer@test.com")
            );
            
            // Then: 应该不相等
            assertThat(customer1).isNotEqualTo(customer2);
        }
    }
}