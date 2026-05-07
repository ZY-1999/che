package com.rika.che.utils

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import java.util.function.BinaryOperator

class Streams2Test : StringSpec({
    val list = listOf(1, 2, 3, 4, 5)

    "filter 按条件过滤" {
        Streams2.filter(list) { it > 3 } shouldContainExactly listOf(4, 5)
    }

    "filterToSet 返回 Set" {
        Streams2.filterToSet(list) { it > 3 } shouldContainExactlyInAnyOrder setOf(4, 5)
    }

    "anyMatch 集合/数组匹配" {
        Streams2.anyMatch(list) { it == 3 } shouldBe true
        Streams2.anyMatch(list) { it == 6 } shouldBe false
        Streams2.anyMatch(arrayOf(1, 2, 3)) { it == 2 } shouldBe true
    }

    "noneMatch 集合/数组全不匹配" {
        Streams2.noneMatch(list) { it > 10 } shouldBe true
        Streams2.noneMatch(arrayOf(1, 2)) { it > 5 } shouldBe true
    }

    "allMatch 集合/数组全匹配" {
        Streams2.allMatch(list) { it > 0 } shouldBe true
        Streams2.allMatch(list) { it > 3 } shouldBe false
        Streams2.allMatch(arrayOf(1, 2)) { it > 0 } shouldBe true
    }

    "concat 合并两个集合" {
        Streams2.concat(listOf(1, 2), listOf(3, 4)) shouldContainExactly listOf(1, 2, 3, 4)
    }

    "join 拼接 Long 集合" {
        Streams2.join(listOf(1L, 2L, 3L), ",") shouldBe "1,2,3"
    }

    "reject 反向过滤" {
        Streams2.reject(list) { it <= 2 } shouldContainExactly listOf(3, 4, 5)
    }

    "distinct 去重" {
        Streams2.distinct(listOf(1, 2, 2, 3, 3)) shouldContainExactly listOf(1, 2, 3)
    }

    "distinctBy 按字段去重" {
        data class Item(val key: String, val value: Int)
        val items = listOf(Item("a", 1), Item("b", 2), Item("a", 3))
        Streams2.distinctBy(items) { it.key } shouldContainExactly listOf(Item("a", 1), Item("b", 2))
    }

    "map 集合/数组转换" {
        Streams2.map(list) { it * 2 } shouldContainExactly listOf(2, 4, 6, 8, 10)
        Streams2.map(arrayOf("a", "b")) { it.uppercase() } shouldContainExactly listOf("A", "B")
    }

    "mapNotNull 过滤 null 结果" {
        Streams2.mapNotNull(list) { if (it > 3) it else null } shouldContainExactly listOf(4, 5)
    }

    "mapAsSet 集合/数组转 Set" {
        Streams2.mapAsSet(list) { "n$it" } shouldContainExactlyInAnyOrder setOf("n1", "n2", "n3", "n4", "n5")
        Streams2.mapAsSet(arrayOf(1, 2)) { it * 10 } shouldContainExactlyInAnyOrder setOf(10, 20)
    }

    "flatMap 嵌套集合展平" {
        Streams2.flatMap(listOf(listOf(1, 2), listOf(3, 4))) { it } shouldContainExactly listOf(1, 2, 3, 4)
        Streams2.flatMap(listOf(listOf(1, 2), listOf(3))) shouldContainExactly listOf(1, 2, 3)
    }

    "flatMapAsSet 展平为 Set" {
        Streams2.flatMapAsSet(listOf(listOf(1, 2), listOf(2, 3))) shouldContainExactlyInAnyOrder setOf(1, 2, 3)
    }

    "toMap 生成 Map" {
        Streams2.toMap(listOf("a", "b"), { it }, { it.uppercase() }) shouldBe mapOf("a" to "A", "b" to "B")
    }

    "toMap allowNullValue 允许 null 值" {
        val result = Streams2.toMap(listOf("a", "b"), { it }, { if (it == "b") null else it }, true)
        result["a"] shouldBe "a"
        result["b"] shouldBe null
    }

    "toMap allowNullValue=false 走常规路径" {
        Streams2.toMap(listOf("a"), { it }, { it.uppercase() }, false) shouldBe mapOf("a" to "A")
    }

    "groupingBy 集合/数组分组" {
        Streams2.groupingBy(listOf("a", "bb", "ccc")) { it.length } shouldBe mapOf(1 to listOf("a"), 2 to listOf("bb"), 3 to listOf("ccc"))
        Streams2.groupingBy(arrayOf("a", "bb")) { it.length } shouldBe mapOf(1 to listOf("a"), 2 to listOf("bb"))
    }

    "groupingBy allowNullKey 允许 null 键" {
        val result = Streams2.groupingBy(listOf("a", "b"), { it }, true)
        result["a"] shouldContainExactly listOf("a")
    }

    "sumDouble 求和" {
        Streams2.sumDouble(listOf(1.0, 2.5, 3.5)) { it } shouldBe 7.0
    }

    "zipToMap 键值对合并" {
        Streams2.zipToMap(listOf("a", "b"), listOf(1, 2)) shouldBe mapOf("a" to 1, "b" to 2)
        Streams2.zipToMap(listOf("a"), listOf(1, 2)) shouldBe mapOf("a" to 1)
    }

    "pick 从 Map 中选取指定键" {
        Streams2.pick(mapOf("a" to 1, "b" to 2, "c" to 3), listOf("a", "c", "d")) shouldBe mapOf("a" to 1, "c" to 3)
    }

    "mapWithIndex 带索引转换" {
        Streams2.mapWithIndex(listOf("a", "b", "c")) { v, i -> "$i:$v" } shouldContainExactly listOf("0:a", "1:b", "2:c")
    }

    "throwingMerger 遇重复抛异常" {
        val merger: BinaryOperator<String> = Streams2.throwingMerger()
        shouldThrow<IllegalStateException> { merger.apply("a", "b") }
    }

    "mergeAndDistinct 合并去重保留首个" {
        data class Item(val id: Int, val name: String)
        val list1 = listOf(Item(1, "a"), Item(2, "b"))
        val list2 = listOf(Item(2, "c"), Item(3, "d"))
        val result = Streams2.mergeAndDistinct(list1, list2) { it.id }
        result.map { it.id } shouldContainExactly listOf(1, 2, 3)
        result.find { it.id == 2 }!!.name shouldBe "b"
    }
})
