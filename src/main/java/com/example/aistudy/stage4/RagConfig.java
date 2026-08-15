package com.example.aistudy.stage4;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallzhv15.BgeSmallZhV15EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
public class RagConfig {

    @Bean
    public EmbeddingModel localEmbeddingModel() {
        return new BgeSmallZhV15EmbeddingModel();
    }

    @Bean
    public InMemoryEmbeddingStore<TextSegment> companyPolicyEmbeddingStore(
            EmbeddingModel localEmbeddingModel) throws Exception {
        String text = new ClassPathResource("knowledge/company-policy.txt")
                .getContentAsString(StandardCharsets.UTF_8);

        Document document = Document.from(
                text,
                Metadata.from("source", "company-policy.txt"));

        DocumentSplitter splitter = DocumentSplitters.recursive(120, 20);
        List<TextSegment> segments = splitter.split(document);

        Response<List<Embedding>> response = localEmbeddingModel.embedAll(segments);
        InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();
        store.addAll(response.content(), segments);
        return store;
    }

    @Bean
    public ContentRetriever companyPolicyContentRetriever(
            EmbeddingStore<TextSegment> companyPolicyEmbeddingStore,
            EmbeddingModel localEmbeddingModel) {
        return new EmbeddingStoreContentRetriever(
                companyPolicyEmbeddingStore,
                localEmbeddingModel,
                3);
    }
}
