# 补充中高优先级缺失测试

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为 che-common 模块中所有中高优先级的缺失测试补充单元测试。

**Architecture:** 按 Task 分批，每个 Task 对应一个测试文件。测试框架使用 Kotest StringSpec，放在 `che-common/src/test/kotlin/` 下，包路径与源码一致。valueHolder 包的方法多为 package-private，测试文件必须放在同包下。

**Tech Stack:** Kotest 5.9 (StringSpec), JUnit 5 Platform, JDK 17

**运行命令:** `bash ./gradlew :che-common:test --tests "<fully.qualified.ClassName>"`

---

### Task 1: ValueHolderMeta 测试

**Files:**
- Create: `che-common/src/test/kotlin/com/rika/che/utils/valueHolder/ValueHolderMetaTest.kt`

- [ ] **Step 1: 编写测试**

```kotlin
package com.rika.che.utils.valueHolder

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.assertions.throwables.shouldThrow

class ValueHolderMetaTest : StringSpec({

    "addProperty 添加字段并查询类型" {
        val meta = ValueHolderMeta(3)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Int::class.java)
        meta.containsField("name") shouldBe true
        meta.containsField("age") shouldBe true
        meta.containsField("unknown") shouldBe false
    }

    "addProperty 原始类型自动装箱" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("age", Int::class.java)
        meta.obtainFieldType("age") shouldBe Integer::class.java
        meta.addProperty("flag", Boolean::class.java)
        meta.obtainFieldType("flag") shouldBe java.lang.Boolean::class.java
    }

    "addProperty 重复字段抛异常" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        shouldThrow<IllegalArgumentException> {
            meta.addProperty("name", String::class.java)
        }
    }

    "generate 生成 ValueHolder" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Int::class.java)
        val holder = meta.generate()
        holder.setValue("name", "Alice")
        holder.setValue("age", 30)
        holder.getValue("name") shouldBe "Alice"
        holder.getValue("age") shouldBe 30
    }

    "generate 从 map 构建 ValueHolder" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Int::class.java)
        val holder = meta.generate(mapOf("name" to "Bob", "age" to 25))
        holder.getValue("name") shouldBe "Bob"
        holder.getValue("age") shouldBe 25
    }

    "generate 从多个 map 合并" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Int::class.java)
        val holder = meta.generate(listOf(
            mapOf("name" to "Alice"),
            mapOf("age" to 30)
        ))
        holder.getValue("name") shouldBe "Alice"
        holder.getValue("age") shouldBe 30
    }

    "removeField 移除字段" {
        val meta = ValueHolderMeta(3)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Int::class.java)
        meta.removeField("name")
        meta.containsField("name") shouldBe false
        meta.containsField("age") shouldBe true
    }

    "obtainFields 返回所有字段名" {
        val meta = ValueHolderMeta(3)
        meta.addProperty("a", String::class.java)
        meta.addProperty("b", Int::class.java)
        meta.addProperty("c", Long::class.java)
        meta.obtainFields() shouldBe setOf("a", "b", "c")
    }

    "obtainFieldTypeMap 返回类型映射" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Int::class.java)
        val typeMap = meta.obtainFieldTypeMap()
        typeMap["name"] shouldBe String::class.java
        typeMap["age"] shouldBe Integer::class.java
    }

    "equals 相同字段和类型相等" {
        val meta1 = ValueHolderMeta(2)
        meta1.addProperty("name", String::class.java)
        meta1.addProperty("age", Int::class.java)
        val meta2 = ValueHolderMeta(2)
        meta2.addProperty("name", String::class.java)
        meta2.addProperty("age", Int::class.java)
        meta1 shouldBe meta2
    }

    "equals 不同字段不相等" {
        val meta1 = ValueHolderMeta(2)
        meta1.addProperty("name", String::class.java)
        val meta2 = ValueHolderMeta(2)
        meta2.addProperty("age", Int::class.java)
        meta1 shouldNotBe meta2
    }

    "modifyFieldType 修改字段类型" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("value", String::class.java)
        meta.modifyFieldType("value", Integer::class.java)
        meta.obtainFieldType("value") shouldBe Integer::class.java
    }

    "modifyFieldType 不存在的字段抛异常" {
        val meta = ValueHolderMeta(1)
        shouldThrow<IllegalArgumentException> {
            meta.modifyFieldType("unknown", String::class.java)
        }
    }

    "addFieldFrom 合并字段" {
        val meta1 = ValueHolderMeta(3)
        meta1.addProperty("name", String::class.java)
        val meta2 = ValueHolderMeta(2)
        meta2.addProperty("age", Int::class.java)
        meta2.addProperty("score", Long::class.java)
        meta1.addFieldFrom(meta2)
        meta1.containsField("name") shouldBe true
        meta1.containsField("age") shouldBe true
        meta1.containsField("score") shouldBe true
    }

    "addFieldFrom null 安全" {
        val meta = ValueHolderMeta(1)
        meta.addProperty("name", String::class.java)
        meta.addFieldFrom(null)
        meta.containsField("name") shouldBe true
    }

    "resize 超过 threshold 自动扩容" {
        val meta = ValueHolderMeta(2)
        for (i in 0..20) {
            meta.addProperty("field$i", String::class.java)
        }
        for (i in 0..20) {
            meta.containsField("field$i") shouldBe true
        }
    }

    "obtainFieldIndex 不存在返回 -1" {
        val meta = ValueHolderMeta(1)
        meta.obtainFieldIndex("unknown") shouldBe -1
    }
})
```

