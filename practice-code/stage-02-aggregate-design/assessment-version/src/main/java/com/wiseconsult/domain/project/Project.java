package com.wiseconsult.domain.project;

import com.wiseconsult.domain.shared.AggregateRoot;
import com.wiseconsult.domain.customer.CustomerId;
import com.wiseconsult.domain.consultant.ConsultantId;
import com.wiseconsult.domain.shared.Money;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.Set;
import java.util.List;

/**
 * 项目聚合根
 * 
 * 【业务背景】：
 * 项目是WiseConsult平台的核心业务实体，代表一个完整的数字化转型咨询服务
 * 项目连接客户需求和咨询师资源，管理整个服务交付生命周期
 * 
 * 【聚合边界】：
 * - 聚合根：Project（项目）
 * - 值对象：ProjectRequirement、ProjectAssignment、ProjectProgress等
 * - 外部引用：CustomerId、ConsultantId（通过ID引用）
 * 
 * TODO 1: 实现项目聚合根
 * 
 * 核心属性：
 * - id: ProjectId (项目标识)
 * - customerId: CustomerId (客户ID)
 * - title: String (项目标题)
 * - description: String (项目描述)
 * - requirement: ProjectRequirement (项目需求)
 * - status: ProjectStatus (项目状态)
 * - assignedConsultants: Set<ConsultantId> (分配的咨询师)
 * - estimatedBudget: Money (预估预算)
 * - actualCost: Money (实际成本)
 * - createdDate: LocalDateTime (创建时间)
 * - startDate: LocalDate (开始日期)
 * - endDate: LocalDate (结束日期)
 * - lastUpdated: LocalDateTime (最后更新时间)
 * 
 * 【学习重点】：
 * 1. 如何协调聚合内的业务规则
 * 2. 如何管理跨聚合的引用
 * 3. 如何通过领域事件解耦聚合
 * 4. 如何实现复杂的业务流程控制
 */
public class Project extends AggregateRoot<ProjectId> {
    
    // TODO 2: 定义聚合属性
    // 提示：使用private final确保不可变性，通过业务方法修改状态
    
    /**
     * TODO 3: 实现构造函数
     * 
     * @param id 项目ID
     * @param customerId 客户ID
     * @param title 项目标题
     * @param description 项目描述
     * @param requirement 项目需求
     */
    private Project(ProjectId id, CustomerId customerId, String title, 
                   String description, ProjectRequirement requirement) {
        // TODO: 实现构造函数逻辑
        super(id);
        // TODO: 初始化属性和发布创建事件
    }
    
    /**
     * TODO 4: 实现静态工厂方法 - create()
     * 
     * 创建新项目
     * 
     * @param customerId 客户ID
     * @param title 项目标题
     * @param description 项目描述
     * @param requirement 项目需求
     * @return 新创建的项目
     */
    public static Project create(CustomerId customerId, String title, 
                               String description, ProjectRequirement requirement) {
        // TODO: 实现项目创建逻辑
        // 提示：1. 参数验证 2. 创建项目 3. 发布ProjectCreated事件
        return null; // 替换为实际实现
    }
    
    /**
     * TODO 5: 实现静态工厂方法 - createWithId()
     * 
     * 使用指定ID创建项目（用于数据导入等场景）
     * 
     * @param projectId 指定的项目ID
     * @param customerId 客户ID
     * @param title 项目标题
     * @param description 项目描述
     * @param requirement 项目需求
     * @return 新创建的项目
     */
    public static Project createWithId(ProjectId projectId, CustomerId customerId, 
                                     String title, String description, 
                                     ProjectRequirement requirement) {
        // TODO: 实现指定ID的项目创建逻辑
        return null; // 替换为实际实现
    }
    
    // TODO 6: 实现getter方法（只读访问）
    // - getCustomerId()
    // - getTitle()
    // - getDescription()
    // - getRequirement()
    // - getStatus()
    // - getAssignedConsultants()
    // - getEstimatedBudget()
    // - getActualCost()
    // - getCreatedDate()
    // - getStartDate()
    // - getEndDate()
    // - getLastUpdated()
    
    /**
     * TODO 7: 实现业务行为 - submitProposal()
     * 
     * 提交项目方案
     * 
     * @param proposalDetails 方案详情
     * @param estimatedBudget 预估预算
     */
    public void submitProposal(String proposalDetails, Money estimatedBudget) {
        // TODO: 实现方案提交逻辑
        // 提示：1. 检查状态 2. 更新信息 3. 发布ProposalSubmitted事件
    }
    
    /**
     * TODO 8: 实现业务行为 - approveProject()
     * 
     * 批准项目（客户确认方案）
     * 
     * @param approvedBudget 批准的预算
     * @param plannedStartDate 计划开始日期
     * @param plannedEndDate 计划结束日期
     */
    public void approveProject(Money approvedBudget, LocalDate plannedStartDate, LocalDate plannedEndDate) {
        // TODO: 实现项目批准逻辑
        // 提示：1. 验证状态转换 2. 更新预算和时间 3. 发布ProjectApproved事件
    }
    
    /**
     * TODO 9: 实现业务行为 - assignConsultant()
     * 
     * 分配咨询师到项目
     * 
     * @param consultantId 咨询师ID
     * @param role 项目角色
     * @param assignmentDetails 分配详情
     */
    public void assignConsultant(ConsultantId consultantId, String role, String assignmentDetails) {
        // TODO: 实现咨询师分配逻辑
        // 提示：1. 验证项目状态 2. 检查重复分配 3. 添加到分配列表 4. 发布ConsultantAssigned事件
    }
    
