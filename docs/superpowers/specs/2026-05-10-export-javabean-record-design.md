# Export JavaBean & Record 支持

## 背景

当前导出模块 (`Export2`) 仅支持 `IValueHolder` 作为数据源。需要扩展为同时支持 JavaBean（getter 反射）和 record class（component accessor），使调用方能直接传入 `List<?>` 导出。

## 目标

- Export2 入口新增 `List<?>` 重载，内部自动适配 JavaBean / record / IValueHolder
- 现有 `IValueHolder` 相关 API 完全保持向后兼容
- DataColumn 的回调函数签名从 `IValueHolder` 泛化为 `Object`

## 设计

### 1. ValueProvider 接口

路径：`com.rika.che.utils.export.valueprovider.ValueProvider`

```java
public interface ValueProvider {
    Object getValue(String key);
}
```

极简接口，仅提供按 key 取值能力。导出流程不依赖 `getFields()` / `setValue()` 等方法。

### 2. 适配器实现

路径：`com.rika.che.utils.export.valueprovider.*`

| 类 | 职责 |
|---|---|
| `ValueHolderValueProvider` | 包装 `IValueHolder`，委托 `getValue(key)` |
| `JavaBeanValueProvider` | 通过 getter 反射取值，key 映射到 getter 方法名（如 `name` → `getName()`），同一 class 的 PropertyDescriptor 缓存 |
| `RecordValueProvider` | 通过 `Class.getRecordComponents()` 获取组件，key 匹配组件名，调用 accessor 方法 |
| `ValueProviderFactory` | 根据对象类型选择适配器：`IValueHolder` → ValueHolder, `isRecord()` → Record, 其他 → JavaBean |

### 3. DataColumn 函数签名变更

```java
// 之前
BiFunction<IValueHolder, DataColumn, Object> valueRenderer;
Function<IValueHolder, String> hyperlink;
BiFunction<IValueHolder, DataColumn, Color> dynamicBackgroundColor;
BiFunction<IValueHolder, DataColumn, String> noteRenderer;

// 之后
BiFunction<Object, DataColumn, Object> valueRenderer;
Function<Object, String> hyperlink;
BiFunction<Object, DataColumn, Color> dynamicBackgroundColor;
BiFunction<Object, DataColumn, String> noteRenderer;
```

DataColumn 的静态工厂方法同步更新参数类型。现有调用方只需将 lambda 参数从 `IValueHolder` 改为 `Object`。

### 4. 内部链路变更

内部所有 `IValueHolder` 参数替换为 `ValueProvider`：

| 类 | 变更 |
|---|---|
| `Export2` | 新增 `List<?>` 重载方法；`export0` 参数改为 `List<?>`，内部用 `ValueProviderFactory` 包装 |
| `RowWriter.write` | `IValueHolder` → `ValueProvider` |
| `RowWritePolicy` 接口 | `IValueHolder` → `ValueProvider` |
| `DefaultRowWritePolicy` | 同步 |
| `CellProcessor` / `CellProcessorChain` | `IValueHolder` → `ValueProvider` |
| `SetCellValueProcessor` | 同步 |
| `SetCellStyleProcessor` | 同步 |
| `CellCommentProcessor` | 同步 |
| `ExportValueProcessorChain` | `IValueHolder` → `ValueProvider` |
| `SimpleValueExtractProcessor` | 通过 `ValueProvider.getValue()` 取值 |
| `ExportValueContext` | `IValueHolder` 字段 → `ValueProvider` |
| `CellStyleContext` | `IValueHolder` 字段 → `ValueProvider` |
| `Export2.mergeVerticalCellIfNeeded` | 内部使用 `ValueProvider` |

### 5. 向后兼容

所有现有 `Export2.export(... List<? extends IValueHolder> ...)` 方法保持不变，内部委托给新的泛化方法。现有调用方无需任何改动。

### 6. 不涉及的变更

- `IValueHolder` 接口不变
- `ValueHolder` 实现不变
- DataColumn 语义（key/title/children/merge/dimension）不变
- POI 相关逻辑（header 创建、样式、宽度等）不变

## 数据流

```
Export2.export(sheetName, columns, list)  // List<?>
  → export0(workbook, columns, sheetName, list, config)
    → for (Object item : list)
        ValueProvider provider = ValueProviderFactory.create(item)
        RowWriter.write(provider, RowStage.NORMAL)
          → DefaultRowWritePolicy.write(ctx, provider, stage)
            → CellProcessorChain.applyCellProcessor(cell, column, provider)
              → ExportValueProcessorChain.applyExportValueProcessors(column, provider, colIndex)
                → provider.getValue(column.getKey())  // 统一取值
```

## 调用示例

```java
// JavaBean
List<UserDTO> users = ...;
SXSSFWorkbook wb = Export2.export("用户", columns, users);

// Record
List<UserRecord> records = ...;
SXSSFWorkbook wb = Export2.export("用户", columns, records);

// IValueHolder（完全兼容）
List<ValueHolder> holders = ...;
SXSSFWorkbook wb = Export2.export("用户", columns, holders);
```
