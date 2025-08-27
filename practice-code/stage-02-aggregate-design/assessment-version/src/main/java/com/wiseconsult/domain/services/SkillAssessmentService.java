package com.wiseconsult.domain.services;

import com.wiseconsult.domain.consultant.ConsultantId;
import com.wiseconsult.domain.consultant.Skill;
import com.wiseconsult.domain.consultant.SkillCategory;
import com.wiseconsult.domain.assessment.AssessmentId;

import java.util.List;
import java.util.Set;

/**
 * 技能评估领域服务接口
 * 
 * 【领域服务职责】：
 * 1. 协调咨询师和评估聚合的交互
 * 2. 实现复杂的技能评估算法
 * 3. 管理技能认证和升级流程
 * 4. 提供技能分析和建议服务
 * 
 * 【业务背景】：
 * 技能评估是WiseConsult平台的核心功能，用于：
 * - 验证咨询师的技能水平
 * - 指导咨询师职业发展
 * - 支持项目匹配决策
 * - 维护技能数据的准确性
 * 
 * TODO 1: 完成技能评估服务接口设计
 * 
 * 【学习目标】：
 * - 理解如何设计评估类业务的服务接口
 * - 掌握技能管理的业务逻辑
 * - 学会协调多个聚合的服务设计
 * - 理解评估算法的抽象设计
 */
public interface SkillAssessmentService {
    
    /**
     * TODO 2: 定义技能评估请求值对象
     * 
     * 创建SkillAssessmentRequest值对象，包含：
     * - consultantId: ConsultantId (被评估咨询师)
     * - skillsToAssess: Set<Skill> (待评估技能)
     * - assessmentType: AssessmentType (评估类型)
     * - urgencyLevel: UrgencyLevel (紧急程度)
     * - expectedCompletion: LocalDateTime (期望完成时间)
     * - assessorPreference: ConsultantId (优选评估员)
     * - contextInformation: String (背景信息)
     */
    
    /**
     * TODO 3: 定义技能差距分析结果值对象
     * 
     * 创建SkillGapAnalysis值对象，包含：
     * - missingSkills: Set<Skill> (缺失技能)
     * - weakSkills: Set<SkillDeficiency> (薄弱技能)
     * - strengthSkills: Set<Skill> (优势技能)
     * - developmentPriority: List<SkillDevelopmentPlan> (发展优先级)
     * - estimatedLearningTime: Map<Skill, Duration> (预估学习时间)
     * - recommendedActions: List<RecommendedAction> (推荐行动)
     */
    
    /**
     * 创建技能评估
     * 
     * 【核心业务逻辑】：
     * 1. 验证评估请求的合理性
     * 2. 选择合适的评估员
     * 3. 创建评估计划和时间安排
     * 4. 初始化评估流程
     * 5. 通知相关人员
     * 
     * 【业务规则】：
     * - BR001: 咨询师不能评估自己
     * - BR002: 评估员必须具备相关技能的高级水平
     * - BR003: 同一技能在6个月内不能重复评估
     * - BR004: 高优先级评估需要优先分配资源
     * - BR005: 评估时间安排需要考虑双方的可用性
     * 
     * @param request 技能评估请求
     * @return 创建的评估ID
     * @throws IllegalArgumentException 如果请求无效
     * @throws IllegalStateException 如果咨询师状态不允许评估
     */
    AssessmentId createSkillAssessment(SkillAssessmentRequest request);
    
    /**
     * 执行技能评估
     * 
     * 【业务场景】：
     * 评估员根据评估标准对咨询师进行技能评估
     * 包括理论知识、实践能力、项目经验等多维度评估
     * 
     * 【业务规则】：
     * - 评估必须基于客观标准
     * - 需要提供具体的评估证据
     * - 评估结果需要评估员签名确认
     * 
     * @param assessmentId 评估ID
     * @param evaluationCriteria 评估标准
     * @param evidences 评估证据
     * @return 评估执行结果
     */
    AssessmentExecutionResult executeSkillEvaluation(AssessmentId assessmentId, 
                                                   EvaluationCriteria evaluationCriteria,
                                                   List<AssessmentEvidence> evidences);
    
