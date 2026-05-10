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
        ValueHolderUtils.addField(listOf(holder), "score", Int::class.javaObjectType, 100)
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
        ValueHolderUtils.containsField(emptyList<ValueHolder>(), "name") shouldBe false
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
