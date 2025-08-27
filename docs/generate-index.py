#!/usr/bin/env python3
"""
DDD学习文档索引生成器
自动生成学习路径导航和进度跟踪
"""

import os
import re
from pathlib import Path
from typing import List, Dict, Tuple

class DDDDocumentationIndexer:
    def __init__(self, docs_dir: str = "docs"):
        self.docs_dir = Path(docs_dir)
        self.documents = []
        self.learning_stages = {
            "第一阶段：理论基础与哲学思维": [
                "00-revision-and-overview.md",
                "01-ddd-philosophy-and-cognitive-science.md", 
                "02-mvc-to-ddd-paradigm-shift.md"
            ],
            "第二阶段：战术设计基础": [
                "03-core-modeling-concepts.md",
                "04-aggregate-design-mastery.md",
                "05-lifecycle-management.md",
                "06-domain-behavior-encapsulation.md"
            ],
            "第三阶段：战略设计与架构": [
                "07-bounded-context-deep-dive.md",
                "08-context-mapping-complete-guide.md", 
                "09-subdomain-classification-and-investment.md"
            ],
            "第四阶段：现代架构实践": [
                "10-hexagonal-architecture-modern-java.md",
                "11-modern-java-features-in-ddd.md",
                "12-basic-case-study.md"
            ],
            "第五阶段：渐进式重构与实施": [
                "13-legacy-system-refactoring.md",
                "14-progressive-ddd-transformation.md",
                "15-antipatterns-identification-and-avoidance.md"
            ],
            "第六阶段：高级架构模式": [
                "16-cqrs-deep-practice.md",
                "17-event-sourcing-implementation.md",
                "18-distributed-ddd-architecture.md"
            ],
            "第七阶段：生产环境与团队管理": [
                "19-production-best-practices.md",
                "20-ddd-applicability-and-cost-analysis.md",
                "21-team-transformation-and-capability-building.md"
            ],
            "第八阶段：前沿发展与综合实战": [
                "22-modern-ddd-trends.md",
                "23-comprehensive-case-study.md",
                "24-conclusion-and-advancement-path.md"
            ]
        }
    
    def extract_title(self, file_path: Path) -> str:
        """从Markdown文件中提取标题"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                for line in f:
                    if line.startswith('# '):
                        return line[2:].strip()
            return file_path.stem
        except Exception:
            return file_path.stem
    
    def extract_description(self, file_path: Path) -> str:
        """从文件中提取描述信息"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()
                # 查找引言部分的第一个段落
                match = re.search(r'## \*\*引言[^#]*?\*\*\s*\n\n([^#]+)', content)
                if match:
                    return match.group(1).strip()[:200] + "..."
                
                # 查找第一个段落
                lines = content.split('\n')
                for i, line in enumerate(lines):
                    if line.strip() and not line.startswith('#') and not line.startswith('>'):
                        return line.strip()[:200] + "..."
            return "DDD学习文档"
        except Exception:
            return "DDD学习文档"
    
    def check_file_exists(self, filename: str) -> bool:
        """检查文件是否存在"""
        return (self.docs_dir / filename).exists()
    
    def generate_progress_tracker(self) -> str:
        """生成学习进度跟踪表"""
        tracker = """
## 📊 学习进度跟踪

### 使用说明
在每个文档学习完成后，将对应行的 `☐` 改为 `☑`，并填写学习日期和心得。

| 阶段 | 文档 | 状态 | 学习日期 | 心得评分(1-10) | 备注 |
|------|------|------|----------|----------------|------|
"""
        
        for stage, files in self.learning_stages.items():
            for i, filename in enumerate(files):
                if self.check_file_exists(filename):
                    title = self.extract_title(self.docs_dir / filename)
                    stage_name = stage if i == 0 else ""
                    tracker += f"| {stage_name} | [{title}](./{filename}) | ☐ | | | |\n"
        
        tracker += """
### 学习统计
- 总文档数: {total_docs}
- 已完成: ___
- 完成率: ___%
- 预计完成时间: ____

### 阶段里程碑
- [ ] 第一阶段完成 - 建立DDD思维基础
- [ ] 第二阶段完成 - 掌握战术设计模式  
- [ ] 第三阶段完成 - 理解战略设计精髓
- [ ] 第四阶段完成 - 应用现代架构实践
- [ ] 第五阶段完成 - 具备重构转型能力
- [ ] 第六阶段完成 - 掌握高级架构模式
- [ ] 第七阶段完成 - 建立生产实践经验
- [ ] 第八阶段完成 - 成为DDD专家

""".format(total_docs=sum(len(files) for files in self.learning_stages.values()))
        
        return tracker
    
    def generate_learning_path_navigator(self) -> str:
        """生成学习路径导航"""
        navigator = """
## 🗺️ 学习路径导航

### 线性学习路径（推荐新手）
按阶段顺序学习，确保知识体系的完整性：

"""
        
        for stage_num, (stage, files) in enumerate(self.learning_stages.items(), 1):
            navigator += f"#### {stage}\n"
            navigator += f"**预计学习时间**: {'2-3周' if stage_num <= 4 else '3-4周'}\n\n"
            
            for filename in files:
                if self.check_file_exists(filename):
                    title = self.extract_title(self.docs_dir / filename)
                    navigator += f"- [{title}](./{filename})\n"
            navigator += "\n"
        
        navigator += """
### 主题导向学习路径

#### 🧠 理论深化路径
适合希望深入理解DDD哲学的学习者：
- [DDD哲学基础与认知科学](./01-ddd-philosophy-and-cognitive-science.md)
- [从MVC到DDD的范式转移](./02-mvc-to-ddd-paradigm-shift.md)
- [限界上下文深度解析](./07-bounded-context-deep-dive.md)
- [DDD适用性评估与成本分析](./20-ddd-applicability-and-cost-analysis.md)

#### 🛠️ 实践技能路径  
适合希望快速应用DDD的开发者：
- [建模核心概念](./03-core-modeling-concepts.md)
- [聚合设计艺术](./04-aggregate-design-mastery.md)
- [六边形架构与现代Java](./10-hexagonal-architecture-modern-java.md)
- [现有系统重构策略](./13-legacy-system-refactoring.md)

#### 🚀 高级模式路径
适合有一定基础的架构师：
- [CQRS深度实践](./16-cqrs-deep-practice.md)
- [Event Sourcing实现指南](./17-event-sourcing-implementation.md)
- [分布式DDD架构](./18-distributed-ddd-architecture.md)
- [现代DDD发展趋势](./22-modern-ddd-trends.md)

#### 🎯 项目导向路径
适合正在进行DDD项目的团队：
- [渐进式DDD改造](./14-progressive-ddd-transformation.md)
- [反模式识别与避免](./15-antipatterns-identification-and-avoidance.md)
- [生产环境最佳实践](./19-production-best-practices.md)
- [团队转型与能力建设](./21-team-transformation-and-capability-building.md)

"""
        return navigator
    
    def generate_document_status_overview(self) -> str:
        """生成文档状态概览"""
        overview = """
## 📋 文档状态概览

| 编号 | 标题 | 状态 | 字数估计 | 难度 | 重要性 |
|------|------|------|----------|------|--------|
"""
        
        doc_count = 0
        for stage, files in self.learning_stages.items():
            for filename in files:
                if self.check_file_exists(filename):
                    doc_count += 1
                    title = self.extract_title(self.docs_dir / filename)
                    file_path = self.docs_dir / filename
                    
                    # 估算字数
                    try:
                        with open(file_path, 'r', encoding='utf-8') as f:
                            content = f.read()
                            word_count = len(content.replace(' ', ''))
                    except:
                        word_count = 0
                    
                    # 根据文件名确定难度和重要性
                    if filename.startswith(('01', '02', '07', '08')):
                        difficulty = "🔥🔥🔥"
                        importance = "⭐⭐⭐"
                    elif filename.startswith(('16', '17', '18', '22')):
                        difficulty = "🔥🔥🔥🔥"
                        importance = "⭐⭐⭐"
                    elif filename.startswith(('20', '21', '24')):
                        difficulty = "🔥🔥"
                        importance = "⭐⭐⭐"
                    else:
                        difficulty = "🔥🔥"
                        importance = "⭐⭐"
                    
                    overview += f"| {doc_count:02d} | [{title}](./{filename}) | ✅ | ~{word_count//1000}k字 | {difficulty} | {importance} |\n"
        
        overview += f"""
**图例说明**:
- 🔥 难度等级 (🔥简单 🔥🔥中等 🔥🔥🔥困难 🔥🔥🔥🔥专家级)
- ⭐ 重要性 (⭐⭐基础 ⭐⭐⭐核心)
- 总计: {doc_count} 个文档

"""
        return overview
    
    def generate_index_file(self):
        """生成完整的索引文件"""
        index_content = """# 从MVC到领域驱动设计：现代Java应用架构师进阶之路 - 学习索引

> 这是一个完整的DDD学习体系，包含24个精心设计的学习文档，帮助你从MVC思维转向DDD思维，成为优秀的业务架构师。

## 📚 文档概览

本系列文档共分为8个学习阶段，24个章节，覆盖从DDD哲学基础到生产实践的完整知识体系。

### 🎯 学习目标
- 🧠 **思维转变**: 从技术思维转向业务思维
- 🛠️ **技能掌握**: 掌握DDD的完整技术体系  
- 🏗️ **架构能力**: 具备设计复杂系统的能力
- 👥 **团队领导**: 能够指导团队进行DDD转型
- 🚀 **持续发展**: 建立持续学习和进步的能力

### 📖 使用建议
1. **新手**: 建议按照线性路径学习，不要跳过基础章节
2. **有经验者**: 可以选择主题导向路径，重点学习感兴趣的领域
3. **团队学习**: 建议建立学习小组，定期讨论和分享
4. **实践导向**: 每个阶段都要结合实际项目进行练习

---
"""
        
        # 添加各个部分
        index_content += self.generate_learning_path_navigator()
        index_content += self.generate_progress_tracker()
        index_content += self.generate_document_status_overview()
        
        index_content += """
---

## 🤝 学习支持

### 社区资源
- **GitHub讨论**: 在仓库中提出问题和分享经验
- **学习小组**: 建议组建本地学习小组
- **专家指导**: 寻找有经验的DDD实践者作为导师

### 实践项目建议
1. **阶段1-2**: 重构现有的简单模块
2. **阶段3-4**: 设计一个完整的限界上下文
3. **阶段5-6**: 进行大型系统的架构重构
4. **阶段7-8**: 领导团队进行DDD转型

### 常见问题
- **Q: 学习周期多长?** A: 完整学习需要6-12个月，取决于投入时间和现有基础
- **Q: 需要什么前置知识?** A: Java基础、Spring框架、基本的架构概念
- **Q: 如何验证学习效果?** A: 通过实际项目应用和自我检测题验证

---

## 📞 反馈与改进

如果你发现文档中的问题，或者有改进建议，欢迎：
- 提交Issue报告问题
- 提交PR改进内容  
- 分享你的学习心得

让我们一起完善这套DDD学习资料，帮助更多开发者成长为优秀的架构师！

---

**"从代码工人到业务架构师的蜕变，从这里开始！"** 🚀

*最后更新: {update_time}*
""".format(update_time="2025-08-26")
        
        # 写入索引文件
        index_path = self.docs_dir / "INDEX.md"
        with open(index_path, 'w', encoding='utf-8') as f:
            f.write(index_content)
        
        print(f"✅ 索引文件已生成: {index_path}")
        return index_path

def main():
    """主函数"""
    indexer = DDDDocumentationIndexer()
    index_file = indexer.generate_index_file()
    
    print("\n📚 DDD学习文档索引生成完成!")
    print(f"📍 索引文件位置: {index_file}")
    print("\n🎯 接下来你可以:")
    print("1. 查看 INDEX.md 了解完整的学习路径")
    print("2. 从 00-revision-and-overview.md 开始学习")
    print("3. 根据自己的情况选择合适的学习路径")
    print("\n🚀 祝你学习愉快，成为优秀的架构师!")

if __name__ == "__main__":
    main()