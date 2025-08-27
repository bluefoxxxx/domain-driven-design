package com.wiseconsult.domain.consultant;

import com.wiseconsult.domain.consultant.events.ConsultantCreatedEvent;
import com.wiseconsult.domain.consultant.events.SkillAddedEvent;
import com.wiseconsult.domain.shared.PersonName;
import com.wiseconsult.domain.shared.Email;
import com.wiseconsult.domain.shared.PhoneNumber;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import java.time.LocalDate;
import java.util.Set;
import java.util.HashSet;

import static org.assertj.core.api.Assertions.*;

/**
 * 咨询师聚合测试
 * 
 * 【测试重点】：
 * 1. 聚合创建和初始化
 * 2. 技能管理业务行为
 * 3. 状态转换业务规则
 * 4. 领域事件发布
 * 5. 业务不变性验证
 * 
 * 【学习目标】：
 * - 掌握聚合测试的最佳实践
 * - 理解如何测试领域事件
 * - 学会编写业务行为驱动的测试
 * - 理解聚合边界和职责
 */
@DisplayName("咨询师聚合测试")
class ConsultantTest {
    
    private ConsultantId consultantId;
    private ConsultantPersonalInfo personalInfo;
    private Set<Skill> initialSkills;
    private ExperienceLevel experienceLevel;
    
    @BeforeEach
    void setUp() {
        // TODO: 实现测试数据准备
        consultantId = ConsultantId.generate();
        
        // 创建个人信息
        PersonName name = PersonName.create("张", "伟");
        Email email = Email.create("zhangwei@example.com");  
        PhoneNumber phone = PhoneNumber.create("13800138000");
        personalInfo = ConsultantPersonalInfo.create(name, email, phone);
        
        // 创建初始技能
        initialSkills = new HashSet<>();
        initialSkills.add(Skill.create("Java开发", SkillCategory.TECHNICAL));
        initialSkills.add(Skill.create("需求分析", SkillCategory.BUSINESS));
        
        experienceLevel = ExperienceLevel.SENIOR;
    }
    
    @Nested
    @DisplayName("聚合创建测试")
    class AggregateCreationTests {
        
        @Test
        @DisplayName("成功创建咨询师应该设置正确的初始状态")
        void should_set_correct_initial_state_when_creating_consultant() {
            // When
            Consultant consultant = Consultant.create(personalInfo, initialSkills, experienceLevel);
            
            // Then
            // TODO: 验证咨询师初始状态
            // 提示：检查ID、个人信息、技能、经验等级、状态等
        }
        
        @Test
        @DisplayName("创建咨询师应该发布ConsultantCreated事件")
        void should_publish_consultant_created_event_when_creating_consultant() {
            // When
            Consultant consultant = Consultant.create(personalInfo, initialSkills, experienceLevel);
            
            // Then
            // TODO: 验证领域事件发布
            // 提示：检查事件类型、事件内容、事件数量等
        }
        
        @Test
        @DisplayName("创建咨询师时个人信息不能为null")
        void should_throw_exception_when_personal_info_is_null() {
            // When & Then
            // TODO: 验证参数验证逻辑
        }
        
        @Test
        @DisplayName("创建咨询师时可以没有初始技能")
        void should_allow_empty_initial_skills_when_creating_consultant() {
            // Given
            Set<Skill> emptySkills = new HashSet<>();
            
            // When
            Consultant consultant = Consultant.create(personalInfo, emptySkills, experienceLevel);
            
            // Then
            // TODO: 验证可以创建没有技能的咨询师
        }
    }
    
    @Nested
    @DisplayName("技能管理测试")
    class SkillManagementTests {
        
        private Consultant consultant;
        
        @BeforeEach
        void setUp() {
            consultant = Consultant.create(personalInfo, initialSkills, experienceLevel);
            consultant.clearDomainEvents(); // 清空创建事件，专注测试技能管理
        }
        
        @Test
        @DisplayName("添加新技能应该成功")
        void should_succeed_when_adding_new_skill() {
            // Given
            Skill newSkill = Skill.create("Python开发", SkillCategory.TECHNICAL);
            
            // When
            consultant.addSkill(newSkill);
            
            // Then
            // TODO: 验证技能添加结果
            // 提示：检查技能集合、技能数量、聚合修改状态等
        }
        
        @Test
        @DisplayName("添加技能应该发布SkillAdded事件")
        void should_publish_skill_added_event_when_adding_skill() {
            // Given
            Skill newSkill = Skill.create("数据分析", SkillCategory.ANALYTICAL);
            
            // When
            consultant.addSkill(newSkill);
            
            // Then
            // TODO: 验证SkillAdded事件发布
        }
        
        @Test
        @DisplayName("添加重复技能应该抛出异常")
        void should_throw_exception_when_adding_duplicate_skill() {
            // Given
            Skill existingSkill = Skill.create("Java开发", SkillCategory.TECHNICAL);
            
            // When & Then
            // TODO: 验证重复技能添加的异常处理
        }
        
        @Test
        @DisplayName("移除存在的技能应该成功")
        void should_succeed_when_removing_existing_skill() {
            // When
            consultant.removeSkill("Java开发");
            
            // Then
            // TODO: 验证技能移除结果
        }
        