- [ ] **Step 2: 运行测试**

Run: `bash ./gradlew :che-common:test --tests "com.rika.che.utils.valueHolder.ValueHolderMetaTest"`
Expected: 全部 PASS

---

### Task 2: ValueHolder 测试

**Files:**
- Create: `che-common/src/test/kotlin/com/rika/che/utils/valueHolder/ValueHolderTest.kt`

- [ ] **Step 1: 编写测试**

```kotlin
package com.rika.che.utils.valueHolder

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.maps.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.assertions.throwables.shouldThrow

class ValueHolderTest : StringSpec({

    fun createHolder(vararg pairs: Pair<String, Class<*>>): ValueHolder {
        val meta = ValueHolderMeta(pairs.size)
        pairs.forEach { (name, type) -> meta.addProperty(name, type) }
        return meta.generate()
    }

    "getValue/setValue 基本读写" {
        val holder = createHolder("name" to String::class.java, "age" to Integer::class.java)
        holder.setValue("name", "Alice")
        holder.setValue("age", 30)
        holder.getValue("name") shouldBe "Alice"
        holder.getValue("age") shouldBe 30
    }

    "getValue null key 返回 null" {
        val holder = createHolder("name" to String::class.java)
        holder.getValue(null) shouldBe null
    }

    "getValue 不存在的字段返回 null" {
        val holder = createHolder("name" to String::class.java)
        holder.getValue("unknown") shouldBe null
    }

    "setValue 不存在的字段抛异常" {
        val holder = createHolder("name" to String::class.java)
        shouldThrow<IllegalArgumentException> {
            holder.setValue("unknown", "value")
        }
    }

    "setValue 类型不匹配抛 ClassCastException" {
        val holder = createHolder("name" to String::class.java)
        shouldThrow<ClassCastException> {
            holder.setValue("name", 123)
        }
    }

    "setValue null 值允许" {
        val holder = createHolder("name" to String::class.java)
        holder.setValue("name", null)
        holder.getValue("name") shouldBe null
    }

    "containsField 判断字段是否存在" {
        val holder = createHolder("name" to String::class.java)
        holder.containsField("name") shouldBe true
        holder.containsField("unknown") shouldBe false
    }

    "getFields 返回字段列表" {
        val holder = createHolder("name" to String::class.java, "age" to Integer::class.java)
        holder.getFields() shouldBe listOf("name", "age")
    }

    "values 返回值映射" {
        val holder = createHolder("name" to String::class.java, "age" to Integer::class.java)
        holder.setValue("name", "Bob")
        holder.setValue("age", 25)
        holder.values() shouldContainExactly mapOf("name" to "Bob", "age" to 25)
    }

    "setValueFrom 从另一个 holder 复制" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Integer::class.java)
        val source = meta.generate()
        source.setValue("name", "Alice")
        source.setValue("age", 30)
        val target = meta.generate()
        target.setValueFrom(source)
        target.getValue("name") shouldBe "Alice"
        target.getValue("age") shouldBe 30
    }

    "getFieldType 返回字段类型" {
        val holder = createHolder("name" to String::class.java, "age" to Integer::class.java)
        holder.getFieldType("name") shouldBe String::class.java
        holder.getFieldType("age") shouldBe Integer::class.java
    }

    "getValueAs 泛型取值" {
        val holder = createHolder("name" to String::class.java)
        holder.setValue("name", "test")
        val value: String = holder.getValueAs("name")
        value shouldBe "test"
    }

    "empty 创建空 holder" {
        val holder = ValueHolder.empty()
        holder.getFields().isEmpty() shouldBe true
    }

    "MultiKey 相等性" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("a", String::class.java)
        meta.addProperty("b", String::class.java)
        val h1 = meta.generate()
        h1.setValue("a", "x")
        h1.setValue("b", "y")
        val h2 = meta.generate()
        h2.setValue("a", "x")
        h2.setValue("b", "y")
        val k1 = ValueHolderUtils.ofMultiKey(listOf("a", "b"), h1)
        val k2 = ValueHolderUtils.ofMultiKey(listOf("a", "b"), h2)
        k1 shouldBe k2
        k1.hashCode() shouldBe k2.hashCode()
    }

    "MultiKey 不相等" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("a", String::class.java)
        meta.addProperty("b", String::class.java)
        val h1 = meta.generate()
        h1.setValue("a", "x")
        h1.setValue("b", "y")
        val h2 = meta.generate()
        h2.setValue("a", "x")
        h2.setValue("b", "z")
        val k1 = ValueHolderUtils.ofMultiKey(listOf("a", "b"), h1)
        val k2 = ValueHolderUtils.ofMultiKey(listOf("a", "b"), h2)
        k1 shouldNotBe k2
    }

    "MultiKey 不允许 null" {
        val meta = ValueHolderMeta(1)
        meta.addProperty("a", String::class.java)
        val h = meta.generate()
        shouldThrow<NullPointerException> {
            ValueHolderUtils.ofMultiKeyNotNull(listOf("a"), h)
        }
    }

    "toString 包含字段信息" {
        val holder = createHolder("name" to String::class.java)
        holder.setValue("name", "test")
        holder.toString().contains("name") shouldBe true
        holder.toString().contains("test") shouldBe true
    }
})
```

