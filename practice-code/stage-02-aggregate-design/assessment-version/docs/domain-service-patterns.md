# 领域服务设计模式

## 领域服务概述

### 什么是领域服务？

领域服务是封装不自然属于任何实体或值对象的领域逻辑的服务。当业务操作涉及多个聚合或需要访问外部系统时，使用领域服务。

**关键特征：**
1. **无状态** - 领域服务不维护业务状态
2. **业务逻辑** - 包含重要的业务规则和流程
3. **跨聚合** - 通常协调多个聚合的交互
4. **领域概念** - 服务名称来自领域专家的语言

### 领域服务 vs 应用服务 vs 基础设施服务

```
                  领域服务              应用服务              基础设施服务
职责范围          业务逻辑             流程编排              技术实现
依赖关系          领域对象             领域服务+仓储         外部系统/框架
业务价值          高                  中                   低
复杂度            业务复杂度           协调复杂度           技术复杂度
测试难度          中等                容易                 困难
示例              项目分配算法          用户注册流程         邮件发送服务
```

## WiseConsult领域服务设计

### 服务识别原则

#### 1. 跨聚合的业务操作
当业务操作需要访问和修改多个聚合时，使用领域服务：
- **项目分配** - 需要客户信息、咨询师技能、项目要求
- **成熟度评估** - 涉及客户、咨询师、评估报告
- **绩效计算** - 基于咨询师、项目、客户满意度

#### 2. 复杂的业务规则
当业务规则过于复杂，不适合放在单个实体中时：
- **定价策略** - 基于客户等级、项目类型、市场因素
- **风险评估** - 综合客户历史、项目复杂度、团队经验
- **资源优化** - 平衡咨询师工作负载和客户需求

#### 3. 算法和计算逻辑
当涉及复杂算法或计算时：
- **匹配算法** - 客户需求与咨询师能力的智能匹配
- **预测模型** - 项目交付时间预测
- **优化算法** - 资源分配优化

### 核心领域服务设计

## 服务一：项目分配服务

### 业务背景
项目分配是WiseConsult平台的核心业务流程，需要综合考虑：
- 客户需求和优先级
- 咨询师技能和可用性
- 项目类型和复杂度
- 团队协作和地理分布

### 服务接口设计
```java
public interface ProjectAssignmentService {
    /**
     * 分配咨询师到项目
     * 
     * @param projectId 项目标识
     * @param requirement 分配需求
     * @return 分配结果
     */
    AssignmentResult assignConsultantsToProject(
        ProjectId projectId, 
        AssignmentRequirement requirement
    );
    
    /**
     * 重新分配项目团队
     * 
     * @param projectId 项目标识
     * @param reason 重新分配原因
     * @return 新的分配结果
     */
    AssignmentResult reassignProject(
        ProjectId projectId, 
        ReassignmentReason reason
    );
    
    /**
     * 评估分配可行性
     * 
     * @param projectId 项目标识
     * @param consultantIds 候选咨询师列表
     * @return 可行性评估结果
     */
    FeasibilityAssessment assessAssignmentFeasibility(
        ProjectId projectId, 
        Set<ConsultantId> consultantIds
    );
}
```

### 核心业务规则
1. **技能匹配** - 咨询师技能必须满足项目要求
2. **可用性检查** - 咨询师在项目期间必须有足够的可用时间
3. **经验要求** - 项目复杂度与咨询师经验水平匹配
4. **客户偏好** - 考虑客户对咨询师的偏好和历史合作
5. **团队协作** - 确保团队成员能够有效协作
6. **负载均衡** - 避免咨询师工作负载过重

### 实现策略
```java
@DomainService
public class ProjectAssignmentServiceImpl implements ProjectAssignmentService {
    
    private final CustomerRepository customerRepository;
    private final ConsultantRepository consultantRepository;
    private final ProjectRepository projectRepository;
    private final MatchingAlgorithm matchingAlgorithm;
    
    @Override
    public AssignmentResult assignConsultantsToProject(
        ProjectId projectId, 
        AssignmentRequirement requirement
    ) {
        // 1. 加载相关聚合
        ConsultingProject project = projectRepository.findById(projectId);
        Customer customer = customerRepository.findById(project.getCustomerId());
        
        // 2. 获取候选咨询师
        List<Consultant> candidates = consultantRepository.findAvailableConsultants(
            requirement.getSkillRequirements(),
            project.getProjectPeriod()
        );
        
        // 3. 执行匹配算法
        MatchingResult matchingResult = matchingAlgorithm.match(
            project, customer, candidates, requirement
        );
        
        // 4. 验证分配结果
        validateAssignment(project, matchingResult);
        
        // 5. 更新聚合状态
        project.assignTeam(matchingResult.getAssignments());
        updateConsultantAvailability(matchingResult.getSelectedConsultants());
        
        return AssignmentResult.success(matchingResult);
    }
}
```

## 服务二：成熟度评估服务

