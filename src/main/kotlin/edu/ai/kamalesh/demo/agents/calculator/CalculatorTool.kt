package edu.ai.kamalesh.demo.agents.calculator

import edu.ai.kamalesh.demo.agents.Response

interface CalculatorTool {
    fun calculate(expression: String): Response
}