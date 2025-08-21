package edu.ai.kamalesh.demo.agents.loganalyzer

import edu.ai.kamalesh.demo.utils.logger
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.io.File

@Component
class LogStreamingService(
    private val logAnalyzer: LogAnalyzer,
    @param:Value("\${logging.file.name}")
    private val filePath: String,
) {
    private val logger = logger()

    fun tailLogFile() {
        logger.info("tailLogFile -> reading logs")
        val file = File(filePath)
        file.bufferedReader().useLines { lines ->
            lines.forEach { line ->
                logAnalyzer.analyzeLog(line)
            }
        }
    }

    // For real-time tailing
    fun tailLogFileRealtime() {
        logger.info("tailLogFileRealtime -> reading live logs")
        val file = File(filePath)
        var lastPosition = 0L

        while (true) {
            val lines = file.readLines().drop(lastPosition.toInt())
            lines.forEach { line ->
                logAnalyzer.analyzeLog(line)
            }
            lastPosition += lines.size
            Thread.sleep(500) // adjust interval
        }
    }
}
