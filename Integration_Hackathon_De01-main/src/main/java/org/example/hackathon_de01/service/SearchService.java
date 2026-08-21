package org.example.hackathon_de01.service;

import lombok.RequiredArgsConstructor;
import org.example.hackathon_de01.model.entity.Product;
import org.example.hackathon_de01.repository.ProductRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {
    private final ProductRepository productRepository;
    private final PgVectorStore pgVectorStore;

    @Tool(description = """
            Hàm tìm kiếm thông tin sản phẩm theo tên sản phẩm
            Nếu không tìm thấy hàm trả về null
            """)
    public List<Product> searchProductByName(
            @ToolParam(description = "Từ khóa cần tìm kiếm")
            String keyword) {
        return productRepository.findAll().stream()
                .filter(product -> product.getName().toLowerCase().contains(keyword.toLowerCase()))
                .toList();
    }

    @Tool(description = """
            Hàm tìm kiếm thông tin sản phẩm theo danh mục
            Nếu không tìm thấy hàm trả về null
            """)
    public List<Product> searchProductByCategory(
            @ToolParam(description = "Tên danh mục cần tìm kiếm")
            String categoryName) {
        return productRepository.findAll().stream()
                .filter(product -> product.getCategory().getName().equalsIgnoreCase(categoryName))
                .toList();
    }

    @Tool(description = """
            Hàm tìm kiếm thông tin liên quan đến câu hỏi của khách hàng về cửa hàng
            Nếu không tìm thấy hàm trả về null
            """)
    public String getStoreInfo(
            @ToolParam(description = "Câu hỏi của khách hàng")
            String question) {

        List<Document> results = pgVectorStore.similaritySearch(question);
        if (results.isEmpty()) {
            return null;
        }
        return results.toString();
    }

}
