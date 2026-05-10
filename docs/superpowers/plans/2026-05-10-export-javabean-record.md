# Export JavaBean & Record 支持 — 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 扩展 Export2 导出模块，支持 JavaBean 和 record class 作为数据源，与现有 IValueHolder 并行使用。

**Architecture:** 引入 ValueProvider 适配器层，在 export0 入口处统一将 `List<T>` 预转换为 `List<ValueProvider>`。DataColumn 添加泛型 `<T>`，内部链路全部基于 ValueProvider 运行，回调函数通过 `ValueProvider.getSource()` 传递原始对象。

**Tech Stack:** Java 17, Lombok, Apache POI, Kotest (测试), Gradle

---

## 文件结构

### 新建文件

| 文件 | 职责 |
|---|---|
| `che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueProvider.java` | 统一取值接口 + getSource() |
| `che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueHolderValueProvider.java` | 包装 IValueHolder |
| `che-common/src/main/java/com/rika/che/utils/export/valueprovider/JavaBeanValueProvider.java` | getter 反射适配 |
| `che-common/src/main/java/com/rika/che/utils/export/valueprovider/RecordValueProvider.java` | record component 适配 |
| `che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueProviderFactory.java` | 工厂：根据类型选择适配器 |
| `che-common/src/test/kotlin/com/rika/che/utils/export/ValueProviderFactoryTest.kt` | 适配器 + 工厂测试 |

### 修改文件

| 文件 | 变更概要 |
|---|---|
| `valueobject/DataColumn.java` | 添加 `<T>` 泛型，函数签名 `IValueHolder` → `T` |
| `valueobject/ExportValueContext.java` | `IValueHolder` → `ValueProvider` |
| `valueobject/CellStyleContext.java` | `IValueHolder` → `ValueProvider` |
| `valueobject/MergeCellMetadata.java` | `DataColumn` → `DataColumn<?>` |
| `valueobject/ExportContext.java` | `List<DataColumn>` → `List<DataColumn<?>>` |
| `processor/value/ExportValueProcessorChain.java` | `IValueHolder` → `ValueProvider` |
| `processor/value/SimpleValueExtractProcessor.java` | 通过 ValueProvider 取值 |
| `processor/value/ExportRenderValueExtractProcessor.java` | 通过 getSource() 传递给回调 |
| `processor/cell/CellProcessor.java` | `IValueHolder` → `ValueProvider` |
| `processor/cell/CellProcessorChain.java` | `IValueHolder` → `ValueProvider` |
| `processor/cell/SetCellValueProcessor.java` | hyperlink 回调用 getSource() |
| `processor/cell/SetCellStyleProcessor.java` | `IValueHolder` → `ValueProvider` |
| `processor/cell/CellCommentProcessor.java` | noteRenderer 回调用 getSource() |
| `processor/style/CellStyleProcessorChain.java` | `IValueHolder` → `ValueProvider` |
| `processor/style/CustomBackgroundColorCellStyleProcessor.java` | dynamicBackgroundColor 回调用 getSource() |
| `policy/RowWritePolicy.java` | `IValueHolder` → `ValueProvider` |
| `policy/DefaultRowWritePolicy.java` | `IValueHolder` → `ValueProvider` |
| `RowWriter.java` | `IValueHolder` → `ValueProvider` |
| `Export2.java` | 新增 `<T>` 泛型入口 + 统一预转换 |

---

## Task 1: ValueProvider 接口

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueProvider.java`

- [ ] **Step 1: 创建 ValueProvider 接口**

```java
package com.rika.che.utils.export.valueprovider;

public interface ValueProvider {

    Object getValue(String key);

    Object getSource();
}
```

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueProvider.java
git commit -m "feat: add ValueProvider interface for export data source abstraction"
```

---

## Task 2: ValueHolderValueProvider

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueHolderValueProvider.java`

- [ ] **Step 1: 创建 ValueHolderValueProvider**

```java
package com.rika.che.utils.export.valueprovider;

import java.util.Objects;

import com.rika.che.utils.valueHolder.IValueHolder;

public class ValueHolderValueProvider implements ValueProvider {

    private final IValueHolder valueHolder;

    public ValueHolderValueProvider(IValueHolder valueHolder) {
        this.valueHolder = Objects.requireNonNull(valueHolder);
    }

    @Override
    public Object getValue(String key) {
        return valueHolder.getValue(key);
    }