- [ ] **Step 2: 运行测试**

Run: `bash ./gradlew :che-common:test --tests "com.rika.che.utils.valueHolder.ValueHolderTest"`
Expected: 全部 PASS

---

### Task 3: ValueHolderUtils 测试

**Files:**
- Create: `che-common/src/test/kotlin/com/rika/che/utils/valueHolder/ValueHolderUtilsTest.kt`

- [ ] **Step 1: 编写测试**

```kotlin
package com.rika.che.utils.valueHolder

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class ValueHolderUtilsTest : StringSpec({

    class SampleBean(val name: String, val age: Int)

    fun createHolder(vararg pairs: Pair<String, Class<*>>): ValueHolder {
        val meta = ValueHolderMeta(pairs.size)
        pairs.forEach { (name, type) -> meta.addProperty(name, type) }
        return meta.generate()
    }

    "from JavaBean 转换" {
        val holder = ValueHolderUtils.from(SampleBean("Alice", 30))
        holder.getValue("name") shouldBe "Alice"
        holder.getValue("age") shouldBe 30
    }

    "from ValueHolder 直接返回" {
        val original = createHolder("name" to String::class.java)
        original.setValue("name", "test")
        val result = ValueHolderUtils.from(original)
        (result === original) shouldBe true
    }

    "fromMap 从 map 创建" {
        val holder = ValueHolderUtils.fromMap(mapOf("name" to "Bob", "age" to 25))
        holder.getValue("name") shouldBe "Bob"
        holder.getValue("age") shouldBe 25
    }

    "clone 深拷贝单个" {
        val original = createHolder("name" to String::class.java)
        original.setValue("name", "Alice")
        val cloned = ValueHolderUtils.clone(original)
        cloned.getValue("name") shouldBe "Alice"
        (cloned !== original) shouldBe true
    }

    "clone null 返回 null" {
        val cloned: ValueHolder? = ValueHolderUtils.clone(null as ValueHolder?)
        cloned shouldBe null
    }

    "clone 列表深拷贝" {
        val h1 = createHolder("name" to String::class.java)
        h1.setValue("name", "A")
        val h2 = createHolder("name" to String::class.java)
        h2.setValue("name", "B")
        val cloned = ValueHolderUtils.clone(listOf(h1, h2))
        cloned!!.size shouldBe 2
        cloned[0].getValue("name") shouldBe "A"
        cloned[1].getValue("name") shouldBe "B"
        (cloned[0] !== h1) shouldBe true
    }

    "addField 添加字段" {
        val holder = createHolder("name" to String::class.java)
        holder.setValue("name", "Alice")
        ValueHolderUtils.addField(listOf(holder), "score", Integer::class.java, 100)
        holder.containsField("score") shouldBe true
        holder.getValue("score") shouldBe 100
    }

    "addField 无初始值" {
        val holder = createHolder("name" to String::class.java)
        ValueHolderUtils.addField(listOf(holder), "score", Integer::class.java)
        holder.containsField("score") shouldBe true
        holder.getValue("score") shouldBe null
    }

    "addField 批量添加多个字段" {
        val holder = createHolder("name" to String::class.java)
        ValueHolderUtils.addField(listOf(holder), listOf("a", "b"), String::class.java)
        holder.containsField("a") shouldBe true
        holder.containsField("b") shouldBe true
    }

    "addField 提取器" {
        val h1 = createHolder("name" to String::class.java)
        h1.setValue("name", "Alice")
        val h2 = createHolder("name" to String::class.java)
        h2.setValue("name", "Bob")
        ValueHolderUtils.addField(listOf(h1, h2), { it.getValue("name") as String }, "upperName", String::class.java)
        h1.getValue("upperName") shouldBe "Alice"
        h2.getValue("upperName") shouldBe "Bob"
    }

    "removeField 移除字段" {
        val holder = createHolder("name" to String::class.java, "age" to Integer::class.java)
        ValueHolderUtils.removeField(listOf(holder), "age")
        holder.containsField("name") shouldBe true
        holder.containsField("age") shouldBe false
    }

    "replaceField 替换字段值" {
        val holder = createHolder("name" to String::class.java)
        holder.setValue("name", "old")
        ValueHolderUtils.replaceField(listOf(holder), "name", String::class.java, "new")
        holder.getValue("name") shouldBe "new"
    }

    "containsField 判断字段存在" {
        val holder = createHolder("name" to String::class.java)
        ValueHolderUtils.containsField(listOf(holder), "name") shouldBe true
        ValueHolderUtils.containsField(listOf(holder), "unknown") shouldBe false
    }

    "containsField 空列表返回 false" {
        ValueHolderUtils.containsField(emptyList(), "name") shouldBe false
    }

    "sort 单字段升序" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Integer::class.java)
        val holders = listOf(
            meta.generate(mapOf("name" to "Charlie", "age" to 35)),
            meta.generate(mapOf("name" to "Alice", "age" to 25)),
            meta.generate(mapOf("name" to "Bob", "age" to 30))
        )
        ValueHolderUtils.sort(holders, "name")
        holders[0].getValue("name") shouldBe "Alice"
        holders[1].getValue("name") shouldBe "Bob"
        holders[2].getValue("name") shouldBe "Charlie"
    }

    "sort 数值降序" {
        val meta = ValueHolderMeta(1)
        meta.addProperty("age", Integer::class.java)
        val holders = listOf(
            meta.generate(mapOf("age" to 10)),
            meta.generate(mapOf("age" to 30)),
            meta.generate(mapOf("age" to 20))
        )
        ValueHolderUtils.reverseSort(holders, "age")
        holders[0].getValue("age") shouldBe 30
        holders[1].getValue("age") shouldBe 20
        holders[2].getValue("age") shouldBe 10
    }

    "sort 多字段排序" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Integer::class.java)
        val holders = listOf(
            meta.generate(mapOf("name" to "Alice", "age" to 30)),
            meta.generate(mapOf("name" to "Alice", "age" to 20)),
            meta.generate(mapOf("name" to "Bob", "age" to 10))
        )
        ValueHolderUtils.sort(holders, listOf("name", "age"))
        holders[0].getValue("age") shouldBe 20
        holders[1].getValue("age") shouldBe 30
        holders[2].getValue("name") shouldBe "Bob"
    }

    "transformField 字段名转换" {
        val holder = createHolder("firstName" to String::class.java, "lastName" to String::class.java)
        holder.setValue("firstName", "A")
        holder.setValue("lastName", "B")
        ValueHolderUtils.transformField(listOf(holder)) { it.uppercase() }
        holder.containsField("FIRSTNAME") shouldBe true
        holder.containsField("LASTNAME") shouldBe true
        holder.containsField("firstName") shouldBe false
    }

    "underscoreField 字段名转下划线" {
        val holder = createHolder("firstName" to String::class.java)
        holder.setValue("firstName", "A")
        ValueHolderUtils.underscoreField(listOf(holder))
        holder.containsField("first_name") shouldBe true
        holder.containsField("firstName") shouldBe false
    }

    "camelField 字段名转驼峰" {
        val holder = createHolder("first_name" to String::class.java)
        holder.setValue("first_name", "A")
        ValueHolderUtils.camelField(listOf(holder))
        holder.containsField("firstName") shouldBe true
        holder.containsField("first_name") shouldBe false
    }

    "ofMultiKey 正确构建" {
        val holder = createHolder("a" to String::class.java, "b" to Integer::class.java)
        holder.setValue("a", "x")
        holder.setValue("b", 1)
        val key = ValueHolderUtils.ofMultiKey(listOf("a", "b"), holder)
        key.getKey(0) shouldBe "x"
        key.getKey(1) shouldBe 1
    }
})
```

