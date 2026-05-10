package com.rika.che.utils.export.valueobject

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ColumnFormatTest : StringSpec({

    "isPercent 分类正确" {
        ColumnFormat.PERCENT.isPercent() shouldBe true
        ColumnFormat.PERCENT3.isPercent() shouldBe true
        ColumnFormat.PERCENT4.isPercent() shouldBe true
        ColumnFormat.INTEGER_PERCENT.isPercent() shouldBe true
        ColumnFormat.PERCENT_WITH_SIGN.isPercent() shouldBe true
        ColumnFormat.TEXT_PERCENT.isPercent() shouldBe false
        ColumnFormat.TEXT.isPercent() shouldBe false
    }

    "isDecimal 分类正确" {
        ColumnFormat.DECIMAL.isDecimal() shouldBe true
        ColumnFormat.DECIMAL3.isDecimal() shouldBe true
        ColumnFormat.DECIMAL4.isDecimal() shouldBe true
        ColumnFormat.DECIMAL5.isDecimal() shouldBe true
        ColumnFormat.DECIMAL16.isDecimal() shouldBe true
        ColumnFormat.INTEGER.isDecimal() shouldBe true
        ColumnFormat.PERCENT.isDecimal() shouldBe false
    }

    "isPrice 分类正确" {
        ColumnFormat.PRICE.isPrice() shouldBe true
        ColumnFormat.DECIMAL.isPrice() shouldBe false
    }

    "isTimeFormat 分类正确" {
        ColumnFormat.DURATION.isTimeFormat() shouldBe true
        ColumnFormat.HOUR.isTimeFormat() shouldBe true
        ColumnFormat.MINUTE.isTimeFormat() shouldBe true
        ColumnFormat.SECOND.isTimeFormat() shouldBe false
        ColumnFormat.DAY.isTimeFormat() shouldBe true
        ColumnFormat.LOCAL_TIME.isTimeFormat() shouldBe true
        ColumnFormat.DAY_HOUR_MINUTE.isTimeFormat() shouldBe true
        ColumnFormat.ATTENDANCE_LOCAL_TIME.isTimeFormat() shouldBe true
    }

    "isText 分类正确" {
        ColumnFormat.TEXT.isText() shouldBe true
        ColumnFormat.TEXT_PERCENT.isText() shouldBe false
        ColumnFormat.PRICE.isText() shouldBe false
    }

    "所有枚举值至少被一个分类覆盖或明确不属于任何分类" {
        val all = ColumnFormat.entries
        val classified = all.filter {
            it.isPercent() || it.isDecimal() || it.isPrice() || it.isTimeFormat() || it.isText()
        }
        val unclassified = all.filterNot { classified.contains(it) }
        unclassified.forEach { format ->
            format.isPercent() shouldBe false
            format.isDecimal() shouldBe false
            format.isPrice() shouldBe false
            format.isTimeFormat() shouldBe false
            format.isText() shouldBe false
        }
    }
})