    @Override
    public Object getSource() {
        return valueHolder;
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueHolderValueProvider.java
git commit -m "feat: add ValueHolderValueProvider adapter"
```

---

## Task 3: JavaBeanValueProvider

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/export/valueprovider/JavaBeanValueProvider.java`

- [ ] **Step 1: 创建 JavaBeanValueProvider**

key 映射规则：key 作为 getter 方法名前缀，首字母大写，如 key=`name` → `getName()`。

```java
package com.rika.che.utils.export.valueprovider;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class JavaBeanValueProvider implements ValueProvider {

    private static final Map<Class<?>, Map<String, Method>> CLASS_GETTER_CACHE = new ConcurrentHashMap<>();

    private final Object bean;
    private final Map<String, Method> getterMap;

    public JavaBeanValueProvider(Object bean) {
        this.bean = Objects.requireNonNull(bean);
        this.getterMap = CLASS_GETTER_CACHE.computeIfAbsent(bean.getClass(), JavaBeanValueProvider::resolveGetters);
    }

    @Override
    public Object getValue(String key) {
        Method getter = getterMap.get(key);
        if (getter == null) {
            return null;
        }
        try {
            return getter.invoke(bean);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getter for key: " + key, e);
        }
    }

    @Override
    public Object getSource() {
        return bean;
    }

    private static Map<String, Method> resolveGetters(Class<?> clazz) {
        try {
            BeanInfo beanInfo = Introspector.getBeanInfo(clazz);
            Map<String, Method> getters = new ConcurrentHashMap<>();
            for (PropertyDescriptor pd : beanInfo.getPropertyDescriptors()) {
                if (pd.getReadMethod() != null && !"class".equals(pd.getName())) {
                    getters.put(pd.getName(), pd.getReadMethod());
                }
            }
            return getters;
        } catch (IntrospectionException e) {
            throw new RuntimeException("Failed to introspect class: " + clazz.getName(), e);
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/valueprovider/JavaBeanValueProvider.java
git commit -m "feat: add JavaBeanValueProvider with getter reflection and cache"
```

---

## Task 4: RecordValueProvider

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/export/valueprovider/RecordValueProvider.java`

- [ ] **Step 1: 创建 RecordValueProvider**

通过 `Class.getRecordComponents()` 获取组件，key 匹配组件名，调用其 accessor 方法。

```java
package com.rika.che.utils.export.valueprovider;

import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class RecordValueProvider implements ValueProvider {

    private static final Map<Class<?>, Map<String, Method>> CLASS_ACCESSOR_CACHE = new ConcurrentHashMap<>();

    private final Object record;
    private final Map<String, Method> accessorMap;

    public RecordValueProvider(Object record) {
        if (!record.getClass().isRecord()) {
            throw new IllegalArgumentException("Object is not a record: " + record.getClass().getName());
        }
        this.record = record;
        this.accessorMap = CLASS_ACCESSOR_CACHE.computeIfAbsent(record.getClass(), RecordValueProvider::resolveAccessors);
    }

    @Override
    public Object getValue(String key) {
        Method accessor = accessorMap.get(key);
        if (accessor == null) {
            return null;
        }
        try {
            return accessor.invoke(record);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke accessor for key: " + key, e);
        }
    }

    @Override
    public Object getSource() {
        return record;
    }

    private static Map<String, Method> resolveAccessors(Class<?> clazz) {
        Map<String, Method> accessors = new ConcurrentHashMap<>();
        for (RecordComponent component : clazz.getRecordComponents()) {
            accessors.put(component.getName(), component.getAccessor());
        }
        return accessors;
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/valueprovider/RecordValueProvider.java
git commit -m "feat: add RecordValueProvider with component accessor and cache"
```

---

## Task 5: ValueProviderFactory + 测试

**Files:**
- Create: `che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueProviderFactory.java`
- Create: `che-common/src/test/kotlin/com/rika/che/utils/export/ValueProviderFactoryTest.kt`

- [ ] **Step 1: 创建 ValueProviderFactory**

```java
package com.rika.che.utils.export.valueprovider;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import com.rika.che.utils.valueHolder.IValueHolder;

public class ValueProviderFactory {

    public static ValueProvider create(Object source) {
        if (source instanceof IValueHolder) {
            return new ValueHolderValueProvider((IValueHolder) source);
        }
        if (source.getClass().isRecord()) {
            return new RecordValueProvider(source);
        }
        return new JavaBeanValueProvider(source);
    }

    public static List<ValueProvider> createAll(List<?> sources) {
        if (sources == null || sources.isEmpty()) {
            return Collections.emptyList();
        }
        return sources.stream().map(ValueProviderFactory::create).collect(Collectors.toList());
    }
}
```

- [ ] **Step 2: 创建测试**

```kotlin
package com.rika.che.utils.export

import com.rika.che.utils.export.valueprovider.ValueProviderFactory
import com.rika.che.utils.valueHolder.ValueHolder
import com.rika.che.utils.valueHolder.ValueHolderMeta
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class ValueProviderFactoryTest : StringSpec({

    // ---- ValueHolder 适配 ----

    "ValueHolderValueProvider 通过 key 取值" {
        val meta = ValueHolderMeta(2)
        meta.addField("name", String::class.java)
        meta.addField("age", Int::class.java)
        val holder = meta.generate()
        holder.setValue("name", "Alice")
        holder.setValue("age", 30)

        val provider = ValueProviderFactory.create(holder)
        provider.getValue("name") shouldBe "Alice"
        provider.getValue("age") shouldBe 30
        provider.getValue("unknown") shouldBe null
        provider.getSource() shouldBe holder
    }

    // ---- JavaBean 适配 ----

    data class SampleBean(val name: String, val age: Int)

    "JavaBeanValueProvider 通过 getter 取值" {
        val bean = SampleBean("Bob", 25)
        val provider = ValueProviderFactory.create(bean)
        provider.getValue("name") shouldBe "Bob"
        provider.getValue("age") shouldBe 25
        provider.getValue("unknown") shouldBe null
        provider.getSource() shouldBe bean
    }

    // ---- Record 适配 ----

    record class UserRecord(val name: String, val age: Int)

    "RecordValueProvider 通过 accessor 取值" {
        val record = UserRecord("Charlie", 35)
        val provider = ValueProviderFactory.create(record)
        provider.getValue("name") shouldBe "Charlie"
        provider.getValue("age") shouldBe 35
        provider.getValue("unknown") shouldBe null
        provider.getSource() shouldBe record
    }

    // ---- 工厂自动选择 ----

    "ValueProviderFactory 对 IValueHolder 选择 ValueHolderValueProvider" {
        val holder = ValueHolder.empty()
        val provider = ValueProviderFactory.create(holder)
        provider.shouldNotBeNull()
    }

    "ValueProviderFactory 对 record 选择 RecordValueProvider" {
        val record = UserRecord("Test", 1)
        val provider = ValueProviderFactory.create(record)
        provider.getValue("name") shouldBe "Test"
    }

    "ValueProviderFactory 对普通对象选择 JavaBeanValueProvider" {
        val bean = SampleBean("Test", 1)
        val provider = ValueProviderFactory.create(bean)
        provider.getValue("name") shouldBe "Test"
    }

    "ValueProviderFactory.createAll 批量转换" {
        val beans = listOf(SampleBean("A", 1), SampleBean("B", 2))
        val providers = ValueProviderFactory.createAll(beans)
        providers.size shouldBe 2
        providers[0].getValue("name") shouldBe "A"
        providers[1].getValue("name") shouldBe "B"
    }

    "ValueProviderFactory.createAll 空列表返回空" {
        val providers = ValueProviderFactory.createAll(emptyList<Any>())
        providers.isEmpty() shouldBe true
    }
})
```

- [ ] **Step 3: 运行测试**

Run: `./gradlew :che-common:test --tests "com.rika.che.utils.export.ValueProviderFactoryTest"`
Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/valueprovider/ValueProviderFactory.java che-common/src/test/kotlin/com/rika/che/utils/export/ValueProviderFactoryTest.kt
git commit -m "feat: add ValueProviderFactory with Kotest tests"
```

---

## Task 6: DataColumn 添加泛型 `<T>`

**Files:**
- Modify: `che-common/src/main/java/com/rika/che/utils/export/valueobject/DataColumn.java`

- [ ] **Step 1: 修改 DataColumn 类定义**

将 `public class DataColumn` 改为 `public class DataColumn<T>`，所有 `IValueHolder` 的函数类型改为 `T`：

```java
package com.rika.che.utils.export.valueobject;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
@AllArgsConstructor
public class DataColumn<T> {

    private String key;

    private String title;

    private List<DataColumn<T>> children;

    private BiFunction<T, DataColumn<T>, Object> valueRenderer;

    private Function<T, String> hyperlink;

    private ColumnFormat format;

    private boolean forceString;

    private List<String> dimensions;

    @Builder.Default
    private boolean dimensionAsPrefix = true;

    private Float headerHeight;

    private String headerNote;

    private Boolean boldHeader;

    private Color headerBackgroundColor;

    private HorizontalAlignment headerAlignment;

    private IndexedColors headerFontColor;

    private Integer width;

    private boolean wrapText;

    private HorizontalAlignment alignment;

    private IndexedColors backgroundColor;

    private BiFunction<T, DataColumn<T>, Color> dynamicBackgroundColor;

    private BiFunction<T, DataColumn<T>, String> noteRenderer;

    private boolean mergeVertically;

    private List<String> mergeGroupKeys;

    private boolean followFirstColumnMerge;

    private DataColumn() {
    }

    public static <T> DataColumn<T> hyperlink(String title, String key, Function<T, String> hyperlink) {
        return DataColumn.<T>builder().title(title).key(key).hyperlink(hyperlink).build();
    }

    public static <T> DataColumn<T> valueRenderer(String key, BiFunction<T, DataColumn<T>, Object> valueRenderer) {
        return DataColumn.<T>builder().key(key).valueRenderer(valueRenderer).build();
    }

    public static <T> DataColumn<T> noteRenderer(String key, BiFunction<T, DataColumn<T>, String> noteRenderer) {
        return DataColumn.<T>builder().key(key).noteRenderer(noteRenderer).build();
    }

    public static <T> DataColumn<T> of(String key) {
        return DataColumn.<T>builder().key(key).build();
    }

    public static <T> DataColumn<T> of(String title, String key) {
        return DataColumn.<T>builder().title(title).key(key).build();
    }

    public static <T> DataColumn<T> headerNote(String title, String key, String headerNote) {
        return DataColumn.<T>builder().title(title).key(key).headerNote(headerNote).build();
    }

    public static <T> DataColumn<T> dimension(String title, String key, List<String> dimensions) {
        return DataColumn.<T>builder().title(title).key(key).dimensions(dimensions).build();
    }

    public static <T> DataColumn<T> dimension(String title, String key, boolean dimensionAsPrefix, List<String> dimensions) {
        return DataColumn.<T>builder().title(title).key(key).dimensions(dimensions).dimensionAsPrefix(dimensionAsPrefix).build();
    }

    public static <T> DataColumn<T> dimension(String title, String key, String... dimensions) {
        return DataColumn.<T>builder().title(title).key(key).dimensions(Arrays.asList(dimensions)).build();
    }

    public static <T> DataColumn<T> dimension(String title, String key, boolean dimensionAsPrefix, String... dimensions) {
        return DataColumn.<T>builder().title(title).key(key).dimensionAsPrefix(dimensionAsPrefix).dimensions(Arrays.asList(dimensions)).build();
    }

    public static <T> DataColumn<T> of(String title, String key, ColumnFormat format) {
        return DataColumn.<T>builder().title(title).key(key).format(format).build();
    }

    public static <T> DataColumn<T> valueRenderer(String title, String key, BiFunction<T, DataColumn<T>, Object> valueRenderer) {
        return DataColumn.<T>builder().title(title).key(key).valueRenderer(valueRenderer).build();
    }

    public static <T> DataColumn<T> valueRenderer(String title, String key, BiFunction<T, DataColumn<T>, Object> valueRenderer, ColumnFormat format) {
        return DataColumn.<T>builder().title(title).key(key).valueRenderer(valueRenderer).format(format).build();
    }

    public static <T> DataColumn<T> noteRenderer(String title, String key, BiFunction<T, DataColumn<T>, String> noteRenderer) {
        return DataColumn.<T>builder().title(title).key(key).noteRenderer(noteRenderer).build();
    }

    public static <T> DataColumn<T> noteRenderer(String title, String key, BiFunction<T, DataColumn<T>, String> noteRenderer, ColumnFormat format) {
        return DataColumn.<T>builder().title(title).key(key).noteRenderer(noteRenderer).format(format).build();
    }

    public static <T> DataColumn<T> of(String title, List<DataColumn<T>> children) {
        return DataColumn.<T>builder().title(title).children(children).build();
    }

    public static <T> DataColumn<T> of(String title, List<DataColumn<T>> children, String headerNote) {
        return DataColumn.<T>builder().title(title).headerNote(headerNote).children(children).build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataColumn<?> column = (DataColumn<?>) o;
        return Objects.equals(key, column.key) && Objects.equals(format, column.format);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, format);
    }
}
```

关键变更点：
1. 类声明 `DataColumn<T>`
2. `children` 类型 `List<DataColumn<T>>`
3. 四个函数字段的参数从 `IValueHolder` 改为 `T`
4. 所有静态工厂方法添加 `<T>` 泛型声明
5. 删除 `import com.rika.che.utils.valueHolder.IValueHolder`
6. `equals` 中比较改为 `DataColumn<?>`

- [ ] **Step 2: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/valueobject/DataColumn.java
git commit -m "refactor: add generic <T> to DataColumn and function signatures"
```

---

## Task 7: 更新 Value Object 层

**Files:**
- Modify: `che-common/src/main/java/com/rika/che/utils/export/valueobject/ExportValueContext.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/valueobject/CellStyleContext.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/valueobject/MergeCellMetadata.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/valueobject/ExportContext.java`

- [ ] **Step 1: 修改 ExportValueContext — IValueHolder → ValueProvider**

将 `IValueHolder valueHolder` 改为 `ValueProvider valueProvider`，更新 import：

```java
package com.rika.che.utils.export.valueobject;

import com.rika.che.utils.export.valueprovider.ValueProvider;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExportValueContext {
    private DataColumn<?> dataColumn;
    private ValueProvider valueProvider;
    private int columnIndex;
}
```

注意 DataColumn 也改为 `DataColumn<?>`。

- [ ] **Step 2: 修改 CellStyleContext — IValueHolder → ValueProvider**

```java
package com.rika.che.utils.export.valueobject;

import com.rika.che.utils.export.valueprovider.ValueProvider;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CellStyleContext {
    private DataColumn<?> dataColumn;
    private ValueProvider valueProvider;
}
```

- [ ] **Step 3: 修改 MergeCellMetadata — DataColumn → DataColumn<?>**

字段 `private DataColumn sourceColumn` 改为 `private DataColumn<?> sourceColumn`。

- [ ] **Step 4: 修改 ExportContext — List<DataColumn> → List<DataColumn<?>>**

字段 `private List<DataColumn> leafColumns` 改为 `private List<DataColumn<?>> leafColumns`。

- [ ] **Step 5: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/valueobject/ExportValueContext.java che-common/src/main/java/com/rika/che/utils/export/valueobject/CellStyleContext.java che-common/src/main/java/com/rika/che/utils/export/valueobject/MergeCellMetadata.java che-common/src/main/java/com/rika/che/utils/export/valueobject/ExportContext.java
git commit -m "refactor: update value objects to use ValueProvider and DataColumn<?>"
```

---

## Task 8: 更新 Value Processor 层

**Files:**
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/value/ExportValueProcessorChain.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/value/SimpleValueExtractProcessor.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/value/ExportRenderValueExtractProcessor.java`

- [ ] **Step 1: 修改 ExportValueProcessorChain — IValueHolder → ValueProvider**

将 `applyExportValueProcessors` 方法签名中的 `IValueHolder` 改为 `ValueProvider`，构造 `ExportValueContext` 时使用 `valueProvider`：

```java
package com.rika.che.utils.export.processor.value;

import java.util.List;

import org.apache.commons.compress.utils.Lists;

import com.rika.che.utils.export.valueprovider.ValueProvider;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

public class ExportValueProcessorChain {

    private static final List<ExportValueProcessor> EXPORT_VALUE_PROCESSORS = Lists.newArrayList();

    static {
        EXPORT_VALUE_PROCESSORS.add(new TitleValueProcessor());
        EXPORT_VALUE_PROCESSORS.add(new SimpleValueExtractProcessor());
        EXPORT_VALUE_PROCESSORS.add(new ExportRenderValueExtractProcessor());
        EXPORT_VALUE_PROCESSORS.add(new TextFormatProcessor());
        EXPORT_VALUE_PROCESSORS.add(new MaximumColumnWidthCacheProcessor());
    }

    public static Object applyExportValueProcessors(DataColumn<?> dataColumn, ValueProvider valueProvider, int columnIndex) {
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        RowStage activeStage = exportContext.getActiveStage();
        ExportValueContext exportValueContext = new ExportValueContext(dataColumn, valueProvider, columnIndex);
        ValueWrapper valueWrapper = new ValueWrapper(null);

        for (ExportValueProcessor exportValueProcessor : EXPORT_VALUE_PROCESSORS) {
            if (exportValueProcessor.support(activeStage)) {
                exportValueProcessor.doProcess(exportValueContext, valueWrapper);
            }
        }
        return valueWrapper.getValue();
    }
}
```

- [ ] **Step 2: 修改 SimpleValueExtractProcessor — 通过 ValueProvider 取值**

```java
package com.rika.che.utils.export.processor.value;

import java.util.Set;

import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;

public class SimpleValueExtractProcessor implements ExportValueProcessor {

    @Override
    public void doProcess(ExportValueContext context, ValueWrapper valueWrapper) {
        valueWrapper.setValue(context.getValueProvider().getValue(context.getDataColumn().getKey()));
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
```

- [ ] **Step 3: 修改 ExportRenderValueExtractProcessor — 通过 getSource() 传递给回调**

```java
package com.rika.che.utils.export.processor.value;

import java.util.Set;

import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;
import com.google.common.collect.ImmutableSet;

@SuppressWarnings("unchecked")
public class ExportRenderValueExtractProcessor implements ExportValueProcessor {

    @Override
    public void doProcess(ExportValueContext context, ValueWrapper valueWrapper) {
        if (context.getDataColumn().getValueRenderer() != null) {
            valueWrapper.setValue(context.getDataColumn().getValueRenderer().apply(
                    (Object) context.getValueProvider().getSource(), context.getDataColumn()));
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return ImmutableSet.of(RowStage.NORMAL);
    }
}
```

注意：`(Object)` 强转是因为 DataColumn 的 valueRenderer 签名是 `BiFunction<T, DataColumn<T>, Object>`，但泛型擦除后实际接受 Object。调用方在定义 DataColumn 时享有编译期类型安全。

- [ ] **Step 4: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/processor/value/ExportValueProcessorChain.java che-common/src/main/java/com/rika/che/utils/export/processor/value/SimpleValueExtractProcessor.java che-common/src/main/java/com/rika/che/utils/export/processor/value/ExportRenderValueExtractProcessor.java
git commit -m "refactor: update value processors to use ValueProvider"
```

---

## Task 9: 更新 Cell Processor 层

**Files:**
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/cell/CellProcessor.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/cell/CellProcessorChain.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/cell/SetCellValueProcessor.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/cell/SetCellStyleProcessor.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/cell/CellCommentProcessor.java`

- [ ] **Step 1: 修改 CellProcessor 接口**

```java
package com.rika.che.utils.export.processor.cell;

import org.apache.poi.ss.usermodel.Cell;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueprovider.ValueProvider;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

public interface CellProcessor {

    void processCell(DataColumn<?> dataColumn, Cell cell, ValueProvider valueProvider);

    default ExportContext obtainExportContext() {
        return EXPORT_CONTEXT_THREAD_LOCAL.get();
    }
}
```

- [ ] **Step 2: 修改 CellProcessorChain**

```java
package com.rika.che.utils.export.processor.cell;

import java.util.List;

import org.apache.commons.compress.utils.Lists;
import org.apache.poi.ss.usermodel.Cell;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueprovider.ValueProvider;

public class CellProcessorChain {

    private static final List<CellProcessor> CELL_PROCESSORS = Lists.newArrayList();

    static {
        CELL_PROCESSORS.add(new SetCellValueProcessor());
        CELL_PROCESSORS.add(new SetCellStyleProcessor());
        CELL_PROCESSORS.add(new CellCommentProcessor());
    }

    public static void applyCellProcessor(Cell cell, DataColumn<?> dataColumn, ValueProvider valueProvider) {
        for (CellProcessor cellProcessor : CELL_PROCESSORS) {
            cellProcessor.processCell(dataColumn, cell, valueProvider);
        }
    }
}
```

- [ ] **Step 3: 修改 SetCellValueProcessor — hyperlink 回调用 getSource()**

```java
package com.rika.che.utils.export.processor.cell;

import java.math.BigDecimal;

import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Hyperlink;

import com.rika.che.utils.export.processor.value.ExportValueProcessorChain;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueprovider.ValueProvider;

@SuppressWarnings("unchecked")
public class SetCellValueProcessor implements CellProcessor {

    @Override
    public void processCell(DataColumn<?> dataColumn, Cell cell, ValueProvider valueProvider) {
        Object value = ExportValueProcessorChain.applyExportValueProcessors(dataColumn, valueProvider, cell.getColumnIndex());
        if (value != null) {
            if (value instanceof String) {
                cell.setCellValue((String) value);
            } else if (value instanceof Integer) {
                cell.setCellValue((Integer) value);
            } else if (value instanceof Float) {
                cell.setCellValue(formatDouble(Double.valueOf((Float) value)));
            } else if (value instanceof Double) {
                cell.setCellValue((Double) value);
            } else if (value instanceof Long) {
                cell.setCellValue(Double.valueOf((Long) value));
            } else if (value instanceof BigDecimal) {
                cell.setCellValue(((BigDecimal) value).doubleValue());
            } else {
                cell.setCellValue(value.toString());
            }
        }

        if (dataColumn.getHyperlink() != null && valueProvider != null) {
            String hyperLink = (String) dataColumn.getHyperlink().apply((Object) valueProvider.getSource());
            if (hyperLink != null) {
                CreationHelper creationHelper = obtainExportContext().getCreationHelper();
                Hyperlink hyperlink = creationHelper.createHyperlink(HyperlinkType.URL);
                hyperlink.setAddress(hyperLink);
                cell.setHyperlink(hyperlink);
            }
        }
    }

    private Double formatDouble(Double value) {
        long d1 = Math.round(value * 100);
        return (d1 * 1.0 / 100.0);
    }
}
```

- [ ] **Step 4: 修改 SetCellStyleProcessor**

```java
package com.rika.che.utils.export.processor.cell;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;

import com.rika.che.utils.export.processor.style.CellStyleProcessorChain;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueprovider.ValueProvider;

public class SetCellStyleProcessor implements CellProcessor {

    @Override
    public void processCell(DataColumn<?> dataColumn, Cell cell, ValueProvider valueProvider) {
        CellStyle cellStyle = CellStyleProcessorChain.applyCellStyleProcessors(dataColumn, valueProvider);
        cell.setCellStyle(cellStyle);
    }
}
```

- [ ] **Step 5: 修改 CellCommentProcessor — noteRenderer 回调用 getSource()**

```java
package com.rika.che.utils.export.processor.cell;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;

@SuppressWarnings("unchecked")
public class CellCommentProcessor implements CellProcessor {

    @Override
    public void processCell(DataColumn<?> dataColumn, Cell cell, ValueProvider valueProvider) {
        ExportContext exportContext = obtainExportContext();
        RowStage activeStage = exportContext.getActiveStage();
        if (dataColumn.getNoteRenderer() != null && activeStage.isNormal()) {
            String note = (String) dataColumn.getNoteRenderer().apply((Object) valueProvider.getSource(), dataColumn);
            if (StringUtils.isNotBlank(note)) {
                SXSSFSheet sheet = exportContext.getSheet();
                Drawing<?> draw = sheet.createDrawingPatriarch();
                XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, cell.getColumnIndex(), cell.getRowIndex(), cell.getColumnIndex() + 1, cell.getRowIndex() + 1);
                Comment comment = draw.createCellComment(anchor);
                comment.setString(new XSSFRichTextString(note));
                cell.setCellComment(comment);
            }
        }
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/processor/cell/
git commit -m "refactor: update cell processors to use ValueProvider"
```

---

## Task 10: 更新 Style Processor 层

**Files:**
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/style/CellStyleProcessorChain.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/processor/style/CustomBackgroundColorCellStyleProcessor.java`

- [ ] **Step 1: 修改 CellStyleProcessorChain — IValueHolder → ValueProvider**

```java
public static CellStyle applyCellStyleProcessors(DataColumn<?> dataColumn, ValueProvider valueProvider) {
    // ... 内部逻辑不变，只是构造 CellStyleContext 时用 valueProvider
    CellStyleContext cellStyleContext = new CellStyleContext(dataColumn, valueProvider);
    // ... 后续不变
}
```

具体变更：
1. 方法签名 `IValueHolder` → `ValueProvider`
2. `import com.rika.che.utils.valueHolder.IValueHolder` → `import com.rika.che.utils.export.valueprovider.ValueProvider`
3. `new CellStyleContext(dataColumn, valueHolder)` 保持（变量名可改可不改）

- [ ] **Step 2: 修改 CustomBackgroundColorCellStyleProcessor — dynamicBackgroundColor 回调用 getSource()**

```java
@SuppressWarnings("unchecked")
@Override
public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
    DataColumn<?> column = cellStyleContext.getDataColumn();
    if (column.getDynamicBackgroundColor() == null) {
        return;
    }
    Map<Pair<String, Color>, CellStyle> cellColorStyleMap = obtainExportContext().getCellColorStyleMap();
    Color color = (Color) column.getDynamicBackgroundColor().apply((Object) cellStyleContext.getValueProvider().getSource(), column);
    // ... 后续逻辑不变
}
```

变更点：`cellStyleContext.getValueHolder()` → `cellStyleContext.getValueProvider().getSource()`，加 `(Object)` 强转。

- [ ] **Step 3: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/processor/style/CellStyleProcessorChain.java che-common/src/main/java/com/rika/che/utils/export/processor/style/CustomBackgroundColorCellStyleProcessor.java
git commit -m "refactor: update style processors to use ValueProvider"
```

---

## Task 11: 更新 Policy 层 + RowWriter

**Files:**
- Modify: `che-common/src/main/java/com/rika/che/utils/export/policy/RowWritePolicy.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/policy/DefaultRowWritePolicy.java`
- Modify: `che-common/src/main/java/com/rika/che/utils/export/RowWriter.java`

- [ ] **Step 1: 修改 RowWritePolicy 接口**

```java
package com.rika.che.utils.export.policy;

import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;

public interface RowWritePolicy {

    void write(ExportContext exportContext, ValueProvider valueProvider, RowStage rowStage);

    boolean support(ExportContext exportContext);
}
```

- [ ] **Step 2: 修改 DefaultRowWritePolicy**

```java
@Override
public void write(ExportContext exportContext, ValueProvider valueProvider, RowStage rowStage) {
    RowProvider rowProvider = exportContext.getRowProvider();
    List<DataColumn<?>> leafColumns = exportContext.getLeafColumns();
    Row currentRow = rowProvider.provideRow(rowStage);
    for (int j = 0; j < leafColumns.size(); j++) {
        DataColumn<?> leafColumn = leafColumns.get(j);
        Cell cell = currentRow.createCell(j);
        CellProcessorChain.applyCellProcessor(cell, leafColumn, valueProvider);
    }
}
```

- [ ] **Step 3: 修改 RowWriter**

```java
public static void write(ValueProvider valueProvider, RowStage rowStage) {
    // ... 内部逻辑不变，只是参数类型从 IValueHolder → ValueProvider
}
```

- [ ] **Step 4: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/policy/ che-common/src/main/java/com/rika/che/utils/export/RowWriter.java
git commit -m "refactor: update policy layer and RowWriter to use ValueProvider"
```

---

## Task 12: 更新 Export2 入口

**Files:**
- Modify: `che-common/src/main/java/com/rika/che/utils/export/Export2.java`

这是最大的改动。核心变更：
1. 新增 `<T>` 泛型重载入口方法
2. `export0` 内部统一调用 `ValueProviderFactory.createAll()` 预转换
3. 保留现有 `IValueHolder` 方法签名，内部委托到新方法
4. `mergeVerticalCellIfNeeded` 参数改为 `List<ValueProvider>`
5. 所有 `DataColumn` 引用改为 `DataColumn<?>`
6. 删除 `import com.rika.che.utils.valueHolder.IValueHolder`（仅保留向后兼容入口的局部使用）

- [ ] **Step 1: 修改 Export2 类**

变更要点：

```java
// ---- 新增泛型入口方法 ----

public static <T> SXSSFWorkbook export(String sheetName, List<DataColumn<T>> columns, List<T> data) throws IOException {
    return export(sheetName, columns, data, DEFAULT_EXPORT_CONFIG);
}

public static <T> SXSSFWorkbook export(String sheetName, List<DataColumn<T>> columns, List<T> data, ExportConfig exportConfig) throws IOException {
    SXSSFWorkbook workbook = bookWithCompressTempFiles();
    export0(workbook, columns, sheetName, data, exportConfig);
    return workbook;
}

public static <T> void export(SXSSFWorkbook workbook, String sheetName, List<DataColumn<T>> columns, List<T> data) throws IOException {
    export0(workbook, columns, sheetName, data, DEFAULT_EXPORT_CONFIG);
}

public static <T> void export(SXSSFWorkbook workbook, String sheetName, List<DataColumn<T>> columns, List<T> data, ExportConfig exportConfig) throws IOException {
    export0(workbook, columns, sheetName, data, exportConfig);
}

public static <T> SXSSFWorkbook export(List<String> sheetNames, List<List<DataColumn<T>>> columns, List<T> data) throws IOException {
    SXSSFWorkbook workbook = bookWithCompressTempFiles();
    Preconditions.checkArgument(sheetNames.size() == columns.size(), "sheet数与列配置项集合数不符");
    for (int i = 0; i < sheetNames.size(); i++) {
        export0(workbook, columns.get(i), sheetNames.get(i), data, DEFAULT_EXPORT_CONFIG);
    }
    return workbook;
}

// ---- 内部核心方法 ----

private static <T> void export0(SXSSFWorkbook workbook, List<DataColumn<T>> dataColumns, String sheetName, List<T> data, ExportConfig exportConfig) throws IOException {
    try {
        ExportContext exportContext = genExportContextAndCreateSheetIfNeed(workbook, sheetName, dataColumns, exportConfig);
        EXPORT_CONTEXT_THREAD_LOCAL.set(exportContext);
        List<DataColumn<T>> leafColumns = exportContext.getLeafColumns();  // 需要强转
        SXSSFSheet sheet = exportContext.getSheet();
        List<ValueProvider> providers = ValueProviderFactory.createAll(data);
        if (CollectionUtils.isNotEmpty(providers)) {
            mergeVerticalCellIfNeeded(sheet, providers, leafColumns);
            int rowCount = 0;
            int flushBatchSize = exportConfig.getEffectiveFlushBatchSize();
            for (ValueProvider provider : providers) {
                RowWriter.write(provider, RowStage.NORMAL);
                if (++rowCount % flushBatchSize == 0) {
                    sheet.flushRows();
                }
            }
        }
        setColumnWidth(sheet, leafColumns);
        sheet.flushRows();
    } finally {
        EXPORT_CONTEXT_THREAD_LOCAL.remove();
    }
}
```

`genExportContextAndCreateSheetIfNeed` 方法签名中的 `List<DataColumn>` 改为 `List<DataColumn<?>>`，`extractLeafColumns` 返回 `List<DataColumn<?>>`。

`mergeVerticalCellIfNeeded` 改为接收 `List<ValueProvider>`：

```java
private static void mergeVerticalCellIfNeeded(SXSSFSheet sheet, List<ValueProvider> valueList, List<? extends DataColumn<?>> leafColumns) {
    // 内部 valueList.get(j).getValue(...) 替换原有的 valueList.get(j).getValue(...)
    // 其余逻辑不变
}
```

`createHeader`、`processHeaderCellMergeMeta`、`MetadataWrapper` 等方法中的 `DataColumn` 改为 `DataColumn<?>`。

- [ ] **Step 2: 编译验证**

Run: `./gradlew :che-common:compileJava`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: 运行全部测试**

Run: `./gradlew :che-common:test`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add che-common/src/main/java/com/rika/che/utils/export/Export2.java
git commit -m "feat: update Export2 with <T> generic entry methods and ValueProvider pre-conversion"
```

---

## Task 13: 集成验证

- [ ] **Step 1: 全量编译**

Run: `./gradlew :che-common:compileJava`
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: 全量测试**

Run: `./gradlew :che-common:test`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: 确认向后兼容 — 现有 IValueHolder 入口仍然可用**

检查 Export2.java 中保留的所有 `IValueHolder` 签名方法仍在，并且内部正确委托到新方法。