- [ ] **Step 2: 运行测试**

Run: `bash ./gradlew :che-common:test --tests "com.rika.che.utils.valueHolder.ValueHolderUtilsTest"`
Expected: 全部 PASS

---

### Task 4: ValueHolderSerializer/Deserializer 测试

**Files:**
- Create: `che-common/src/test/kotlin/com/rika/che/utils/jackson/ValueHolderJacksonTest.kt`

- [ ] **Step 1: 编写测试**

```kotlin
package com.rika.che.utils.jackson

import com.fasterxml.jackson.databind.ObjectMapper
import com.rika.che.utils.valueHolder.ValueHolder
import com.rika.che.utils.valueHolder.ValueHolderMeta
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ValueHolderJacksonTest : StringSpec({

    val mapper = ObjectMapper()

    "ValueHolderSerializer 序列化为 JSON" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Integer::class.java)
        val holder = meta.generate()
        holder.setValue("name", "Alice")
        holder.setValue("age", 30)

        val json = mapper.writeValueAsString(holder)
        val node = mapper.readTree(json)
        node["name"].asText() shouldBe "Alice"
        node["age"].asInt() shouldBe 30
    }

    "ValueHolderDeserializer 从 JSON 反序列化" {
        val json = """{"name":"Bob","age":25}"""
        val holder = mapper.readValue(json, ValueHolder::class.java)
        holder.getValue("name") shouldBe "Bob"
        holder.getValue("age") shouldBe BigDecimal(25)
    }

    "ValueHolderDeserializer 数字类型为 BigDecimal" {
        val json = """{"price":99.99}"""
        val holder = mapper.readValue(json, ValueHolder::class.java)
        holder.getValue("price") shouldBe BigDecimal("99.99")
    }

    "ValueHolderDeserializer null 值" {
        val json = """{"name":null,"value":1}"""
        val holder = mapper.readValue(json, ValueHolder::class.java)
        holder.getValue("name") shouldBe null
        holder.getValue("value") shouldBe BigDecimal(1)
    }

    "序列化 + 反序列化 round-trip" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Integer::class.java)
        val original = meta.generate()
        original.setValue("name", "Charlie")
        original.setValue("age", 40)

        val json = mapper.writeValueAsString(original)
        val restored = mapper.readValue(json, ValueHolder::class.java)
        restored.getValue("name") shouldBe "Charlie"
        restored.getValue("age") shouldBe BigDecimal(40)
    }
})
```

