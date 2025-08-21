package edu.ai.kamalesh.demo.agents.codefixer

import edu.ai.kamalesh.demo.agents.Response

interface CodeFixerTool {
    fun proposeFix(logs: String, relatedCode: String = ""): Response
}