    /**
     * 分析技能差距
     * 
     * 【业务场景】：
     * 将咨询师当前技能与目标要求进行对比
     * 识别技能差距并提供改进建议
     * 
     * @param consultantId 咨询师ID
     * @param targetSkillProfile 目标技能档案
     * @return 技能差距分析结果
     */
    SkillGapAnalysis analyzeSkillGap(ConsultantId consultantId, TargetSkillProfile targetSkillProfile);
    
    /**
     * 批量评估咨询师技能
     * 
     * 【业务场景】：
     * 在特定时期（如年度评估）批量评估多个咨询师
     * 确保评估标准的一致性和公平性
     * 
     * @param consultantIds 待评估咨询师列表
     * @param batchAssessmentCriteria 批量评估标准
     * @return 批量评估结果
     */
    BatchSkillAssessmentResult batchAssessConsultants(Set<ConsultantId> consultantIds,
                                                     BatchAssessmentCriteria batchAssessmentCriteria);
    
    /**
     * 推荐技能发展路径
     * 
     * 【业务场景】：
     * 基于咨询师当前技能水平和职业目标
     * 推荐个性化的技能发展路径
     * 
     * @param consultantId 咨询师ID
     * @param careerGoal 职业目标
     * @param timeFrame 时间范围
     * @return 技能发展路径建议
     */
    SkillDevelopmentPath recommendSkillDevelopmentPath(ConsultantId consultantId, 
                                                      CareerGoal careerGoal,
                                                      TimeFrame timeFrame);
    
    /**
     * 验证技能认证
     * 
     * 【业务场景】：
     * 验证咨询师提交的外部技能认证
     * 确保认证的真实性和有效性
     * 
     * @param consultantId 咨询师ID
     * @param certifications 待验证认证列表
     * @return 认证验证结果
     */
    CertificationValidationResult validateSkillCertifications(ConsultantId consultantId,
                                                             List<SkillCertification> certifications);
    
    /**
     * 计算技能匹配度
     * 
     * 【业务场景】：
     * 计算咨询师技能与特定需求的匹配程度
     * 支持项目分配和团队组建决策
     * 
     * @param consultantId 咨询师ID  
     * @param requiredSkills 需求技能
     * @param weightingCriteria 权重标准
     * @return 技能匹配度分析
     */
    SkillMatchingResult calculateSkillMatching(ConsultantId consultantId,
                                             Set<RequiredSkill> requiredSkills,
                                             WeightingCriteria weightingCriteria);
    
    /**
     * 生成技能报告
     * 
     * 【业务场景】：
     * 为咨询师、项目经理或HR生成详细的技能报告
     * 支持绩效评估和职业规划
     * 
     * @param consultantId 咨询师ID
     * @param reportType 报告类型
     * @param reportPeriod 报告期间
     * @return 技能报告
     */
    SkillReport generateSkillReport(ConsultantId consultantId, 
                                  SkillReportType reportType,
                                  ReportPeriod reportPeriod);
    
    /**
     * 更新技能档案
     * 
     * 【业务场景】：
     * 基于评估结果和项目经验更新咨询师技能档案
     * 保持技能信息的及时性和准确性
     * 
     * @param consultantId 咨询师ID
     * @param skillUpdates 技能更新信息
     * @param updateSource 更新来源
     * @return 更新结果
     */
    SkillProfileUpdateResult updateSkillProfile(ConsultantId consultantId,
                                              List<SkillUpdate> skillUpdates,
                                              UpdateSource updateSource);
    
    /**
     * 分析团队技能组合
     * 
     * 【业务场景】：
     * 分析项目团队的整体技能组合
     * 识别技能覆盖度和潜在风险
     * 
     * @param teamMemberIds 团队成员ID列表
     * @param projectRequirements 项目需求
     * @return 团队技能分析结果
     */
    TeamSkillAnalysis analyzeTeamSkillComposition(Set<ConsultantId> teamMemberIds,
                                                ProjectSkillRequirements projectRequirements);
    
    /**
     * 预测技能趋势
     * 
     * 【业务场景】：
     * 基于行业趋势和历史数据预测未来技能需求
     * 支持技能发展规划和培训计划制定
     * 
     * @param skillCategories 技能类别
     * @param forecastPeriod 预测期间
     * @return 技能趋势预测
     */
    SkillTrendForecast forecastSkillTrends(Set<SkillCategory> skillCategories,
                                         ForecastPeriod forecastPeriod);
}