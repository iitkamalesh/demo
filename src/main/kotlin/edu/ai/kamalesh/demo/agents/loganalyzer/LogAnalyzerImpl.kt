package edu.ai.kamalesh.demo.agents.loganalyzer

import dev.langchain4j.agent.tool.Tool
import edu.ai.kamalesh.demo.agents.Agents
import edu.ai.kamalesh.demo.agents.Response
import edu.ai.kamalesh.demo.agents.codefixer.CodeFixerTool
import edu.ai.kamalesh.demo.codeindexing.CodeIndexingTool
import edu.ai.kamalesh.demo.agents.gpt4all.Gpt4All
import edu.ai.kamalesh.demo.utils.logger
import org.springframework.stereotype.Component

@Component
class LogAnalyzerImpl(
    private val agenticAI: Gpt4All,
    private val codeIndexingAgent: CodeIndexingTool,
    private val codeFixerAgent: CodeFixerTool,
) : LogAnalyzer {

    private val logger = logger()

    @Tool(
        name = "LogAnalyzer",
        value = [
            "Detect errors, exceptions, and warnings in log lines.",
            "Summarize root causes and suggest fixes.",
            "Ignore info or debug lines."
        ]
    )
    override fun analyzeLog(log: String): Response {
        logger.info("LogAnalyzer -> analyzing logs")

        val errorLines = mutableListOf<String>()
        val warningLines = mutableListOf<String>()

        log.lines().forEach { line ->
            when {
                line.contains("ERROR", ignoreCase = true) || line.contains("Exception") -> errorLines.add(line)
                line.contains("WARN", ignoreCase = true) -> warningLines.add(line)
            }
        }

        if (errorLines.isEmpty() && warningLines.isEmpty()) {
            return Response("No errors or warnings detected in logs.", Agents.LOG_ANALYZER)
        }

        val userMessage = buildString {
            append("Analyze the following logs:\n\n")
            if (errorLines.isNotEmpty()) {
                append("Errors:\n${errorLines.joinToString("\n")}\n\n")
            }
            if (warningLines.isNotEmpty()) {
                append("Warnings:\n${warningLines.joinToString("\n")}\n\n")
            }
            append("Provide actionable suggestions for resolving issues.")
        }

        // Step 1: AI log summary
        val aiSummary = agenticAI.aiSearch(userMessage).message

        // Step 2: Fetch related code context
        val relevantCode = codeIndexingAgent.searchRelevantCode(aiSummary)

        // Step 3: Propose fix
        val suggestedFix = codeFixerAgent.proposeFix(aiSummary, relevantCode)

        // Build response
        val responseMessage = buildString {
            if (errorLines.isNotEmpty()) append("Errors found:\n${errorLines.joinToString("\n")}\n\n")
            if (warningLines.isNotEmpty()) append("Warnings found:\n${warningLines.joinToString("\n")}\n\n")
            append("AI Summary:\n$aiSummary\n\n")
            append("Relevant Code Snippets:\n$relevantCode\n\n")
            append("Suggested Fix:\n$suggestedFix")
        }

        return Response(responseMessage, Agents.LOG_ANALYZER)
    }
}

