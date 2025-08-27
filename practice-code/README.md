# DDD实践代码库

本目录包含DDD实践项目的完整教学和考核代码，分为教学版本（参考答案）和考核版本（学员练习）。

## 📁 目录结构

```
practice-code/
├── README.md                    # 总体说明
├── scripts/                     # 运行和调试脚本
│   ├── setup-environment.sh     # 环境准备脚本
│   ├── run-stage.sh            # 阶段项目运行脚本
│   ├── test-stage.sh           # 阶段测试执行脚本
│   └── assessment-tool.sh      # 自动化评估脚本
├── stage-01-ddd-foundation/     # 第1阶段：DDD思维训练营
│   ├── teaching-version/        # 教学版本（参考答案）
│   ├── assessment-version/      # 考核版本（练习框架）
│   └── README.md               # 阶段说明文档
├── stage-02-aggregate-design/   # 第2阶段：聚合设计实战
├── stage-03-bounded-context/    # 第3阶段：限界上下文划分
├── stage-04-hexagonal-arch/     # 第4阶段：六边形架构实现
├── stage-05-refactoring/        # 第5阶段：渐进式重构实践
├── stage-06-advanced-patterns/  # 第6阶段：高级模式应用
├── stage-07-production-ready/   # 第7阶段：生产级系统架构
├── stage-08-comprehensive/      # 第8阶段：综合案例项目
├── common/                      # 公共组件和工具
│   ├── ddd-framework/          # DDD框架基础类
│   ├── test-utilities/         # 测试工具类
│   └── assessment-tools/       # 评估工具
└── logs/                       # 运行日志输出
```

## 🎯 设计原则

### 教学版本设计原则
1. **完整性**：提供完整的业务实现，展示最佳实践
2. **教学性**：丰富的注释和说明，阐述设计思路
3. **可追溯性**：每个设计决策都有明确的理论依据
4. **渐进性**：知识点循序渐进，符合学习规律

### 考核版本设计原则
1. **框架性**：提供基本框架，保留核心实现空白
2. **引导性**：通过TODO注释引导学员完成关键部分
3. **验证性**：包含完整测试用例验证实现正确性
4. **评估性**：便于自动化评估和人工审查

## 🏆 评分体系

每个阶段都采用统一的五维评估模型：
- **理论理解能力** (20%)：概念掌握和原理应用
- **业务建模能力** (25%)：需求分析和领域建模
- **技术实现能力** (25%)：代码质量和技术应用
- **架构设计能力** (20%)：系统设计和结构规划
- **持续改进能力** (10%)：学习反思和知识分享

## 🚀 快速开始

### 环境准备
```bash
cd practice-code
./scripts/setup-environment.sh
```

### 运行特定阶段
```bash
./scripts/run-stage.sh stage-01-ddd-foundation
```

### 执行测试评估
```bash
./scripts/test-stage.sh stage-01-ddd-foundation
./scripts/assessment-tool.sh stage-01-ddd-foundation
```

## 📚 学习路径

推荐按顺序完成8个阶段的学习：

1. **第1阶段**：建立DDD思维基础，掌握基本概念和建模方法
2. **第2阶段**：深入聚合设计，学习实体和值对象设计
3. **第3阶段**：理解限界上下文，掌握战略设计思维
4. **第4阶段**：实现六边形架构，学习现代架构模式
5. **第5阶段**：掌握重构技能，学习系统演进策略
6. **第6阶段**：应用高级模式，掌握CQRS和事件溯源
7. **第7阶段**：构建生产系统，学习微服务和DevOps
8. **第8阶段**：综合实战项目，展示完整DDD能力

---

**从概念到实践，从新手到专家的完整DDD学习之旅！** 🎓