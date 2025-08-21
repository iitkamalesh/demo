package edu.ai.kamalesh.demo.codeindexing

interface CodeIndexingTool {

    /**
     * Index all code files under the given directory (or configured root directory)
     * @param extensions file extensions to include (default: kt, java)
     */
    fun indexCodebase(extensions: List<String> = listOf("kt", "kts", "md", "properties"))

    /**
     * Search for relevant code snippets based on a query (logs, error messages, etc.)
     * @param query input string to match against code embeddings
     * @param topK number of top results to return
     * @return concatenated string of relevant code snippets
     */
    fun searchRelevantCode(query: String, topK: Int = 5): String
}
