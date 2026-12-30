package mss.kanban.common.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;

public class InternalServiceInterceptor implements RequestInterceptor {

    private final String internalServiceKey;

    public InternalServiceInterceptor(String internalServiceKey) {
        this.internalServiceKey = internalServiceKey;
    }

    @Override
    public void apply(RequestTemplate template) {
        template.header("X-Internal-Service-Key", internalServiceKey);
    }
}
