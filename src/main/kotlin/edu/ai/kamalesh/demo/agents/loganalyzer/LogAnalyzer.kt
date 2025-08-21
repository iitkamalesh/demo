package edu.ai.kamalesh.demo.agents.loganalyzer

import edu.ai.kamalesh.demo.agents.Response

interface LogAnalyzer {
    fun analyzeLog(log: String): Response
}