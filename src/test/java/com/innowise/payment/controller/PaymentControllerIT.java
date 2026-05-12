package com.innowise.payment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.innowise.payment.dto.CreatePaymentRequest;
import com.innowise.payment.kafka.dto.CreatePaymentEvent;
import com.innowise.payment.security.JwtProvider;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Import({
        PaymentControllerIT.KafkaTestConsumerConfig.class,
        PaymentControllerIT.TestKafkaListener.class
})
@Testcontainers
class PaymentControllerIT {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:6.0");

    @Container
    static KafkaContainer kafka =
            new KafkaContainer(
                    DockerImageName.parse("apache/kafka:3.7.0")
            );

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("randomorg.url", () -> "http://localhost:9561/random");
    }

    @MockitoBean
    private JwtProvider jwtProvider;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static volatile CreatePaymentEvent receivedEvent;

    private static WireMockServer wireMockServer;

    @BeforeAll
    static void setupWireMock() {
        wireMockServer = new WireMockServer(9561);
        wireMockServer.start();
        WireMock.configureFor("localhost", 9561);
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @BeforeEach
    void reset() {
        receivedEvent = null;
    }

    @TestConfiguration
    static class KafkaTestConsumerConfig {

        @Bean
        public ConsumerFactory<String, CreatePaymentEvent> consumerFactory() {

            JsonDeserializer<CreatePaymentEvent> deserializer =
                    new JsonDeserializer<>(CreatePaymentEvent.class);

            deserializer.addTrustedPackages("*");

            return new DefaultKafkaConsumerFactory<>(
                    Map.of(
                            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                            kafka.getBootstrapServers(),

                            ConsumerConfig.GROUP_ID_CONFIG,
                            "test-group",

                            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                            "earliest"
                    ),
                    new StringDeserializer(),
                    deserializer
            );
        }

        @Bean
        public ConcurrentKafkaListenerContainerFactory<String, CreatePaymentEvent>
        kafkaListenerContainerFactory() {

            ConcurrentKafkaListenerContainerFactory<String, CreatePaymentEvent> factory =
                    new ConcurrentKafkaListenerContainerFactory<>();

            factory.setConsumerFactory(consumerFactory());

            return factory;
        }
    }

    static class TestKafkaListener {

        @KafkaListener(
                topics = "create-payment",
                groupId = "test-group",
                containerFactory = "kafkaListenerContainerFactory"
        )
        public void listen(CreatePaymentEvent event) {
            receivedEvent = event;
        }
    }

    @Test
    void shouldCreatePayment_successFlow() throws Exception {
        String token = "test-jwt-token";

        when(jwtProvider.validateToken(anyString())).thenReturn(true);
        when(jwtProvider.getUserIdFromToken(anyString())).thenReturn(10L);
        when(jwtProvider.getRoleFromToken(anyString())).thenReturn("USER");

        stubFor(get(urlEqualTo("/random"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("2")));

        CreatePaymentRequest request = new CreatePaymentRequest();
        request.setUserId(10L);
        request.setOrderId(1L);
        request.setPaymentAmount(new BigDecimal("100.00"));

        mockMvc.perform(post("/payments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        await().untilAsserted(() -> {
            assertNotNull(receivedEvent);
            assertEquals(10L, receivedEvent.getUserId());
            assertEquals(1L, receivedEvent.getOrderId());
        });
    }
}