### 业务背景
数字化成熟度评估是WiseConsult的核心价值主张，涉及：
- 评估标准的标准化
- 评估过程的一致性
- 评估结果的可比性
- 改进建议的针对性

### 服务接口设计
```java
public interface MaturityAssessmentService {
    /**
     * 创建评估任务
     */
    AssessmentTask createAssessment(
        CustomerId customerId,
        AssessmentType type,
        ConsultantId assessorId
    );
    
    /**
     * 执行评估
     */
    AssessmentReport conductAssessment(
        AssessmentTaskId taskId,
        AssessmentData data
    );
    
    /**
     * 生成改进建议
     */
    ImprovementPlan generateImprovementPlan(
        AssessmentReportId reportId,
        PlanningHorizon horizon
    );
}
```

### 评估算法设计
```java
@Component
public class MaturityAssessmentAlgorithm {
    
    /**
     * 计算综合成熟度得分
     */
    public MaturityScore calculateMaturityScore(AssessmentData data) {
        // 1. 基础能力评分
        double infrastructureScore = assessInfrastructure(data);
        
        // 2. 应用能力评分  
        double applicationScore = assessApplications(data);
        
        // 3. 数据能力评分
        double dataScore = assessDataCapability(data);
        
        // 4. 组织能力评分
        double organizationScore = assessOrganization(data);
        
        // 5. 加权计算综合得分
        return calculateWeightedScore(
            infrastructureScore, applicationScore, 
            dataScore, organizationScore
        );
    }
}
```

## 服务三：绩效评估服务

### 业务背景
咨询师绩效评估需要综合多个维度：
- 项目交付质量
- 客户满意度
- 团队协作能力
- 专业技能提升

### 服务设计
```java
public interface PerformanceEvaluationService {
    /**
     * 计算咨询师综合绩效
     */
    PerformanceScore evaluateConsultantPerformance(
        ConsultantId consultantId,
        EvaluationPeriod period
    );
    
    /**
     * 生成绩效改进建议
     */
    ImprovementSuggestion generateImprovementSuggestion(
        ConsultantId consultantId,
        PerformanceScore currentScore
    );
    
    /**
     * 更新咨询师等级
     */
    void updateConsultantGrade(
        ConsultantId consultantId,
        PerformanceScore score
    );
}
```

## 服务四：定价策略服务

### 业务背景
项目定价需要考虑多个因素：
- 客户等级和历史合作
- 项目复杂度和风险
- 市场竞争情况
- 资源成本

### 服务设计
```java
public interface PricingStrategyService {
    /**
     * 计算项目价格
     */
    PricingResult calculateProjectPrice(
        CustomerId customerId,
        ProjectRequirement requirement,
        MarketContext marketContext
    );
    
    /**
     * 生成报价方案
     */
    QuotationProposal generateQuotation(
        PricingResult pricing,
        NegotiationContext context
    );
}
```

## 领域服务实现模式

### 模式一：策略模式
当业务规则有多种实现方式时：
```java
public interface AssignmentStrategy {
    MatchingResult match(
        ConsultingProject project,
        List<Consultant> candidates,
        AssignmentRequirement requirement
    );
}

@Component
public class SkillBasedAssignmentStrategy implements AssignmentStrategy {
    // 基于技能匹配的实现
}

@Component  
public class ExperienceBasedAssignmentStrategy implements AssignmentStrategy {
    // 基于经验匹配的实现
}
```

### 模式二：模板方法模式
当业务流程固定但细节可变时：
```java
public abstract class AssessmentProcessTemplate {
    
    public final AssessmentReport process(AssessmentTask task) {
        validateTask(task);
        AssessmentData data = collectData(task);
        AssessmentScore score = calculateScore(data);
        return generateReport(task, score);
    }
    
    protected abstract AssessmentData collectData(AssessmentTask task);
    protected abstract AssessmentScore calculateScore(AssessmentData data);
}
```

### 模式三：规约模式
当业务规则复杂且需要组合时：
```java
public interface AssignmentSpecification {
    boolean isSatisfiedBy(Consultant consultant, ConsultingProject project);
}

public class SkillMatchSpecification implements AssignmentSpecification {
    // 技能匹配规约
}

public class AvailabilitySpecification implements AssignmentSpecification {
    // 可用性规约  
}

// 组合使用
public class CompositeAssignmentSpecification {
    public AssignmentSpecification skillMatch() {
        return new SkillMatchSpecification();
    }
    
    public AssignmentSpecification availability() {
        return new AvailabilitySpecification();
    }
    
    public AssignmentSpecification and(AssignmentSpecification... specs) {
        return new AndSpecification(specs);
    }
}
```

## 领域服务测试策略

