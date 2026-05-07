package com.rika.che.utils

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class Future2Test : StringSpec({
    "waitDone 获取已完成 Future 结果" {
        Future2.waitDone(CompletableFuture.completedFuture(42)) shouldBe 42
    }

    "waitDone 带超时" {
        Future2.waitDone(CompletableFuture.completedFuture("hello"), 1, TimeUnit.SECONDS) shouldBe "hello"
    }

    "waitAllDone 批量等待" {
        val futures = listOf(
            CompletableFuture.completedFuture(1),
            CompletableFuture.completedFuture(2),
            CompletableFuture.completedFuture(3)
        )
        Future2.waitAllDone(futures) shouldBe listOf(1, 2, 3)
    }

    "waitAllDoneFlat 展平嵌套 List" {
        val futures = listOf(
            CompletableFuture.completedFuture(listOf(1, 2)),
            CompletableFuture.completedFuture(listOf(3))
        )
        Future2.waitAllDoneFlat(futures) shouldBe listOf(1, 2, 3)
    }

    "waitAllDoneVoid 等待无返回值任务" {
        val counter = AtomicInteger(0)
        val futures = listOf(
            CompletableFuture.runAsync { counter.incrementAndGet() },
            CompletableFuture.runAsync { counter.incrementAndGet() }
        )
        Future2.waitAllDoneVoid(futures)
        counter.get() shouldBe 2
    }
})