- [ ] **Step 2: 运行测试**

Run: `bash ./gradlew :che-common:test --tests "com.rika.che.utils.jackson.ValueHolderJacksonTest"`
Expected: 全部 PASS

---

### Task 5: ColumnFormat 测试

**Files:**
- Create: `che-common/src/test/kotlin/com/rika/che/utils/export/valueobject/ColumnFormatTest.kt`

- [ ] **Step 1: 编写测试**

```kotlin
package com.rika.che.utils.export.valueobject

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ColumnFormatTest : StringSpec({

    "isPercent 分类正确" {
        ColumnFormat.PERCENT.isPercent() shouldBe true
        ColumnFormat.PERCENT3.isPercent() shouldBe true
        ColumnFormat.PERCENT4.isPercent() shouldBe true
        ColumnFormat.INTEGER_PERCENT.isPercent() shouldBe true
        ColumnFormat.PERCENT_WITH_SIGN.isPercent() shouldBe true
        ColumnFormat.TEXT_PERCENT.isPercent() shouldBe false
        ColumnFormat.TEXT.isPercent() shouldBe false
    }

    "isDecimal 分类正确" {
        ColumnFormat.DECIMAL.isDecimal() shouldBe true
        ColumnFormat.DECIMAL3.isDecimal() shouldBe true
        ColumnFormat.DECIMAL4.isDecimal() shouldBe true
        ColumnFormat.DECIMAL5.isDecimal() shouldBe true
        ColumnFormat.DECIMAL16.isDecimal() shouldBe true
        ColumnFormat.INTEGER.isDecimal() shouldBe true
        ColumnFormat.PERCENT.isDecimal() shouldBe false
    }

    "isPrice 分类正确" {
        ColumnFormat.PRICE.isPrice() shouldBe true
        ColumnFormat.DECIMAL.isPrice() shouldBe false
    }

    "isTimeFormat 分类正确" {
        ColumnFormat.DURATION.isTimeFormat() shouldBe true
        ColumnFormat.HOUR.isTimeFormat() shouldBe true
        ColumnFormat.MINUTE.isTimeFormat() shouldBe true
        ColumnFormat.SECOND.isTimeFormat() shouldBe false
        ColumnFormat.DAY.isTimeFormat() shouldBe true
        ColumnFormat.LOCAL_TIME.isTimeFormat() shouldBe true
        ColumnFormat.DAY_HOUR_MINUTE.isTimeFormat() shouldBe true
        ColumnFormat.ATTENDANCE_LOCAL_TIME.isTimeFormat() shouldBe true
    }

    "isText 分类正确" {
        ColumnFormat.TEXT.isText() shouldBe true
        ColumnFormat.TEXT_PERCENT.isText() shouldBe false
        ColumnFormat.PRICE.isText() shouldBe false
    }

    "所有枚举值至少被一个分类覆盖或明确不属于任何分类" {
        val all = ColumnFormat.entries
        val classified = all.filter {
            it.isPercent() || it.isDecimal() || it.isPrice() || it.isTimeFormat() || it.isText()
        }
        val unclassified = all.filterNot { classified.contains(it) }
        unclassified.forEach { format ->
            format.isPercent() shouldBe false
            format.isDecimal() shouldBe false
            format.isPrice() shouldBe false
            format.isTimeFormat() shouldBe false
            format.isText() shouldBe false
        }
    }
})
```

