package com.hassanstudio.nada

import com.google.adk.kt.agents.*
import com.google.adk.kt.litertlm.LiteRtLmModel
import com.google.adk.kt.runners.InMemoryRunner
import com.google.adk.kt.types.Content
import com.google.adk.kt.types.Part
import com.google.adk.kt.types.Role
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File

object LocalEngine {
    private var current: LiteRtLmModel? = null

    @JvmStatic @Synchronized fun unload() {
        val old=current
        current=null
        old?.close()
    }

    @JvmStatic @Synchronized fun infer(file:File, cache:File, rules:String, task:String):String {
        require(file.isFile)
        val model=current ?: LiteRtLmModel.create(
            EngineConfig(modelPath=file.absolutePath,backend=Backend.CPU(),cacheDir=cache.absolutePath),
            name="gemma-4-E2B-it"
        ).also { current=it }
        val agent=LlmAgent(name="Nada",model=model,instruction=Instruction(rules))
        val runner=InMemoryRunner(agent=agent,appName="NadaLocal")
        return runBlocking {
            withTimeout(90000L) {
                var answer=""
                runner.runAsync(userId="device",sessionId="task",
                    newMessage=Content(role=Role.USER,parts=listOf(Part(text=task))),
                    runConfig=RunConfig(streamingMode=StreamingMode.NONE,maxLlmCalls=1)
                ).collect { event ->
                    if(event.author=="Nada"){
                        val body=event.content?.parts.orEmpty().mapNotNull { it.text }.joinToString("")
                        if(body.isNotBlank())answer=body
                    }
                }
                answer.trim()
            }
        }
    }
}
