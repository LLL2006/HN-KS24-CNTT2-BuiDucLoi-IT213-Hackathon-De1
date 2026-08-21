package org.example.hackathon_de01.service;

import lombok.RequiredArgsConstructor;
import org.example.hackathon_de01.model.entity.Order;
import org.example.hackathon_de01.repository.CustomerRepository;
import org.example.hackathon_de01.repository.OrderRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    private class Items{
        String productName;
        Double Quantity;
    }
//
//    @Tool(description = """
//            Hàm tạo đơn hàng theo thông tin khách hàng
//            Nếu không tìm thấy hàm trả về null
//            """)
//    public Order CreateOrder(
//            @ToolParam(description = "Số điện thoại của khách hàng")
//            String customerPhone,
//            @ToolParam(description = "Tên của khách hàng")
//            String customerName,
//            @ToolParam(description = "Địa chỉ của khách hàng")
//            String address,
//            @ToolParam(description = "Tên sản phẩm và số lượng")
//            int Items) {
//        if(orderRepository.findAll().stream()
//                .filter(order -> order.getCustomer().getPhone().equalsIgnoreCase(customerPhone)).isParallel()) {
//
//        }
//
//    }

}