    /**
     * TODO 10: 实现业务行为 - removeConsultant()
     * 
     * 移除项目中的咨询师
     * 
     * @param consultantId 咨询师ID
     * @param reason 移除原因
     */
    public void removeConsultant(ConsultantId consultantId, String reason) {
        // TODO: 实现咨询师移除逻辑
        // 提示：1. 验证咨询师存在 2. 从列表中移除 3. 发布ConsultantRemoved事件
    }
    
    /**
     * TODO 11: 实现业务行为 - startProject()
     * 
     * 开始项目执行
     */
    public void startProject() {
        // TODO: 实现项目开始逻辑
        // 提示：1. 验证必要条件（已分配咨询师等）2. 更新状态 3. 发布ProjectStarted事件
    }
    
    /**
     * TODO 12: 实现业务行为 - pauseProject()
     * 
     * 暂停项目
     * 
     * @param reason 暂停原因
     */
    public void pauseProject(String reason) {
        // TODO: 实现项目暂停逻辑
    }
    
    /**
     * TODO 13: 实现业务行为 - resumeProject()
     * 
     * 恢复项目
     */
    public void resumeProject() {
        // TODO: 实现项目恢复逻辑
    }
    
    /**
     * TODO 14: 实现业务行为 - completeProject()
     * 
     * 完成项目
     * 
     * @param completionNotes 完成备注
     * @param finalCost 最终成本
     */
    public void completeProject(String completionNotes, Money finalCost) {
        // TODO: 实现项目完成逻辑
        // 提示：1. 验证状态 2. 更新最终成本 3. 发布ProjectCompleted事件
    }
    
    /**
     * TODO 15: 实现业务行为 - cancelProject()
     * 
     * 取消项目
     * 
     * @param reason 取消原因
     */
    public void cancelProject(String reason) {
        // TODO: 实现项目取消逻辑
    }
    
    /**
     * TODO 16: 实现业务行为 - updateRequirement()
     * 
     * 更新项目需求
     * 
     * @param newRequirement 新需求
     */
    public void updateRequirement(ProjectRequirement newRequirement) {
        // TODO: 实现需求更新逻辑
        // 提示：1. 验证状态允许修改 2. 更新需求 3. 发布RequirementUpdated事件
    }
    
    /**
     * TODO 17: 实现业务行为 - addCost()
     * 
     * 添加项目成本
     * 
     * @param cost 新增成本
     * @param description 成本描述
     */
    public void addCost(Money cost, String description) {
        // TODO: 实现成本添加逻辑
    }
    
    /**
     * TODO 18: 实现业务行为 - isConsultantAssigned()
     * 
     * 检查咨询师是否已分配到项目
     * 
     * @param consultantId 咨询师ID
     * @return 如果已分配返回true
     */
    public boolean isConsultantAssigned(ConsultantId consultantId) {
        // TODO: 实现咨询师分配检查逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 19: 实现业务行为 - getAssignedConsultantCount()
     * 
     * 获取已分配咨询师数量
     * 
     * @return 分配的咨询师数量
     */
    public int getAssignedConsultantCount() {
        // TODO: 实现咨询师数量统计逻辑
        return 0; // 替换为实际实现
    }
    
    /**
     * TODO 20: 实现业务行为 - isOverBudget()
     * 
     * 检查是否超预算
     * 
     * @return 如果超预算返回true
     */
    public boolean isOverBudget() {
        // TODO: 实现超预算检查逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 21: 实现业务行为 - isOverdue()
     * 
     * 检查是否逾期
     * 
     * @return 如果逾期返回true
     */
    public boolean isOverdue() {
        // TODO: 实现逾期检查逻辑
        return false; // 替换为实际实现
    }
    
    /**
     * TODO 22: 实现业务行为 - getDaysRemaining()
     * 
     * 获取剩余天数
     * 
     * @return 剩余天数，负数表示逾期
     */
    public int getDaysRemaining() {
        // TODO: 实现剩余天数计算逻辑
        return 0; // 替换为实际实现
    }
    
    /**
     * TODO 23: 实现业务行为 - getProgressPercentage()
     * 
     * 获取项目进度百分比
     * 
     * @return 进度百分比(0-100)
     */
    public int getProgressPercentage() {
        // TODO: 实现进度计算逻辑
        return 0; // 替换为实际实现
    }
    
    /**
     * TODO 24: 重写validateInvariants方法
     * 
     * 验证项目聚合的业务不变性
     */
    @Override
    protected void validateInvariants() {
        super.validateInvariants();
        
        // TODO: 实现项目特定的业务规则验证
        // 提示：
        // 1. 客户ID不能为null
        // 2. 项目标题不能为空
        // 3. 项目需求不能为null
        // 4. 如果状态是IN_PROGRESS，必须有分配的咨询师
        // 5. 实际成本不能超过批准预算的一定比例
        // 6. 结束日期不能早于开始日期
    }
    
    /**
     * TODO 25: 重写toString方法
     */
    @Override
    public String toString() {
        // TODO: 实现toString方法
        return String.format("Project{id=%s, title=%s, status=%s, customer=%s}", 
                           getId(), 
                           "title", // 待实现后替换
                           "status", // 待实现后替换
                           "customerId"); // 待实现后替换
    }
}