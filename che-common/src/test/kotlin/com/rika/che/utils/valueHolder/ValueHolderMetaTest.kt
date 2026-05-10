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
