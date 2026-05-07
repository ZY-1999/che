# ValueHolder2 精简版移植计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 仅移植 ValueHolder2 核心——动态字段存储 + Jackson 序列化, 不含计算功能(Sum/Avg/GroupSum 等)。

**Architecture:** `ValueHolderMeta` 维护字段名→索引/类型的元数据, `ValueHolder2` 通过 `Object[]` 存储值。`ValueHolder2Utils` 提供 from/clone/addField/removeField/sort/transformField 等基础操作。

**Tech Stack:** Java 17, Jackson (jackson-databind, jackson-datatype-jsr310)

---

## 移植范围 (9 个文件)

```
che-common/src/main/java/com/rika/che/utils/
├── collection/
│   └── MapUtils.java                         (新增, ValueHolderMeta 依赖)
├── calculate2/
│   ├── IValueHolder.java                     (新增)
│   ├── ValueHolderMeta.java                  (新增)
│   ├── ValueHolder2.java                     (新增, 精简版去掉 DorisValue 嵌套属性)
│   ├── ValueHolderMetaUtils.java             (新增)
│   └── ValueHolder2Utils.java                (新增, 精简版去掉 groupSum/flatten/merge/join)
└── jackson/
    ├── serializer/
    │   └── ValueHolder2Serializer.java       (新增)
    └── deserialize/
        └── ValueHolder2Deserializer.java     (新增)
```

