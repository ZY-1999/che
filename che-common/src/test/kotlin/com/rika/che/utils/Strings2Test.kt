package com.rika.che.utils

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

class Strings2Test : StringSpec({
    "isBlank/isNotBlank 判空" {
        Strings2.isBlank(null) shouldBe true
        Strings2.isBlank("") shouldBe true
        Strings2.isBlank("  ") shouldBe true
        Strings2.isBlank("a") shouldBe false
        Strings2.isNotBlank("a") shouldBe true
        Strings2.isNotBlank("") shouldBe false
    }

    "countWhitespace/countNonWhitespace 统计空白" {
        Strings2.countWhitespace("a b c") shouldBe 2
        Strings2.countWhitespace("abc") shouldBe 0
        Strings2.countWhitespace(null) shouldBe 0
        Strings2.countNonWhitespace("a b c") shouldBe 3
        Strings2.countNonWhitespace(null) shouldBe 0
    }

    "secureForPrint 遮盖打印" {
        Strings2.secureForPrint("secret") shouldBe "******"
        Strings2.secureForPrint(null) shouldBe null
    }

    "htmlEscape HTML 转义" {
        Strings2.htmlEscape("<div>&\"'") shouldBe "&lt;div&gt;&amp;&quot;&#39;"
        Strings2.htmlEscape("plain") shouldBe "plain"
        Strings2.htmlEscape(null) shouldBe null
        Strings2.htmlEscape("") shouldBe null
    }

    "trim/trimAll 去除空白" {
        Strings2.trim(" hello ") shouldBe "hello"
        Strings2.trim(null) shouldBe null
        Strings2.trim("  ") shouldBe ""
        Strings2.trimAll("a b c") shouldBe "abc"
        Strings2.trimAll(null) shouldBe null
    }

    "countWords 统计字数（中文算2）" {
        Strings2.countWords("abc") shouldBe 3
        Strings2.countWords("你好") shouldBe 4
        Strings2.countWords("a你b") shouldBe 4
        Strings2.countWords(null) shouldBe 0
    }

    "splitToList/splitToSet 拆分" {
        Strings2.splitToList("a,b,c") shouldContainExactly listOf("a", "b", "c")
        Strings2.splitToList("a,,b") shouldContainExactly listOf("a", "b")
        Strings2.splitToList(" a , b ") shouldContainExactly listOf("a", "b")
        Strings2.splitToList(null) shouldContainExactly emptyList()
        Strings2.splitToList("a|b|c", "|") shouldContainExactly listOf("a", "b", "c")
        Strings2.splitToSet("a,b,a") shouldBe setOf("a", "b")
        Strings2.splitToSet("a|b|a", "|") shouldBe setOf("a", "b")
    }

    "format 占位符替换" {
        Strings2.format("hello {} world {}", "a", "b") shouldBe "hello a world b"
    }

    "camelToUnderscore/underscoreToCamel 命名转换" {
        Strings2.camelToUnderscore("helloWorld") shouldBe "hello_world"
        Strings2.camelToUnderscore("simpleTest") shouldBe "simple_test"
        Strings2.camelToUnderscore(null) shouldBe null
        Strings2.camelToUnderscore("") shouldBe ""
        Strings2.underscoreToCamel("hello_world") shouldBe "helloWorld"
        Strings2.underscoreToCamel("simple_test") shouldBe "simpleTest"
        Strings2.underscoreToCamel(null) shouldBe null
    }

    "blur 字符模糊化" {
        Strings2.blur("1") shouldBe "*"
        Strings2.blur("12") shouldBe "1*"
        Strings2.blur("123") shouldBe "1*3"
        Strings2.blur("1234") shouldBe "1**4"
        Strings2.blur(null) shouldBe null
        Strings2.blur("") shouldBe ""
    }

    "blurMobile 手机号模糊化" {
        Strings2.blurMobile("13812345678") shouldBe "138****5678"
        Strings2.blurMobile("123") shouldBe "***"
        Strings2.blurMobile(null) shouldBe null
    }

    "blurPhone 座机号模糊化" {
        Strings2.blurPhone("027-66123456") shouldBe "027-66****56"
        Strings2.blurPhone("12") shouldBe "**"
        Strings2.blurPhone("123456") shouldBe "12****"
        Strings2.blurPhone(null) shouldBe null
    }
})
