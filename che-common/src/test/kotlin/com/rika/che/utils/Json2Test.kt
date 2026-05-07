package com.rika.che.utils

import com.fasterxml.jackson.core.type.TypeReference
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class Json2Test : StringSpec({

    "toJson 序列化对象" {
        Json2.toJson(mapOf("name" to "test", "value" to 42)) shouldBe """{"name":"test","value":42}"""
        Json2.toJson(null) shouldBe null
    }

    "toJson 支持 LocalDateTime 格式化" {
        val now = java.time.LocalDateTime.of(2024, 6, 15, 10, 30, 45)
        Json2.toJson(mapOf("time" to now)) shouldBe """{"time":"2024-06-15 10:30:45"}"""
    }

    "toObject 反序列化空输入返回 null" {
        Json2.toObject("", Map::class.java) shouldBe null
        Json2.toObject(null as String?, Map::class.java) shouldBe null
    }

    "toObject/toList 多种反序列化方式" {
        val json = """{"name":"test"}"""
        val map = Json2.toObject(json, Map::class.java)
        map!!["name"] shouldBe "test"

        val refResult = Json2.toObject(json, object : TypeReference<Map<String, Any>>() {})
        refResult!!["name"] shouldBe "test"

        val javaType = Json2.getCollectionType(Map::class.java)
        val listResult = Json2.toList("""[{"name":"a"},{"name":"b"}]""", Map::class.java)
        listResult!!.size shouldBe 2
    }

    "toObject/toList byte 数组" {
        val bytes = """{"key":"val"}""".toByteArray()
        val result = Json2.toObject(bytes, Map::class.java)
        result!!["key"] shouldBe "val"

        val listBytes = """[1,2]""".toByteArray()
        val list = Json2.toList(listBytes, Int::class.java)
        list!!.size shouldBe 2
    }

    "readTree 解析 JSON 树" {
        val node = Json2.readTree("""{"key":"value"}""")
        node shouldNotBe null
        node!!.get("key").asText() shouldBe "value"
        Json2.readTree("") shouldBe null
        Json2.readTree(null as String?) shouldBe null
    }

    "isValidJson/isJsonObject/isJsonArray 类型判断" {
        Json2.isValidJson("""{"a":1}""") shouldBe true
        Json2.isValidJson("invalid") shouldBe false
        Json2.isValidJson("") shouldBe false

        Json2.isJsonObject("""{"a":1}""") shouldBe true
        Json2.isJsonObject("""[1,2]""") shouldBe false
        Json2.isJsonObject("") shouldBe false

        Json2.isJsonArray("""[1,2]""") shouldBe true
        Json2.isJsonArray("""{"a":1}""") shouldBe false
        Json2.isJsonArray("") shouldBe false
    }

    "mapper/getCollectionType/getParametrizedType/constructType 工具方法" {
        Json2.mapper() shouldNotBe null
        Json2.getCollectionType(String::class.java).isCollectionLikeType shouldBe true
        Json2.getParametrizedType(java.util.ArrayList::class.java, String::class.java) shouldNotBe null
        Json2.constructType(String::class.java) shouldNotBe null
    }
})