### 不移植
Sum, Avg, SumAvgHolder, SumAvgUtils, GroupSumConfig, BigDecimal2, Class2, DorisValue, ValueTransformer, LocalDateTimeToLongTransformer, Iterables2, KpiUtils2, DataColumnUtils, valueprocessor/*, decider/*

### 适配要点

| 原依赖 | 替代方案 |
|---|---|
| Guava `Maps/Lists/Sets/Iterables/Preconditions` | 标准 Java 集合 + `Objects.requireNonNull()` |
| Lombok `@Getter/@Setter/@AllArgsConstructor/@UtilityClass/@SneakyThrows` | 手写 |
| commons-beanutils `PropertyUtils` | 删除 (精简版不需要嵌套属性访问) |
| cglib `BeanMap.create()` | Java Beans `Introspector` 反射 |
| commons-collections4 `CollectionUtils` | 手写 `isEmpty` 检查 |
| commons-lang3 `Pair` | `Map.entry()` 作为缓存 key |

---

## Task 1: MapUtils

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/collection/MapUtils.java`

- [ ] **Step 1: 创建 MapUtils**

```java
package com.rika.che.utils.collection;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class MapUtils {

    private MapUtils() {}

    public static <SK, TK, V> Map<TK, V> transformKey(Map<SK, V> map, Function<SK, TK> function) {
        if (map == null) return null;
        Map<TK, V> result = (map instanceof LinkedHashMap) ? new LinkedHashMap<>() : new java.util.HashMap<>();
        map.forEach((key, value) -> result.put(function.apply(key), value));
        return result;
    }

    public static <K, SV, TV> Map<K, TV> transformValue(Map<K, SV> map, Function<SV, TV> function) {
        if (map == null) return null;
        Map<K, TV> result = (map instanceof LinkedHashMap) ? new LinkedHashMap<>() : new java.util.HashMap<>();
        map.forEach((key, value) -> result.put(key, function.apply(value)));
        return result;
    }

    public static <SK, TK, SV, TV> Map<TK, TV> transformEntry(Map<SK, SV> map,
            Function<Map.Entry<SK, SV>, TK> keyFunction,
            Function<Map.Entry<SK, SV>, TV> valueFunction) {
        if (map == null) return null;
        Map<TK, TV> result = (map instanceof LinkedHashMap) ? new LinkedHashMap<>() : new java.util.HashMap<>();
        map.entrySet().forEach(entry -> result.put(keyFunction.apply(entry), valueFunction.apply(entry)));
        return result;
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/collection/
git commit -m "feat: add MapUtils collection utility"
```

---

## Task 2: IValueHolder 接口

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/calculate2/IValueHolder.java`

- [ ] **Step 1: 创建 IValueHolder**

```java
package com.rika.che.utils.calculate2;

import java.util.List;
import java.util.Map;

public interface IValueHolder {
    Object getValue(String field);
    List<String> getFields();
    boolean containsField(String field);
    void setValue(String field, Object value);
    Map<String, Object> values();
    <T> T getValueAs(String field);
}
```

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/calculate2/IValueHolder.java
git commit -m "feat: add IValueHolder interface"
```

---

## Task 3: ValueHolderMeta

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/calculate2/ValueHolderMeta.java`

- [ ] **Step 1: 创建 ValueHolderMeta**

移植源 `ValueHolderMeta.java`, 适配:
- `FieldMeta` 去除 Lombok, 手写 `getType()`/`getIndex()` getter 和构造函数
- `Maps.newLinkedHashMapWithExpectedSize(n)` → `new LinkedHashMap<>((int)(n / 0.75f) + 1)`
- `Preconditions.checkNotNull()` → `Objects.requireNonNull()`
- `Strings2.format()` → `com.rika.che.utils.Strings2.format()`
- `MapUtils.transformValue()` → `com.rika.che.utils.collection.MapUtils.transformValue()`
- `ValueHolderMetaUtils.cloneFieldMetaMap()` → 内联为私有静态方法 `cloneFieldMetaMap`

其余逻辑不变: 字段索引管理(BitSet)、扩容策略、`generate()`、`addFieldFrom()`、`equals()/hashCode()`、`FieldMeta` 内部类。

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/calculate2/ValueHolderMeta.java
git commit -m "feat: add ValueHolderMeta field metadata management"
```

---

## Task 4: ValueHolder2

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/calculate2/ValueHolder2.java`

- [ ] **Step 1: 创建 ValueHolder2**

移植源 `ValueHolder2.java`, 适配:
- **精简 `getValue()`**: 去掉 DorisValue 嵌套属性访问逻辑, 简化为直接取值:

```java
public Object getValue(String field) {
    if (field == null) return null;
    return getSimpleValue(field);
}
```

- 去除 `@SneakyThrows` (已不需要)
- 去除 `PropertyUtils`/`Class2`/`DorisValue` 相关 import
- `Lists.newArrayList()` → `new ArrayList<>()`
- `Maps.newHashMap()` → `new HashMap<>()`
- Jackson 注解 `@JsonDeserialize/@JsonSerialize` 保留, 路径改为 che 包
- `MultiKey` 内部类保持不变
- `Strings2.format()` → `com.rika.che.utils.Strings2.format()`

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/calculate2/ValueHolder2.java
git commit -m "feat: add ValueHolder2 dynamic value storage"
```

---

## Task 5: ValueHolderMetaUtils

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/calculate2/ValueHolderMetaUtils.java`

- [ ] **Step 1: 创建 ValueHolderMetaUtils**

移植源 `ValueHolderMetaUtils.java`, 适配:
- 去除 `@UtilityClass` → 私有构造
- `Pair<Class<?>, Boolean>` 缓存 key → 用 `Map.entry(clazz, snakeCase)`
- `Maps.newConcurrentMap()` → `new ConcurrentHashMap<>()`
- `Maps.newLinkedHashMap()/newHashMap()` → 标准 Java
- `Lists.newArrayList()` → `new ArrayList<>()`
- `Sets.newHashSet()` → `new HashSet<>()`
- `AssertionException` → `RuntimeException`
- `BeanMap.create()` 替换为 Java Beans Introspector 反射:

```java
static Map<String, Object> beanToMap(Object source, boolean snakeCase) {
    Map<String, Object> map = new LinkedHashMap<>();
    try {
        for (java.beans.PropertyDescriptor pd :
                java.beans.Introspector.getBeanInfo(source.getClass()).getPropertyDescriptors()) {
            if (pd.getReadMethod() != null && !"class".equals(pd.getName())) {
                Object value = pd.getReadMethod().invoke(source);
                String key = snakeCase ? Strings2.camelToUnderscore(pd.getName()) : pd.getName();
                map.put(key, value);
            }
        }
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
    return map;
}
```

保留方法: `clone()`, `cloneFieldMetaMap()`, `fromFieldTypeMap()`, `fromValueMap()`, `putFieldTypeMap()`, `createValueHolderMetaByClazz()`, `buildValueHolderMeta()`, `getAllField()`。

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/calculate2/ValueHolderMetaUtils.java
git commit -m "feat: add ValueHolderMetaUtils metadata utility"
```

---

## Task 6: ValueHolder2Utils (精简版)

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/calculate2/ValueHolder2Utils.java`

- [ ] **Step 1: 创建精简版 ValueHolder2Utils**

从源文件中**仅提取以下方法**, 去除所有 groupSum/flatten/merge/join/Sum/Avg 相关:

**保留的方法:**
- `from(Object)` / `from(Object, boolean)` — POJO → ValueHolder2 (用 Introspector 替代 BeanMap)
- `fromMap(Map<String, Object>)` — Map → ValueHolder2
- `clone(ValueHolder2)` / `clone(List<ValueHolder2>)`
- `addField(...)` — 所有重载
- `removeField(...)` — 所有重载
- `replaceField(...)` — 所有重载
- `containsField(List<ValueHolder2>, String)`
- `sort(...)` / `reverseSort(...)` — 所有重载
- `transformField(...)` / `underscoreField(...)` / `camelField(...)`
- `ofMultiKey(...)` / `ofMultiKeyNotNull(...)`
- `alignValueHolderMeta(...)` (私有, addField/sort 依赖)

**删除的方法:**
- `groupSum(...)` — 所有重载
- `flatten(...)` — 所有重载
- `mergeBy(...)` — 所有重载
- `joinBy(...)` — 所有重载
- `findWidestValueHolderMeta(...)` / `findUnionValueHolderMeta(...)` (仅 merge/groupSum 用)
- `checkCompatible(...)` / `isFieldsCompatible(...)`
- `checkSameFields(...)`
- `getZeroForNumberType(...)`

**适配:**
- `@UtilityClass` → 私有构造 + 静态方法
- `CollectionUtils.isEmpty/isNotEmpty` → 手写判空
- `Preconditions.checkNotNull/checkArgument` → `Objects.requireNonNull()` / if + throw
- `Iterables.getLast()` → `list.get(list.size() - 1)` 内联 helper
- `Iterables.concat()` → `Streams2.concat()`
- `Streams2.*` → `com.rika.che.utils.Streams2`
- `MapUtils.*` → `com.rika.che.utils.collection.MapUtils`
- `Strings2.*` → `com.rika.che.utils.Strings2`
- `Lists/Maps/Sets` 工厂 → 标准 Java
- `AssertionException` → `RuntimeException`
- `from()` 中 `ValueHolder`/`Sum`/`Avg` 分支 → **只保留** `ValueHolder2` 分支:

```java
public static ValueHolder2 from(Object source) {
    return from(source, false);
}

public static ValueHolder2 from(Object source, boolean snakeCase) {
    if (source instanceof ValueHolder2) return (ValueHolder2) source;
    ValueHolderMeta meta = ValueHolderMetaUtils.createValueHolderMetaByClazz(source.getClass(), snakeCase);
    Map<String, Object> valueMap = ValueHolderMetaUtils.beanToMap(source, snakeCase);
    return meta.generate(valueMap);
}
```

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/calculate2/ValueHolder2Utils.java
git commit -m "feat: add simplified ValueHolder2Utils (from/clone/addField/sort/transform)"
```

---

## Task 7: Jackson 序列化/反序列化

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/jackson/serializer/ValueHolder2Serializer.java`
- Create: `che-common/src/main/java/com/rika/che/utils/jackson/deserialize/ValueHolder2Deserializer.java`

- [ ] **Step 1: 创建 ValueHolder2Serializer**

移植源文件, 改包名为 `com.rika.che.utils.jackson.serializer`, 引用 `com.rika.che.utils.calculate2.IValueHolder`。逻辑无需改动。

- [ ] **Step 2: 创建 ValueHolder2Deserializer**

移植源文件, 改包名为 `com.rika.che.utils.jackson.deserialize`, 适配:
- `org.apache.commons.compress.utils.Lists` → `new ArrayList<>()`
- `Date2.isLocalDatePattern()` / `Date2.parseLocalDate()` → `com.rika.che.utils.Date2`

- [ ] **Step 3: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/jackson/
git commit -m "feat: add ValueHolder2 Jackson serializer and deserializer"
```

---

## Task 8: 编译验证

- [ ] **Step 1: 确认无需额外依赖**

`che-common/build.gradle.kts` 已包含 jackson-databind + jackson-datatype-jsr310, 无需修改。

- [ ] **Step 2: 运行编译**

Run: `./gradlew :che-common:compileJava`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: 修复编译问题 (如有)**

检查所有 import 路径是否正确指向 `com.rika.che` 包。

- [ ] **Step 4: Commit (如有修复)**

```bash
git add -A && git commit -m "fix: resolve compilation issues"
```
