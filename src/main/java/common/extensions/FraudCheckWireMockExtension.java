package common.extensions;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import common.annotations.fraud.FraudCheckMock;
import common.annotations.fraud.FraudCheckResponseMock;
import common.annotations.fraud.FraudCheckSettingsMock;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.apache.http.HttpHeaders.CONTENT_TYPE;

public class FraudCheckWireMockExtension
    implements BeforeEachCallback, AfterEachCallback, ParameterResolver {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private WireMockServer wireMockServer;

    @Override
    public boolean supportsParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext) {

        return parameterContext.getParameter().getType() == FraudCheckResponseMock.class;
    }

    @Override
    public Object resolveParameter(
        ParameterContext parameterContext,
        ExtensionContext extensionContext) {

        return getMockConfig(extensionContext).response();
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        FraudCheckMock mockConfig = getMockConfig(context);

        setupWireMock(mockConfig.settings(), mockConfig.response());
    }

    @Override
    public void afterEach(ExtensionContext context) {
        if (wireMockServer != null) {
            wireMockServer.stop();
            wireMockServer = null;
        }
    }

    private FraudCheckMock getMockConfig(ExtensionContext context) {
        return context.getTestMethod()
                      .map(method -> method.getAnnotation(FraudCheckMock.class))
                      .orElseGet(() -> context.getTestClass()
                                              .map(clazz -> clazz.getAnnotation(FraudCheckMock.class))
                                              .orElseThrow(() -> new IllegalStateException(
                                                  "@FraudCheckMock not found")));
    }

    private void setupWireMock(FraudCheckSettingsMock settings, FraudCheckResponseMock response) {

        wireMockServer = new WireMockServer(
            WireMockConfiguration.wireMockConfig()
                                 .port(settings.port()));

        wireMockServer.start();

        String responseBody = createResponseBody(response);

        wireMockServer.stubFor(post(urlPathMatching(settings.endpoint()))
                                   .willReturn(aResponse()
                                                   .withStatus(settings.httpStatus())
                                                   .withHeader(CONTENT_TYPE, ContentType.JSON.toString())
                                                   .withBody(responseBody)));
    }

    private String createResponseBody(FraudCheckResponseMock config) {
        Map<String, Object> response = new LinkedHashMap<>();

        for (Method method : config.annotationType().getDeclaredMethods()) {
            try {
                response.put(method.getName(), method.invoke(config));
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(
                    "Failed to read FraudCheckResponseMock", e);
            }
        }

        try {
            return OBJECT_MAPPER.writeValueAsString(response);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                "Failed to create Fraud Check response", e);
        }
    }
}
