package com.nova.anonymousplanet.order.interfaces.rest.order;

import com.nova.anonymousplanet.core.response.ApiResponse;
import com.nova.anonymousplanet.order.application.order.OrderCommandService;
import com.nova.anonymousplanet.order.application.order.OrderQueryService;
import com.nova.anonymousplanet.order.interfaces.rest.order.dto.OrderCreateRequestDto;
import com.nova.anonymousplanet.order.interfaces.rest.order.dto.OrderResponseDto;
import com.nova.anonymousplanet.security.authentication.AuthMember;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 모든 API는 로그인한 회원 본인 기준으로 동작한다.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderCommandService orderCommandService;
    private final OrderQueryService orderQueryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderResponseDto> createOrder(@AuthenticationPrincipal AuthMember member,
                                                     @Valid @RequestBody OrderCreateRequestDto request) {
        return ApiResponse.ok(orderCommandService.create(member.memberUuid(), request));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponseDto> getOrder(@AuthenticationPrincipal AuthMember member, @PathVariable Long id) {
        return ApiResponse.ok(orderQueryService.getMyOrder(member.memberUuid(), id));
    }

    @GetMapping
    public ApiResponse<List<OrderResponseDto>> getMyOrders(@AuthenticationPrincipal AuthMember member) {
        return ApiResponse.ok(orderQueryService.getMyOrders(member.memberUuid()));
    }
}