        @Test
        @DisplayName("移除不存在的技能应该抛出异常")
        void should_throw_exception_when_removing_non_existing_skill() {
            // When & Then
            // TODO: 验证移除不存在技能的异常处理
        }
        
        @Test
        @DisplayName("检查拥有的技能应该返回正确结果")
        void should_return_correct_result_when_checking_skill_existence() {
            // Then
            // TODO: 验证技能存在性检查
            // 提示：测试hasSkill()和hasSkillInCategory()方法
        }
    }
    
    @Nested
    @DisplayName("状态管理测试") 
    class StatusManagementTests {
        
        private Consultant consultant;
        
        @BeforeEach
        void setUp() {
            consultant = Consultant.create(personalInfo, initialSkills, experienceLevel);
            consultant.clearDomainEvents();
        }
        
        @Test
        @DisplayName("激活咨询师应该更改状态为ACTIVE")
        void should_change_status_to_active_when_activating_consultant() {
            // When
            consultant.activate();
            
            // Then
            // TODO: 验证状态变更和事件发布
        }
        
        @Test
        @DisplayName("停用咨询师应该更改状态为INACTIVE")
        void should_change_status_to_inactive_when_deactivating_consultant() {
            // Given
            consultant.activate(); // 先激活
            consultant.clearDomainEvents();
            
            // When
            consultant.deactivate("临时不可用");
            
            // Then
            // TODO: 验证停用逻辑
        }
        
        @Test
        @DisplayName("暂停咨询师应该更改状态为SUSPENDED")
        void should_change_status_to_suspended_when_suspending_consultant() {
            // Given
            consultant.activate();
            consultant.clearDomainEvents();
            
            // When
            // TODO: 实现暂停测试
        }
    }
    
    @Nested
    @DisplayName("经验等级管理测试")
    class ExperienceLevelManagementTests {
        
        private Consultant consultant;
        
        @BeforeEach
        void setUp() {
            consultant = Consultant.create(personalInfo, initialSkills, ExperienceLevel.INTERMEDIATE);
            consultant.clearDomainEvents();
        }
        
        @Test
        @DisplayName("晋升到更高级别应该成功")
        void should_succeed_when_promoting_to_higher_level() {
            // When
            consultant.updateExperienceLevel(ExperienceLevel.SENIOR, "年度考核优秀");
            
            // Then
            // TODO: 验证级别晋升逻辑
        }
        
        @Test
        @DisplayName("降级应该抛出异常")
        void should_throw_exception_when_demoting_to_lower_level() {
            // When & Then
            // TODO: 验证不允许降级的业务规则
        }
    }
    
    @Nested
    @DisplayName("业务查询测试")
    class BusinessQueryTests {
        
        private Consultant consultant;
        
        @BeforeEach
        void setUp() {
            consultant = Consultant.create(personalInfo, initialSkills, experienceLevel);
            consultant.activate();
        }
        
        @Test
        @DisplayName("计算技能匹配度应该返回正确结果")
        void should_return_correct_score_when_calculating_skill_match() {
            // Given
            Set<String> requiredSkills = Set.of("Java开发", "需求分析", "Python开发");
            
            // When
            double matchScore = consultant.calculateSkillMatchScore(requiredSkills);
            
            // Then
            // TODO: 验证匹配度计算逻辑
            // 提示：应该基于拥有的技能比例计算
        }
        
        @Test
        @DisplayName("检查项目可用性应该考虑状态和负载")
        void should_consider_status_and_workload_when_checking_project_availability() {
            // Then
            // TODO: 验证可用性检查逻辑
        }
        
        @Test
        @DisplayName("获取指定类别技能应该返回正确列表")
        void should_return_correct_skills_when_getting_skills_by_category() {
            // When
            // TODO: 测试按类别获取技能
        }
    }
    
    @Nested
    @DisplayName("业务不变性验证测试")
    class InvariantValidationTests {
        
        @Test
        @DisplayName("验证聚合不变性应该检查所有业务规则")
        void should_check_all_business_rules_when_validating_invariants() {
            // Given
            Consultant consultant = Consultant.create(personalInfo, initialSkills, experienceLevel);
            
            // When & Then - 应该能够正常验证
            // TODO: 验证不变性检查逻辑
            assertThatNoException().isThrownBy(() -> consultant.validateInvariants());
        }
        
        @Test
        @DisplayName("无效状态应该导致验证失败")
        void should_fail_validation_when_aggregate_is_in_invalid_state() {
            // TODO: 构造无效状态并测试验证失败
        }
    }
    
    @Nested
    @DisplayName("聚合生命周期测试")
    class AggregateLifecycleTests {
        
        @Test
        @DisplayName("保存前应该验证不变性和准备事件")
        void should_validate_invariants_and_prepare_events_before_save() {
            // Given
            Consultant consultant = Consultant.create(personalInfo, initialSkills, experienceLevel);
            consultant.addSkill(Skill.create("项目管理", SkillCategory.MANAGEMENT));
            
            // When
            // TODO: 测试beforeSave钩子方法
        }
        
        @Test
        @DisplayName("保存后应该清理状态")
        void should_clean_up_state_after_save() {
            // Given
            Consultant consultant = Consultant.create(personalInfo, initialSkills, experienceLevel);
            consultant.addSkill(Skill.create("沟通协调", SkillCategory.COMMUNICATION));
            
            // When
            // TODO: 测试afterSave钩子方法
        }
    }
}