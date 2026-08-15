# 01 学习方法与 Git 流程

## 推荐方法：三层螺旋法

每个知识点按三层学习，不要先背概念：

### 第一层：最小运行

先启动接口，看到一个真实结果。

例如阶段 0：

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/stage0/chat?message=你好'
```

### 第二层：拆解代码

只回答三个问题：

1. 请求数据从哪里进入？
2. LangChain4j 生成了什么消息或请求？
3. 响应从哪里出来？

不要在第一次阅读时追求理解所有实现细节。

### 第三层：破坏与修改

故意修改一个变量或注解，观察结果变化。学习效果最好的是“改坏后能解释为什么坏”。

例如：

- 把记忆窗口从 10 改成 2。
- 把工具描述删掉。
- 把 RAG 切片大小从 120 改成 30。
- 把系统提示词改成文言文。

## 每个阶段的标准动作

```text
运行 -> 读代码 -> 做 1 个必修练习 -> 做 1 个可选练习 -> 用自己的话总结 -> Git 提交
```

每完成一个阶段，写三句话：

1. 这个组件解决什么问题？
2. 核心接口或注解是什么？
3. 我最容易在哪一步出错？

这三句话应该写进 commit message 后面的说明，或者写在自己的学习笔记里。

## 如何借助 Codex 学习

不要让 Codex 一次性生成所有阶段，也不要只复制结果。

推荐每次给 Codex 这样的上下文：

```text
请基于当前项目的 LangChain4j 1.19 代码，解释 [文件路径] 中的 [某一段代码]。
要求：
1. 只解释这一阶段涉及的概念。
2. 指出哪个部分应该由我手动修改。
3. 给出一个会观察到的行为差异。
4. 不要直接给出整套新代码，先让我尝试。
```

适合让 Codex 做的事：

- 对照官方文档核实 API 是否过时
- 检查配置错误
- 解释异常堆栈
- 为修改后的代码做编译检查
- 根据你的输出结果反推问题

不适合完全交给 Codex 的事：

- 刚接触一个概念时不看代码直接抄
- 每个阶段生成一个孤立新项目
- 把模型错误当作官方文档事实

## Git 分支策略

### 方案 A：一个主干 + 标签

适合刚开始学习：

```bash
git init
git add .
git commit -m "init: langchain4j deepseek course"

# 完成一个阶段后
git add .
git commit -m "stage-00: minimal chat"
git tag stage-00
```

优点：简单，历史连续。

### 方案 B：每个阶段一个分支

适合想保留多个实验版本：

```bash
git checkout -b stage-01-prompt
# 修改、验证、提交
git checkout main
git merge --no-ff stage-01-prompt
git tag stage-01
```

优点：可以并行试验，不怕把主干弄坏。

### 创建 GitHub 仓库

先在 GitHub 创建空仓库，然后：

```bash
git branch -M main
git remote add origin https://github.com/<你的用户名>/<仓库名>.git
git push -u origin main
git push origin --tags
```

提交前检查：

```bash
git status
git diff --check
git log --oneline -5
```

## 建议节奏

| 阶段 | 预计时间 |
|---|---|
| 0 | 0.5 天 |
| 1 | 0.5 天 |
| 2 | 1 天 |
| 3 | 1 天 |
| 4 | 1.5 天 |
| 5 | 1 天 |
| 6 | 1 天 |
| 7 | 1.5 天 |
| 8 | 2 天 |

重点是每天都有可运行结果，而不是快速翻完全部教程。
