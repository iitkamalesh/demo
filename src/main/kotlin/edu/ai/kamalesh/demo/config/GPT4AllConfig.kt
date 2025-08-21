package edu.ai.kamalesh.demo.config

import com.hexadevlabs.gpt4all.LLModel
import edu.ai.kamalesh.demo.utils.logger
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.nio.file.Paths

@Configuration
class GPT4AllConfig(
    @param:Value("\${gpt4all.model.path}") private val modelPath: String
) {

    private val logger = logger()
    @Bean
    fun gpt4AllModel(): LLModel {
        val path = Paths.get(modelPath)
        logger.info("Initializing GPT4All model from path: {}", path.toAbsolutePath())

        return LLModel(path)
    }
}
