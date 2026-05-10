package com.rika.che.utils.export

import com.rika.che.utils.export.valueprovider.ValueProviderFactory
import com.rika.che.utils.valueHolder.ValueHolder
import com.rika.che.utils.valueHolder.ValueHolderMeta
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class ValueProviderFactoryTest : StringSpec({

    "ValueHolderValueProvider 通过 key 取值" {
        val meta = ValueHolderMeta(2)
        meta.addProperty("name", String::class.java)
        meta.addProperty("age", Int::class.java)
        val holder = meta.generate()
        holder.setValue("name", "Alice")
        holder.setValue("age", 30)

        val provider = ValueProviderFactory.create(holder)
        provider.getValue("name") shouldBe "Alice"
        provider.getValue("age") shouldBe 30
        provider.getValue("unknown") shouldBe null
        provider.getSource() shouldBe holder
    }

    data class SampleBean(val name: String, val age: Int)

    "JavaBeanValueProvider 通过 getter 取值" {
        val bean = SampleBean("Bob", 25)
        val provider = ValueProviderFactory.create(bean)
        provider.getValue("name") shouldBe "Bob"
        provider.getValue("age") shouldBe 25
        provider.getValue("unknown") shouldBe null
        provider.getSource() shouldBe bean
    }

    "RecordValueProvider 通过 accessor 取值" {
        val record = UserRecord("Charlie", 35)
        val provider = ValueProviderFactory.create(record)
        provider.getValue("name") shouldBe "Charlie"
        provider.getValue("age") shouldBe 35
        provider.getValue("unknown") shouldBe null
        provider.getSource() shouldBe record
    }

    "ValueProviderFactory 对 IValueHolder 选择 ValueHolderValueProvider" {
        val holder = ValueHolder.empty()
        val provider = ValueProviderFactory.create(holder)
        provider.shouldNotBeNull()
    }

    "ValueProviderFactory.createAll 批量转换" {
        val beans = listOf(SampleBean("A", 1), SampleBean("B", 2))
        val providers = ValueProviderFactory.createAll(beans)
        providers.size shouldBe 2
        providers[0].getValue("name") shouldBe "A"
        providers[1].getValue("name") shouldBe "B"
    }

    "ValueProviderFactory.createAll 空列表返回空" {
        val providers = ValueProviderFactory.createAll(emptyList<Any>())
        providers.isEmpty() shouldBe true
    }
})
