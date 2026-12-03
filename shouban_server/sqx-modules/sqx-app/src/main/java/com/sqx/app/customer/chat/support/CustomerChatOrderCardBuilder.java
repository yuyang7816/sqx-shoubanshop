package com.sqx.app.customer.chat.support;

import com.alibaba.fastjson2.JSONObject;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyInfoBo;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryApplyVo;
import com.sqx.app.cabinet.delivery.service.DeliveryService;
import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.vo.MallOrderVo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundInfoBo;
import com.sqx.app.mall.order.refund.domain.vo.MallRefundVo;
import com.sqx.app.mall.order.service.MallOrderService;
import com.sqx.app.mall.order.refund.service.MallRefundService;
import com.sqx.common.core.exception.BizException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Component
public class CustomerChatOrderCardBuilder {

    @Resource
    private MallOrderService mallOrderService;
    @Resource
    private DeliveryService deliveryService;
    @Resource
    private MallRefundService mallRefundService;

    public OrderCardPayload build(Long userId, int msgType, Long refId) {
        if (refId == null) {
            throw new BizException("订单ID不能为空");
        }
        if (msgType == CustomerChatMsgType.MALL_ORDER) {
            return buildMallOrder(userId, refId);
        }
        if (msgType == CustomerChatMsgType.DELIVERY) {
            return buildDelivery(userId, refId);
        }
        if (msgType == CustomerChatMsgType.REFUND) {
            return buildRefund(userId, refId);
        }
        throw new BizException("不支持的消息类型");
    }

    private OrderCardPayload buildMallOrder(Long userId, Long refId) {
        MallOrderIdBo bo = new MallOrderIdBo();
        bo.setId(refId);
        MallOrderVo order = mallOrderService.info(userId, bo);
        JSONObject extra = new JSONObject();
        extra.put("cardType", "mall_order");
        extra.put("refId", order.getId());
        extra.put("orderNo", order.getOrderNo());
        extra.put("title", order.getGoodsName());
        extra.put("image", order.getGoodsImage());
        extra.put("amount", formatAmount(order.getPayAmount()));
        extra.put("statusText", resolveMallStatus(order.getStatus()));
        extra.put("createTime", order.getCreateTime());
        extra.put("adminPath", "/business/mall-order");
        extra.put("adminQuery", new JSONObject()
                .fluentPut("detail", "1")
                .fluentPut("id", order.getId())
                .fluentPut("orderNo", order.getOrderNo()));
        String content = String.format("[商城订单] %s · %s", order.getOrderNo(), order.getGoodsName());
        return new OrderCardPayload(content, extra.toJSONString());
    }

    private OrderCardPayload buildDelivery(Long userId, Long refId) {
        DeliveryApplyInfoBo bo = new DeliveryApplyInfoBo();
        bo.setId(refId);
        DeliveryApplyVo apply = deliveryService.info(userId, bo);
        JSONObject extra = new JSONObject();
        extra.put("cardType", "delivery");
        extra.put("refId", apply.getId());
        extra.put("orderNo", apply.getApplyNo());
        extra.put("title", apply.getItemNamesText());
        extra.put("image", apply.getCoverImageUrl());
        extra.put("amount", formatAmount(apply.getCashPayAmount()));
        extra.put("statusText", apply.getStatusText());
        extra.put("createTime", apply.getCreateTime());
        extra.put("adminPath", "/business/cabinet-delivery");
        extra.put("adminQuery", new JSONObject()
                .fluentPut("detail", "1")
                .fluentPut("id", apply.getId())
                .fluentPut("applyNo", apply.getApplyNo()));
        String content = String.format("[发货订单] %s · %s件赏品", apply.getApplyNo(),
                apply.getItemCount() == null ? 0 : apply.getItemCount());
        return new OrderCardPayload(content, extra.toJSONString());
    }

    private OrderCardPayload buildRefund(Long userId, Long refId) {
        MallRefundInfoBo bo = new MallRefundInfoBo();
        bo.setId(refId);
        MallRefundVo refund = mallRefundService.info(userId, bo);
        JSONObject extra = new JSONObject();
        extra.put("cardType", "refund");
        extra.put("refId", refund.getId());
        extra.put("orderNo", refund.getRefundNo());
        extra.put("title", refund.getGoodsName());
        extra.put("image", refund.getGoodsImage());
        extra.put("amount", formatAmount(refund.getRefundAmount()));
        extra.put("statusText", refund.getStatusText());
        extra.put("createTime", refund.getCreateTime());
        extra.put("adminPath", "/business/mall-refund");
        extra.put("adminQuery", new JSONObject()
                .fluentPut("detail", "1")
                .fluentPut("id", refund.getId())
                .fluentPut("refundNo", refund.getRefundNo()));
        String content = String.format("[售后订单] %s · %s", refund.getRefundNo(), refund.getGoodsName());
        return new OrderCardPayload(content, extra.toJSONString());
    }

    private String resolveMallStatus(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0: return "待支付";
            case 1: return "待发货";
            case 2: return "已发货";
            case 3: return "已完成";
            case 4: return "已取消";
            case 5: return "售后中";
            case 6: return "已退款";
            default: return "未知";
        }
    }

    private String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return amount.stripTrailingZeros().toPlainString();
    }

    public static class OrderCardPayload {
        private final String content;
        private final String extraData;

        public OrderCardPayload(String content, String extraData) {
            this.content = content;
            this.extraData = extraData;
        }

        public String getContent() {
            return content;
        }

        public String getExtraData() {
            return extraData;
        }
    }
}
