package smartsupport.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class ClaudeConfig {

    @Bean(destroyMethod = "close")
    public AnthropicClient anthropicClient(@Value("${claude.api-key-file}") Path keyFile) {
        return AnthropicOkHttpClient.builder().apiKey(readKey(keyFile)).build();
    }

    private static String readKey(Path keyFile) {
        String key;
        try {
            key = Files.readString(keyFile).strip();
        } catch (IOException e) {
            throw new IllegalStateException("No Claude API key found at " + keyFile + ".");
        }
        if (key.isEmpty()) {
            throw new IllegalStateException("The key file " + keyFile + " is empty.");
        }
        return key;
    }
}
