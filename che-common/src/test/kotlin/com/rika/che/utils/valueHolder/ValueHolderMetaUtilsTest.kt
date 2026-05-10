package com.rika.che.utils.valueHolder

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.maps.shouldContainExactly
import io.kotest.matchers.shouldBe

class ValueHolderMetaUtilsTest : StringSpec({

    class SampleBean(
        val name: String,
        val age: Int
    )

    data class SampleRecord(val name: String, val age: Int)

    "beanToMap JavaBean 驼峰" {
        val map = ValueHolderMetaUtils.beanToMap(SampleBean("Alice", 30), false)
        map shouldContainExactly mapOf("name" to "Alice", "age" to 30)
    }

    "beanToMap JavaBean snakeCase" {
        val map = ValueHolderMetaUtils.beanToMap(SampleBean("Bob", 25), true)
        map shouldContainExactly mapOf("name" to "Bob", "age" to 25)
    }

    "beanToMap Record 驼峰" {
        val map = ValueHolderMetaUtils.beanToMap(SampleRecord("Charlie", 35), false)
        map shouldContainExactly mapOf("name" to "Charlie", "age" to 35)
    }

    "createValueHolderMetaByClazz JavaBean 字段类型正确" {
        val meta = ValueHolderMetaUtils.createValueHolderMetaByClazz(SampleBean::class.java, false)
        meta.containsField("name") shouldBe true
        meta.containsField("age") shouldBe true
        meta.obtainFieldType("name") shouldBe String::class.java
        meta.obtainFieldType("age") shouldBe Int::class.javaObjectType
    }

    "createValueHolderMetaByClazz Record 字段类型正确" {
        val meta = ValueHolderMetaUtils.createValueHolderMetaByClazz(SampleRecord::class.java, false)
        meta.containsField("name") shouldBe true
        meta.containsField("age") shouldBe true
        meta.obtainFieldType("name") shouldBe String::class.java
        meta.obtainFieldType("age") shouldBe Int::class.javaObjectType
    }

    "createValueHolderMetaByClazz snakeCase 字段名转换" {
        val meta = ValueHolderMetaUtils.createValueHolderMetaByClazz(SampleBean::class.java, true)
        meta.containsField("name") shouldBe true
        meta.containsField("age") shouldBe true
    }

    "from -> beanToMap -> createValueHolderMetaByClazz 端到端" {
        val bean = SampleBean("Dave", 40)
        val meta = ValueHolderMetaUtils.createValueHolderMetaByClazz(SampleBean::class.java, false)
        val valueMap = ValueHolderMetaUtils.beanToMap(bean, false)
        val holder = meta.generate(valueMap)
        holder.getValue("name") shouldBe "Dave"
        holder.getValue("age") shouldBe 40
    }

    "clone 深拷贝" {
        val meta = ValueHolderMetaUtils.createValueHolderMetaByClazz(SampleBean::class.java, false)
        val cloned = ValueHolderMetaUtils.clone(meta)
        cloned.obtainFields() shouldBe meta.obtainFields()
        (cloned !== meta) shouldBe true
    }

    "fromValueMap 正确构建" {
        val map = mapOf("name" to "Eve", "age" to 20)
        val meta = ValueHolderMetaUtils.fromValueMap(map)
        meta.containsField("name") shouldBe true
        meta.containsField("age") shouldBe true
        meta.obtainFieldType("name") shouldBe String::class.java
        meta.obtainFieldType("age") shouldBe Integer::class.java
    }
})
