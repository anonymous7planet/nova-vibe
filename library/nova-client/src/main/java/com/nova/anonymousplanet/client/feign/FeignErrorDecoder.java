package com.nova.anonymousplanet.client.feign;

import com.nova.anonymousplanet.core.exception.BaseException;
import com.nova.anonymousplanet.core.exception.CommonErrorCode;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

/**
 * 다른 서비스의 오류 응답을 BaseException으로 변환한다.
 * 404 → RESOURCE_NOT_FOUND, 4xx → INVALID_INPUT, 그 외 → EXTERNAL_SERVICE_ERROR
 */
@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        log.warn("[Feign] {} 호출 실패 - status={}", methodKey, status);
        if (status == 404) {
            return new BaseException(CommonErrorCode.RESOURCE_NOT_FOUND);
        }
        if (status >= 400 && status < 500) {
            return new BaseException(CommonErrorCode.INVALID_INPUT,
                    "외부 서비스 요청이 거부되었습니다. (status=%d)".formatted(status));
        }
        return new BaseException(CommonErrorCode.EXTERNAL_SERVICE_ERROR);
    }
}
