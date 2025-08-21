package edu.ai.kamalesh.demo.agents.calculator

import dev.langchain4j.agent.tool.Tool
import edu.ai.kamalesh.demo.agents.Agents
import edu.ai.kamalesh.demo.agents.Response
import edu.ai.kamalesh.demo.agents.gpt4all.Gpt4All
import edu.ai.kamalesh.demo.utils.logger
import org.springframework.stereotype.Component
import org.graalvm.polyglot.Context

@Component
class CalculatorToolImpl(private val gpt4All: Gpt4All,): CalculatorTool {
    private val logger = logger()

    @Tool(name = "Calculator", value = ["Calculate a math expression, e.g., 2 + 2 or 1500 / 3"])
    override fun calculate(expression: String): Response {
        logger.info("Calculator tool called")
        return try {
            val result = Context.newBuilder("js")
                .allowAllAccess(true) // optional, depending on what you allow
                .build().use { context ->
                    val result = context.eval("js", expression)
                    result.toString()
                }
            Response(result, Agents.CALCULATOR)
        } catch (e: Exception) {
            logger.info("Operation not supported: ${e.message}")
            gpt4All.aiSearch(expression)
        }
    }
}
