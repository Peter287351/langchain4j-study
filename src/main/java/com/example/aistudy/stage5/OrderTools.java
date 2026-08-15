package com.example.aistudy.stage5;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component("orderTools")
public class OrderTools {

    private static final Map<String, String> ORDERS = Map.of(
            "12345", "已发货，预计明天送达",
            "23456", "仓库处理中，预计今天发货",
            "34567", "已完成签收");

    @Tool("查询指定订单的当前状态；如果订单不存在，返回“未找到订单”")
    public String getOrderStatus(@P("订单号，例如 12345") String orderId) {
        return ORDERS.getOrDefault(orderId, "未找到订单");
    }
}
