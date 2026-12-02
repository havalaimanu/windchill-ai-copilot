
package com.windchill.copilot.services;

import java.io.IOException;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentService {

    private final VectorStore vectorStore;

    public DocumentService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }


    public List<Document> extractPdf(MultipartFile file)
    		throws IOException {

    	ByteArrayResource resource =
            new ByteArrayResource(file.getBytes()) {

    		@Override
    		public String getFilename() {
    			return file.getOriginalFilename();
    		}
    	};

    	PagePdfDocumentReader pdfReader =
    			new PagePdfDocumentReader(resource);

    	// Extract PDF pages
    	List<Document> pages = pdfReader.read();

    	// Print metadata of the first page
    	System.out.println(pages.get(0).getMetadata());

    	return pages;
}


    // Extract, split, and store PDF content in pgvector
    public int storePdf(MultipartFile file) throws IOException {

        // Step 1: Extract PDF text
        List<Document> documents = extractPdf(file);
        
        
     // Add the PDF filename to each document's metadata
        for (Document document : documents) {

            document.getMetadata().put(
                "source_file",
                file.getOriginalFilename()
            );

            System.out.println(
                "Page: " + document.getMetadata().get("page_number")
                + ", File: " + document.getMetadata().get("source_file")
            );
        }

        // Step 2: Split text into smaller chunks
        //token-based chunking
        TokenTextSplitter splitter =
                TokenTextSplitter.builder()
                        .withChunkSize(800)
                        .build();

        List<Document> chunks = splitter.apply(documents);
        
        System.out.println("===== CHUNK METADATA =====");

        for (Document chunk : chunks) {
            System.out.println(chunk.getMetadata());
        }

        // Step 3: Generate embeddings and store in pgvector
        //Gemini generates embeddings when vectorStore.add() runs.
        vectorStore.add(chunks);

        return chunks.size();
    }
    
    public List<Document> searchDocuments(String question) {

        SearchRequest request = SearchRequest.builder()
                .query(question)  //sends the user's question to the vector search.
                .topK(5)   //requests the five most relevant chunks
                .build();   //searches your PostgreSQL vector database and returns matching documents.

        return vectorStore.similaritySearch(request);
    }
}
