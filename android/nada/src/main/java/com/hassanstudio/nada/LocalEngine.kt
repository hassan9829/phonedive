package com.hassanstudio.nada

import com.google.ai.edge.litertlm.*
import java.io.File

object LocalEngine {
    private var current: Engine? = null
    @Volatile private var selected = ""
    @Volatile private var mode = "auto"
    @Volatile private var report = ""

    @JvmStatic fun status(): String = report

    @JvmStatic @Synchronized fun unload() {
        val old = current
        current = null
        selected = ""
        old?.close()
    }

    @JvmStatic fun configure(value: String) {
        mode = value
    }

    private fun describe(t: Throwable): String =
        generateSequence(t) { it.cause }.take(4).joinToString(" • ") {
            it.javaClass.simpleName + " " + it.message.orEmpty()
                .replace(Regex("AIza[\\w-]+"), "[hidden]").take(350)
        }

    @JvmStatic @Synchronized fun infer(file: File, cache: File, rules: String, task: String): String {
        require(file.isFile)
        val choices = when (val policy = mode) {
            "cpu", "gpu" -> listOf(policy)
            else -> if (selected == "cpu") listOf("cpu","gpu") else listOf("gpu","cpu")
        }
        val errors = mutableListOf<String>()
        for (kind in choices) {
            var stage = "تهيئة المحرك"
            try {
                if (selected != kind) unload()
                val dir = File(cache, "nada-v9-$kind")
                check(dir.isDirectory || dir.mkdirs()) { "Cache directory unavailable" }
                val engine = current ?: Engine(EngineConfig(
                    modelPath = file.absolutePath,
                    backend = if (kind == "gpu") Backend.GPU() else Backend.CPU(),
                    maxNumTokens = 2048,
                    cacheDir = dir.absolutePath
                )).also {
                    current = it
                    it.initialize()
                    selected = kind
                }
                stage = "إنشاء المحادثة"
                val result = engine.createConversation().use { chat ->
                    stage = "تحليل الأمر"
                    chat.sendMessage("$rules\nRequest: $task\nPlan:").toString().trim()
                }
                check(result.isNotBlank()) { "Empty response" }
                report = kind.uppercase() + if (errors.isEmpty()) "" else "\n" + errors.joinToString("\n")
                return result
            } catch (e: Throwable) {
                if (e is VirtualMachineError || e is ThreadDeath) throw e
                errors.add(kind.uppercase() + " • " + stage + " • " + describe(e))
                runCatching { unload() }
            }
        }
        report = errors.joinToString("\n")
        throw IllegalStateException(report)
    }
}
