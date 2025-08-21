package edu.ai.kamalesh.demo.agents.wikipedia

import dev.langchain4j.agent.tool.Tool
import edu.ai.kamalesh.demo.agents.Agents
import edu.ai.kamalesh.demo.agents.Response
import edu.ai.kamalesh.demo.utils.logger
import org.json.JSONObject
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import org.springframework.web.util.UriComponentsBuilder

@Component
class WikipediaToolImpl: WikipediaTool {
    private val logger = logger()
    private val restTemplate = RestTemplate()
    @Tool("Use this for factual knowledge from Wikipedia")
    override fun wikiSearch(searchTerm: String): Response {
        logger.info("Searching in wikipedia")
        return try {
            val url = UriComponentsBuilder.fromUriString("https://en.wikipedia.org/w/api.php")
                .queryParam("action", "query")
                .queryParam("list", "search")
                .queryParam("srsearch", searchTerm)
                .queryParam("format", "json")
                .toUriString()

            val response = restTemplate.getForObject(url, String::class.java)
            val jsonObj = JSONObject(response)
            val searchArray = jsonObj.getJSONObject("query").getJSONArray("search")

            val message =  if (searchArray.length() == 0) {
                "" // no results → trigger fallback
            } else {
                // Combine snippets or return the first result
                val snippet = searchArray.getJSONObject(0).getString("snippet")
                snippet.replace("<em>", "").replace("</em>", "") // clean HTML tags
            }
            Response(message, Agents.WIKIPEDIA)
        } catch (e: Exception) {
            Response("Error: ${e.message}", Agents.WIKIPEDIA)
        }
    }
}