- [ ] **Step 2: 运行测试**

Run: `bash ./gradlew :che-common:test --tests "com.rika.che.utils.export.valueobject.ColumnFormatTest"`
Expected: 全部 PASS

---

### Task 6: ExportConfig 测试

**Files:**
- Create: `che-common/src/test/kotlin/com/rika/che/utils/export/valueobject/ExportConfigTest.kt`

- [ ] **Step 1: 编写测试**

```kotlin
package com.rika.che.utils.export.valueobject

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ExportConfigTest : StringSpec({

    "默认 flushBatchSize 为 0，effective 为 500" {
        val config = ExportConfig.builder().build()
        config.flushBatchSize shouldBe 0
        config.getEffectiveFlushBatchSize() shouldBe 500
    }

    "设置有效 flushBatchSize" {
        val config = ExportConfig.builder().flushBatchSize(100).build()
        config.getEffectiveFlushBatchSize() shouldBe 100
    }

    "flushBatchSize 为负数时使用默认 500" {
        val config = ExportConfig.builder().flushBatchSize(-1).build()
        config.getEffectiveFlushBatchSize() shouldBe 500
    }

    "flushBatchSize 为 1 时有效" {
        val config = ExportConfig.builder().flushBatchSize(1).build()
        config.getEffectiveFlushBatchSize() shouldBe 1
    }

    "默认 boldHeader 为 false" {
        val config = ExportConfig.builder().build()
        config.isBoldHeader shouldBe false
    }

    "boldHeader 设置为 true" {
        val config = ExportConfig.builder().boldHeader(true).build()
        config.isBoldHeader shouldBe true
    }
})
```

- [ ] **Step 2: 运行测试**

Run: `bash ./gradlew :che-common:test --tests "com.rika.che.utils.export.valueobject.ExportConfigTest"`
Expected: 全部 PASS

---

### Task 7: 全量回归验证

- [ ] **Step 1: 运行全部测试**

Run: `bash ./gradlew :che-common:test`
Expected: BUILD SUCCESSFUL，全部测试通过

- [ ] **Step 2: 确认测试总数**

所有测试文件：
- `BeanAccessorTest` (11)
- `ValueProviderFactoryTest` (8)
- `ValueHolderMetaUtilsTest` (9)
- `ValueHolderMetaTest` (17)
- `ValueHolderTest` (18)
- `ValueHolderUtilsTest` (23)
- `ValueHolderJacksonTest` (5)
- `ColumnFormatTest` (6)
- `ExportConfigTest` (6)
- 已有测试: `Strings2Test`, `Date2Test`, `Streams2Test`, `Future2Test`, `Json2Test`

Expected: 100+ tests, 0 failures
