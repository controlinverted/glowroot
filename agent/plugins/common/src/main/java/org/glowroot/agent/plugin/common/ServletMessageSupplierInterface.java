package org.glowroot.agent.plugin.common;

import java.util.Map;

public interface ServletMessageSupplierInterface {
    boolean isRequestParametersCaptured();
    void setCaptureRequestParameters(Map<String, Object> requestParameters);
}
