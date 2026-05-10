package com.rika.che.utils.jackson

import com.fasterxml.jackson.databind.ObjectMapper
import com.rika.che.utils.valueHolder.ValueHolder
import com.rika.che.utils.valueHolder.ValueHolderMeta
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.math.BigDecimal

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
