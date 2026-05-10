package com.rika.che.utils.valueHolder

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.maps.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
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
