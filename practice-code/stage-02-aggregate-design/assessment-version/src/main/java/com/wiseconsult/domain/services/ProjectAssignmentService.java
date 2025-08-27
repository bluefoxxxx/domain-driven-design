package com.wiseconsult.domain.services;

import com.wiseconsult.domain.consultant.ConsultantId;
import com.wiseconsult.domain.customer.CustomerId;
import com.wiseconsult.domain.project.ProjectId;

import java.util.List;
import java.util.Set;

/**
 * 项目分配领域服务接口
 * 
 * 【领域服务设计原则】：
 * 1. 封装跨聚合的业务逻辑
 * 2. 协调多个聚合的交互
 * 3. 实现复杂的业务规则和算法
 * 4. 保持服务的无状态性
 * 
 * 【业务背景】：
 * 项目分配是WiseConsult平台的核心业务流程，需要综合考虑：
 * - 客户需求和优先级
 * - 咨询师技能和可用性  
 * - 项目类型和复杂度
 * - 团队协作和地理分布
 * 
 * 【学习目标】：
 * - 理解领域服务的设计原则
 * - 掌握跨聚合业务逻辑的处理
 * - 学会设计清晰的服务接口
 * - 理解复杂业务规则的封装
 */
public interface ProjectAssignmentService {
    
    /**
     * TODO 1: 定义分配需求值对象
     * 
     * 创建AssignmentRequirement值对象，包含：
     * - requiredSkills: Set<Skill> (必需技能)
     * - preferredExperienceLevel: ExperienceLevel (经验要求)
     * - teamSize: int (团队规模)
     * - projectDuration: Duration (项目周期)
     * - budgetRange: MoneyRange (预算范围)
     * - locationPreference: LocationPreference (地理位置偏好)
     * - priorityLevel: PriorityLevel (优先级)
     * - specialRequirements: Set<String> (特殊要求)
     */
    
    /**
     * TODO 2: 定义分配结果值对象
     * 
     * 创建AssignmentResult值对象，包含：
     * - success: boolean (分配是否成功)
     * - assignments: List<Assignment> (分配结果列表)
     * - confidence: double (匹配置信度 0-1)
     * - alternatives: List<Assignment> (备选方案)
     * - rejectionReasons: List<String> (拒绝原因，如果失败)
     * - estimatedCost: Money (预估成本)
     * - estimatedDuration: Duration (预估时长)
     */
    
    /**
     * TODO 3: 定义可行性评估结果值对象
     * 
     * 创建FeasibilityAssessment值对象，包含：
     * - feasible: boolean (是否可行)
     * - feasibilityScore: double (可行性评分 0-1)
     * - riskFactors: List<RiskFactor> (风险因素)
     * - recommendations: List<String> (改进建议)
     * - constraints: List<Constraint> (约束条件)
     */
    
    /**
     * 分配咨询师到项目
     * 
     * 【核心业务逻辑】：
     * 1. 验证项目状态和分配权限
     * 2. 分析项目需求和技能要求
     * 3. 搜索匹配的可用咨询师
     * 4. 执行智能匹配算法
     * 5. 验证分配结果的合理性
     * 6. 更新相关聚合状态
     * 7. 发布项目分配事件
     * 
     * 【业务规则】：
     * - BR001: 咨询师技能必须满足项目要求
     * - BR002: 咨询师在项目期间必须有足够可用时间
     * - BR003: 项目复杂度与咨询师经验水平匹配
     * - BR004: 考虑客户的咨询师偏好和历史合作
     * - BR005: 确保团队成员能够有效协作
     * - BR006: 避免咨询师工作负载过重
     * 
     * @param projectId 项目标识
     * @param requirement 分配需求
     * @return 分配结果
     * @throws IllegalArgumentException 如果参数无效
     * @throws IllegalStateException 如果项目状态不允许分配
     */
    AssignmentResult assignConsultantsToProject(ProjectId projectId, AssignmentRequirement requirement);
    
    /**
     * 重新分配项目团队
     * 
     * 【业务场景】：
     * - 原分配的咨询师不可用（请假、离职等）
     * - 项目需求发生变化，需要不同技能
     * - 客户对当前团队不满意
     * - 项目进度延迟，需要调整资源
     * 
     * 【业务规则】：
     * - 只有进行中的项目可以重新分配
     * - 重新分配需要记录变更原因
     * - 尽量保持团队稳定性，减少变动
     * - 考虑项目进度和知识传承
     * 
     * @param projectId 项目标识
     * @param reason 重新分配原因
     * @return 新的分配结果
     */
    AssignmentResult reassignProject(ProjectId projectId, ReassignmentReason reason);
    
    /**
     * 批量分配多个项目
     * 
     * 【业务场景】：
     * 在资源规划期间，需要同时为多个项目分配咨询师
     * 考虑全局资源优化和负载均衡
     * 
     * @param projectAssignmentRequests 批量分配请求
     * @return 批量分配结果
     */
    BatchAssignmentResult batchAssignProjects(List<ProjectAssignmentRequest> projectAssignmentRequests);
    
    /**
     * 评估分配可行性
     * 
     * 【业务场景】：
     * 在正式分配前，评估分配方案的可行性
     * 帮助项目经理做出更好的决策
     * 
     * @param projectId 项目标识
     * @param consultantIds 候选咨询师列表
     * @return 可行性评估结果
     */
    FeasibilityAssessment assessAssignmentFeasibility(ProjectId projectId, Set<ConsultantId> consultantIds);
    
    /**
     * 获取推荐的咨询师列表
     * 
     * 【业务场景】：
     * 为项目经理提供咨询师推荐列表
     * 基于智能匹配算法和历史数据
     * 
     * @param projectId 项目标识
     * @param requirement 需求条件
     * @param maxRecommendations 最大推荐数量
     * @return 推荐咨询师列表
     */
    List<ConsultantRecommendation> getRecommendedConsultants(
        ProjectId projectId, 
        AssignmentRequirement requirement,
        int maxRecommendations
    );
    
    /**
     * 计算资源利用率
     * 
     * 【业务场景】：
     * 分析当前资源的利用情况
     * 支持资源规划和容量管理
     * 
     * @param consultantIds 咨询师ID列表（可选，为空则分析所有）
     * @param period 分析期间
     * @return 资源利用率报告
     */
    ResourceUtilizationReport calculateResourceUtilization(
        Set<ConsultantId> consultantIds, 
        TimePeriod period
    );
    
    /**
     * 优化现有分配
     * 
     * 【业务场景】：
     * 基于当前项目状态和资源情况，优化现有的项目分配
     * 提高整体资源利用率和客户满意度
     * 
     * @param optimizationCriteria 优化标准
     * @return 优化建议
     */
    OptimizationSuggestion optimizeCurrentAssignments(OptimizationCriteria optimizationCriteria);
    
    /**
     * 预测资源需求
     * 
     * 【业务场景】：
     * 基于历史数据和项目管道，预测未来的资源需求
     * 支持招聘计划和资源准备
     * 
     * @param forecastPeriod 预测期间
     * @param projectPipeline 项目管道
     * @return 资源需求预测
     */
    ResourceDemandForecast forecastResourceDemand(
        TimePeriod forecastPeriod, 
        ProjectPipeline projectPipeline
    );
}