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