### 单元测试
```java
@ExtendWith(MockitoExtension.class)
class ProjectAssignmentServiceTest {
    
    @Mock
    private CustomerRepository customerRepository;
    
    @Mock  
    private ConsultantRepository consultantRepository;
    
    @Mock
    private ProjectRepository projectRepository;
    
    @InjectMocks
    private ProjectAssignmentServiceImpl assignmentService;
    
    @Test
    void should_assign_consultant_when_skill_matches() {
        // Given
        ConsultingProject project = createTestProject();
        Consultant consultant = createTestConsultant();
        
        when(projectRepository.findById(any())).thenReturn(project);
        when(consultantRepository.findAvailableConsultants(any(), any()))
            .thenReturn(List.of(consultant));
            
        // When
        AssignmentResult result = assignmentService.assignConsultantsToProject(
            project.getId(), createAssignmentRequirement()
        );
        
        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getAssignments()).hasSize(1);
    }
}
```

### 集成测试
```java
@SpringBootTest
@Transactional
class ProjectAssignmentServiceIntegrationTest {
    
    @Autowired
    private ProjectAssignmentService assignmentService;
    
    @Test
    void should_handle_full_assignment_workflow() {
        // 测试完整的分配流程
        // 包括数据库交互、事务管理等
    }
}
```

## 领域服务设计原则

### 1. 单一职责原则
每个领域服务只负责一个明确的业务能力：
```java
// 好的设计 - 职责单一
public interface ProjectAssignmentService {
    AssignmentResult assign(...);
    AssignmentResult reassign(...);
}

// 不好的设计 - 职责混杂
public interface ProjectManagementService {
    AssignmentResult assign(...);
    void updateProgress(...);
    void generateReport(...);
    void sendNotification(...);  // 这不是领域逻辑
}
```

### 2. 依赖倒置原则
领域服务依赖抽象而非具体实现：
```java
public class ProjectAssignmentServiceImpl implements ProjectAssignmentService {
    
    // 依赖抽象的仓储接口，而非具体实现
    private final CustomerRepository customerRepository;
    private final ConsultantRepository consultantRepository;
    
    // 依赖抽象的算法接口
    private final MatchingAlgorithm matchingAlgorithm;
}
```

### 3. 开闭原则
对扩展开放，对修改封闭：
```java
// 通过策略模式支持扩展
public class ProjectAssignmentServiceImpl {
    
    private final Map<AssignmentType, AssignmentStrategy> strategies;
    
    public AssignmentResult assign(ProjectId projectId, AssignmentType type) {
        AssignmentStrategy strategy = strategies.get(type);
        return strategy.assign(projectId);
    }
}
```

## 常见设计陷阱

### 1. 贫血的领域服务
**问题**：服务只是对数据的简单操作，缺乏业务逻辑
```java
// 错误示例
public class ProjectAssignmentService {
    public void assignConsultant(ProjectId projectId, ConsultantId consultantId) {
        project.setConsultantId(consultantId);  // 只是简单的数据操作
        projectRepository.save(project);
    }
}
```

**正确做法**：封装真正的业务逻辑
```java
public class ProjectAssignmentService {
    public AssignmentResult assignConsultant(ProjectId projectId, ConsultantId consultantId) {
        // 验证技能匹配
        validateSkillMatch(project, consultant);
        
        // 检查可用性
        checkAvailability(consultant, project.getPeriod());
        
        // 执行分配业务逻辑
        Assignment assignment = createAssignment(project, consultant);
        
        return AssignmentResult.success(assignment);
    }
}
```

### 2. 过度使用领域服务
**问题**：把应该属于实体的逻辑放到服务中
```java
// 错误示例
public class CustomerService {
    public void activateCustomer(CustomerId customerId) {
        Customer customer = customerRepository.findById(customerId);
        customer.setStatus(CustomerStatus.ACTIVE);  // 这应该在Customer实体中
    }
}
```

**正确做法**：业务逻辑应该在实体中
```java
public class Customer {
    public void activate() {
        if (this.status != CustomerStatus.PROSPECTIVE) {
            throw new IllegalStateException("只有潜在客户可以激活");
        }
        this.status = CustomerStatus.ACTIVE;
        // 发布领域事件等
    }
}
```

### 3. 服务间的循环依赖
**问题**：服务A依赖服务B，服务B又依赖服务A
**解决方案**：
- 重新设计服务边界
- 提取共同的依赖到更基础的服务
- 使用领域事件解耦

## 实践检查清单

### 服务设计
- [ ] 服务职责单一明确
- [ ] 服务接口表达业务概念
- [ ] 服务是无状态的
- [ ] 避免服务间循环依赖

### 业务逻辑
- [ ] 封装重要的业务规则
- [ ] 处理跨聚合的协调逻辑
- [ ] 实现复杂的算法和计算
- [ ] 提供有意义的业务能力

### 技术实现
- [ ] 依赖抽象接口
- [ ] 支持扩展和配置
- [ ] 异常处理完善
- [ ] 日志记录充分

### 测试覆盖
- [ ] 单元测试覆盖业务逻辑
- [ ] 集成测试验证协调过程
- [ ] 边界条件测试完整
- [ ] 异常场景处理测试

领域服务是DDD中连接不同聚合的重要桥梁，正确设计和实现领域服务对于构建高质量的领域模型至关重要。