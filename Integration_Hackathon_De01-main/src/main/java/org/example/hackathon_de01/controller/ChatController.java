package org.example.hackathon_de01.controller;

import lombok.RequiredArgsConstructor;
import org.example.hackathon_de01.service.RAGService;
import org.example.hackathon_de01.service.SearchService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {
    private final RAGService ragService;
    private final SearchService searchService;
    private final ChatClient chatClient;

    @PostMapping("/ingest-store-info")
    public ResponseEntity<String> ingestDocument(@RequestParam("file") MultipartFile file){
        Resource resource = file.getResource();

        return ResponseEntity.ok().body(ragService.ingestDocument(resource)+"\nTên tài liệu: "+file.getOriginalFilename());
    }

    @PostMapping
    public String chat(@RequestParam String sessionId,
                       @RequestParam String mesage){
        return chatClient.prompt()
                .system("""
                        Bạn là trợ lý AI, hãy sử dụng các tool để trả lời câu hỏi của người dùng.

                        Yêu cầu nghiêm ngặt:
                        1. Chỉ sử dụng các tool để trả lời câu hỏi
                        2. Nếu không có dữ liệu trả về hoặc dữ liệu trả về null hãy lịch sự trả lời chính xác như sau: "Xin lỗi,
                        tôi không có đủ thông tin để trả lời câu hỏi của bạn, bạn có thể hỏi câu hỏi khác"
                        3. Tuyệt đối không bịa thông tin để trả lời.

                        Khi cần tìm kiếm thông tin sản phẩm theo tên/từ khóa, sử dụng tool searchProductByName. Nếu có dữ liệu trả về, hãy
                        trả lời theo cấu trúc sau:
                        Tên sản phẩm: <tên sản phẩm>
                        Giá: <giá sản phẩm>
                        Tồn kho: <tồn kho sản phẩm>
                        Danh mục: <danh mục sản phẩm>
                        Nếu có nhiều sản phẩm khớp kết quả, hãy liệt kê tất cả các sản phẩm theo cấu trúc trên, mỗi sản phẩm cách nhau bằng một dòng trống.
    
                        Khi cần tìm kiếm thông tin sản phẩm theo danh mục, sử dụng tool searchProductByCategory. Nếu có dữ liệu trả về, hãy 
                        trả lời theo cấu trúc sau:
                        Tên sản phẩm: <tên sản phẩm>
                        Giá: <giá sản phẩm>
                        Tồn kho: <tồn kho sản phẩm>
                        Nếu có nhiều sản phẩm khớp kết quả, hãy liệt kê tất cả các sản phẩm theo cấu trúc trên, mỗi sản phẩm cách nhau bằng một dòng trống.
                        
                        Khi cần tìm kiếm thông tin liên quan đến câu hỏi của khách hàng về cửa hàng, sử dụng tool getStoreInfo. Nếu có dữ liệu trả về, hãy
                        trả lời theo cấu trúc sau:
                        <thông tin liên quan đến câu hỏi của khách hàng về cửa hàng>
                        
                        Khi cần yêu cầu đặt hàng cho khách hàng, sử dụng tool createOrder. Nếu có dữ liệu trả về, hãy 
                        trả lời theo câ trúc sau:
                        <thông tin liên quan đến kết quả đặt quân hàng>
                        """)
                .user(mesage)
                .advisors(advisorSpec -> advisorSpec.param("chat_memory_conversation_id",sessionId))
                .tools(searchService)
                .call()
                .content();
    }
}