# java-week

Java 实战练习项目：用真实业务场景里的 Bug 和 Code Review 来练基本功。

基于 Spring Boot 4 + Gradle，内嵌 Tomcat，启动后常驻在 `8080` 端口。

## 环境要求

- JDK 21
- 无需单独安装 Gradle（使用项目自带的 Gradle Wrapper）

## 启动

```bash
./gradlew bootRun
```

或在 IDEA 中直接运行 `JavaWeekApplication`。看到 `Tomcat started on port 8080` 即启动成功。

## 目录结构

```
src/main/java/com/github/colinting/javaweek
├── JavaWeekApplication.java   # Spring Boot 启动类
├── week1/                     # 第一周：找 Bug
└── week2/                     # 第二周：审 AI 写的 PR
```

## 第一周：找 Bug

每个文件是一个独立关卡，直接运行它的 `main`，目标是让所有检查通过，再回答文件末尾的问题。卡住时把文件里的 `HINT` 改成 1、2、3，会多打印提示。

| 关卡 | 文件 | 主题 |
| --- | --- | --- |
| 第 1 关 | [Day1.java](src/main/java/com/github/colinting/javaweek/week1/Day1.java) | 老客被当成了新客 |
| 第 2 关 | [Day2.java](src/main/java/com/github/colinting/javaweek/week1/Day2.java) | 凑够了 100，却没有减 |
| 第 3 关 | [Day3.java](src/main/java/com/github/colinting/javaweek/week1/Day3.java) | 月卡一开通就过期 |
| 第 4 关 | [Day4.java](src/main/java/com/github/colinting/javaweek/week1/Day4.java) | 12 月 31 日的日报 |
| 第 5 关 | [Day5.java](src/main/java/com/github/colinting/javaweek/week1/Day5.java) | 购物车里删不掉的商品 |
| 第 6 关 | [Day6.java](src/main/java/com/github/colinting/javaweek/week1/Day6.java) | AA 之后少了一分钱 |
| 第 7 关 | [Day7.java](src/main/java/com/github/colinting/javaweek/week1/Day7.java) | 库存为什么变成了 4 |

详见 [week1/README.md](src/main/java/com/github/colinting/javaweek/week1/README.md)。

## 第二周：审 AI 写的 PR

每个 PR 分三步：

1. **审**：只读 `PrN.java`，把发现的问题写进文件末尾的“审查意见”。
2. **揭晓**：运行 `PrNOnline.java`，看代码上线后会遇到什么，对照自己的意见。
3. **改**：修改 `PrN.java`，直到 `PrNOnline` 全部正常。

| PR | 文件 | 主题 |
| --- | --- | --- |
| PR 1 | [Pr1.java](src/main/java/com/github/colinting/javaweek/week2/Pr1.java) | 运费计算 |
| PR 2 | [Pr2.java](src/main/java/com/github/colinting/javaweek/week2/Pr2.java) | 支付回调 |
| PR 3 | [Pr3.java](src/main/java/com/github/colinting/javaweek/week2/Pr3.java) | 对账文件汇总 |
| PR 4 | [Pr4.java](src/main/java/com/github/colinting/javaweek/week2/Pr4.java) | 取消订单 |
| PR 5 | [Pr5.java](src/main/java/com/github/colinting/javaweek/week2/Pr5.java) | 优惠分摊 |
| PR 6 | [Pr6.java](src/main/java/com/github/colinting/javaweek/week2/Pr6.java) | 秒杀扣库存 |
| PR 7 | [Pr7.java](src/main/java/com/github/colinting/javaweek/week2/Pr7.java) | 销售日结 |

详见 [week2/README.md](src/main/java/com/github/colinting/javaweek/week2/README.md) 和 [CHECKLIST.md](src/main/java/com/github/colinting/javaweek/week2/CHECKLIST.md)。

## 规则

先自己看十分钟。文档随便查，搜索随便用。概念可以问 AI，但练习代码不要直接交给 AI。
