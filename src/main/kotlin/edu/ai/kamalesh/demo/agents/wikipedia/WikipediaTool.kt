package edu.ai.kamalesh.demo.agents.wikipedia

import edu.ai.kamalesh.demo.agents.Response

interface WikipediaTool {
    fun wikiSearch(searchTerm: String): Response
}