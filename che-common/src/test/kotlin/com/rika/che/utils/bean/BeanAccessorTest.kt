package com.rika.che.utils.bean

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.maps.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.lang.reflect.Method

class BeanAccessorTest : StringSpec({

    data class SampleData(val name: String, val age: Int, val active: Boolean)

    class JavaBean(
        val name: String,
        val age: Int
    )

    class BeanWithOnlyGetter {
        val computed: String get() = "hello"
    }

    class EmptyBean

    "JavaBean 解析出 getter 方法映射" {
        val accessors = BeanAccessor.accessors(JavaBean::class.java)
        accessors shouldHaveSize 2
        accessors shouldContainKey "name"
        accessors shouldContainKey "age"
        accessors.values.all { it is Method } shouldBe true
    }

    "JavaBean getter 返回类型正确" {
        val accessors = BeanAccessor.accessors(JavaBean::class.java)
        accessors["name"]!!.returnType shouldBe String::class.java
        accessors["age"]!!.returnType shouldBe Int::class.java
    }

    "JavaBean 不包含 class 属性" {
        val accessors = BeanAccessor.accessors(JavaBean::class.java)
        accessors.containsKey("class") shouldBe false
    }

    "JavaBean 无 setter 的属性仍然出现（只要有 getter）" {
        val accessors = BeanAccessor.accessors(BeanWithOnlyGetter::class.java)
        accessors shouldHaveSize 1
        accessors shouldContainKey "computed"
    }

    "Record 解析出 accessor 方法映射" {
        val accessors = BeanAccessor.accessors(SampleData::class.java)
        accessors shouldHaveSize 3
        accessors shouldContainKey "name"
        accessors shouldContainKey "age"
        accessors shouldContainKey "active"
    }

    "Record accessor 返回类型正确" {
        val accessors = BeanAccessor.accessors(SampleData::class.java)
        accessors["name"]!!.returnType shouldBe String::class.java
        accessors["age"]!!.returnType shouldBe Int::class.java
        accessors["active"]!!.returnType shouldBe Boolean::class.java
    }

    "Record 可以通过 accessor invoke 取值" {
        val record = SampleData("Alice", 30, true)
        val accessors = BeanAccessor.accessors(SampleData::class.java)
        accessors["name"]!!.invoke(record) shouldBe "Alice"
        accessors["age"]!!.invoke(record) shouldBe 30
        accessors["active"]!!.invoke(record) shouldBe true
    }

    "JavaBean 可以通过 getter invoke 取值" {
        val bean = JavaBean("Bob", 25)
        val accessors = BeanAccessor.accessors(JavaBean::class.java)
        accessors["name"]!!.invoke(bean) shouldBe "Bob"
        accessors["age"]!!.invoke(bean) shouldBe 25
    }

    "空 JavaBean 返回空 map" {
        val accessors = BeanAccessor.accessors(EmptyBean::class.java)
        accessors shouldHaveSize 0
    }

    "相同 Class 返回同一缓存实例" {
        val a = BeanAccessor.accessors(JavaBean::class.java)
        val b = BeanAccessor.accessors(JavaBean::class.java)
        (a === b) shouldBe true
    }

    "返回的 map 不可修改" {
        val accessors = BeanAccessor.accessors(JavaBean::class.java)
        try {
            @Suppress("UNCHECKED_CAST")
            (accessors as MutableMap<String, Method>).put("hack", accessors["name"]!!)
            throw AssertionError("should be UnsupportedOperationException")
        } catch (_: UnsupportedOperationException) {
        }
    }
})
