package com.nova.anonymousplanet.order.domain.order;

import com.nova.anonymousplanet.core.code.BaseCode;
import com.nova.anonymousplanet.persistence.converter.AbstractCodeConverter;
import jakarta.persistence.Converter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderStatusCode implements BaseCode {

    CREATED("O01", "주문 생성"),
    PAID("O02", "결제 완료"),
    CANCELLED("O03", "주문 취소");

    private final String code;
    private final String description;

    @Converter(autoApply = true)
    public static class OrderStatusCodeConverter extends AbstractCodeConverter<OrderStatusCode> {
        public OrderStatusCodeConverter() {
            super(OrderStatusCode.class);
        }
    }
}
