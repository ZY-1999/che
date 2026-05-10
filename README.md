# 车 (chē)

> Java 通用业务工具库，聚焦数据导出与动态值容器。

## 模块

### che-common

核心工具模块，提供以下能力：

**数据导出 (`export`)**
- 基于Apache POI的流式Excel导出（SXSSF），支持大数据量低内存
- 多级表头、合并单元格、自适应列宽
- 支持JavaBean、Record、ValueHolder等多种数据源
- 可扩展的单元格样式处理链（字体、对齐、背景色、格式等）

**动态值容器 (`valueHolder`)**
- `ValueHolder`：基于索引数组的动态字段容器，支持运行时增删字段
- `ValueHolderMeta`：字段元数据管理，含自动扩容策略
- 支持JavaBean/Record互转、字段排序、字段名转换（驼峰/下划线）

**反射工具 (`bean`)**
- `BeanAccessor`：统一的JavaBean & Record属性读取方法缓存，带ConcurrentHashMap缓存

**其他工具**
- 字符串、日期、JSON、Stream等通用工具类
- Jackson序列化/反序列化扩展

## 技术栈

- Java 17 / Kotlin 2.0
- Gradle 9.0
- Apache POI 5.2
- Jackson 2.18
- Lombok
- JSpecify（空安全注解）
- Kotest 5.9（测试）

## 构建

```bash
./gradlew build
```

## 测试

```bash
./gradlew test
```
