package org.glowroot.agent.plugin.servlet;

import org.glowroot.agent.plugin.api.ThreadContext;
import org.glowroot.agent.plugin.common.ServletMessageSupplierInterface;
import org.glowroot.agent.plugin.servlet.bclglowrootbcl.RequestClassMeta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.HashMap;

import static org.mockito.Mockito.*;

public class RequestParameterAspectTest {

    @Mock
    private ThreadContext mockThreadContext;

    @Mock
    private RequestClassMeta mockRequestClassMeta;

    @Mock
    private HttpServletRequest mockHttpServletRequest;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testOnReturnWithJavaxServletMessageSupplier() {
        // Arrange
        org.glowroot.agent.plugin.servlet.bclglowrootbcl.ServletMessageSupplier javaxServletMessageSupplier =
                new org.glowroot.agent.plugin.servlet.bclglowrootbcl.ServletMessageSupplier(
                        "GET", "", "/test", null, "/test", null, Collections.emptyMap(), null, Collections.emptyMap()
                );
        when(mockThreadContext.getServletRequestInfo()).thenReturn(javaxServletMessageSupplier);
        when(mockHttpServletRequest.getParameterMap()).thenReturn(new HashMap<String, String[]>());

        // Act
        RequestParameterAspect.GetParameterAdvice.onReturn(mockThreadContext, mockHttpServletRequest, mockRequestClassMeta);

        // Assert
        // Downcasting to the concrete type to verify specific interactions if needed,
        // but for this test, verifying via interface methods called on the spy (if used) or direct instance would be typical.
        // For direct instance, we'd check side effects or use verify on mocks it interacts with.
        // Since setCaptureRequestParameters is the key method, we ensure it's called.
        // This test primarily ensures no ClassCastException occurs and basic interaction proceeds.
        // To directly verify calls on javaxServletMessageSupplier, it would need to be a spy or have its collaborators mocked.
        // However, the core test is that onReturn doesn't throw ClassCastException and tries to capture params.
        verify(mockHttpServletRequest).getParameterMap();
        // We can't directly verify calls on the real instance unless it's a spy.
        // The successful call to getParameterMap implies isRequestParametersCaptured was false.
    }

    @Test
    public void testOnReturnWithJakartaServletMessageSupplier() {
        // Arrange
        org.glowroot.agent.plugin.jakartaservlet.bclglowrootbcl.ServletMessageSupplier jakartaServletMessageSupplier =
                new org.glowroot.agent.plugin.jakartaservlet.bclglowrootbcl.ServletMessageSupplier(
                        "GET", "", "/test", null, "/test", null, Collections.emptyMap(), null, Collections.emptyMap()
                );
        when(mockThreadContext.getServletRequestInfo()).thenReturn(jakartaServletMessageSupplier);

        // Cast to the interface for the call
        ServletMessageSupplierInterface interfaceMessageSupplier = jakartaServletMessageSupplier;

        // Mocking getParameterMap on the HttpServletRequest (javax)
        // This part of the test setup might seem a bit contradictory (Jakarta supplier with Javax request)
        // but RequestParameterAspect is in javax.servlet context. The key is that it uses ServletMessageSupplierInterface.
        when(mockHttpServletRequest.getParameterMap()).thenReturn(new HashMap<String, String[]>());


        // Act
        RequestParameterAspect.GetParameterAdvice.onReturn(mockThreadContext, mockHttpServletRequest, mockRequestClassMeta);

        // Assert
        verify(mockHttpServletRequest).getParameterMap();
        // Similar to the javax test, direct verification on jakartaServletMessageSupplier would require a spy.
        // The main point is that the interface allows the call to proceed without ClassCastException.
    }

    @Test
    public void testOnReturnWhenParametersAlreadyCaptured() {
        // Arrange
        org.glowroot.agent.plugin.servlet.bclglowrootbcl.ServletMessageSupplier javaxServletMessageSupplierSpy =
                spy(new org.glowroot.agent.plugin.servlet.bclglowrootbcl.ServletMessageSupplier(
                        "GET", "", "/test", null, "/test", null, Collections.emptyMap(), null, Collections.emptyMap()
                ));
        when(mockThreadContext.getServletRequestInfo()).thenReturn(javaxServletMessageSupplierSpy);
        // Simulate parameters already captured
        when(javaxServletMessageSupplierSpy.isRequestParametersCaptured()).thenReturn(true);

        // Act
        RequestParameterAspect.GetParameterAdvice.onReturn(mockThreadContext, mockHttpServletRequest, mockRequestClassMeta);

        // Assert
        verify(javaxServletMessageSupplierSpy).isRequestParametersCaptured();
        verify(mockHttpServletRequest, never()).getParameterMap();
        verify(javaxServletMessageSupplierSpy, never()).setCaptureRequestParameters(any());
    }
}
