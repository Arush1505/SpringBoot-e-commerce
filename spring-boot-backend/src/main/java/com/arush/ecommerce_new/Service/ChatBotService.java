package com.arush.ecommerce_new.Service;



import com.pgvector.PGvector;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatBotService {

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private PgVectorStore vectorStore;

    @Autowired
    private ChatClient chatClient;


    public String getBotResponse(String userQuery){
        try {
            String promptStringTemplate = Files.readString(
                    resourceLoader.getResource("classpath:prompts/chatbot-rag-prompt.txt")
                            .getFile()
                            .toPath()
            );


            // Context refers to only the necessary data from database . Which we can only have if we have similiartiy search bwteeen user query and vector database

            String context =fetchSemanticContext(userQuery);

            Map<String,Object> variables = new HashMap<>();
            variables.put("context",context);
            variables.put("userQuery",userQuery);


//            PromptTemplate promptTemplate = PromptTemplate.builder()
//                    .template(promptStringTemplate)
//                    .variables(variables)
//                    .build();

            return chatClient.prompt().user(promptUserSpec -> promptUserSpec.text(promptStringTemplate).params(variables)).call().content();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String fetchSemanticContext(String userQuery) {

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(userQuery)
                        .topK(5)
                        .similarityThreshold(0.5f)
                        .build()
        );
        StringBuilder context = new StringBuilder();
        for (Document document : documents) {
            context.append(document.getFormattedContent()).append("\n");
        }
        return context.toString();
    }

}
