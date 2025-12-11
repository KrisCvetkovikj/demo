package com.proxiad.demo.gatling;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.core.CoreDsl.atOnceUsers;
import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.nothingFor;
import static io.gatling.javaapi.core.CoreDsl.rampUsers;
import static io.gatling.javaapi.core.CoreDsl.rampUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class LoadTest extends Simulation {

    HttpProtocolBuilder httpProtocol = http.baseUrl("http://localhost:8181")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .shareConnections()
            .maxConnectionsPerHost(100);

    List<Long> customerIds = LongStream.rangeClosed(1, 10).boxed().toList();
    List<Long> productIds = LongStream.rangeClosed(1, 10).boxed().toList();
    List<Integer> quantities = IntStream.rangeClosed(1, 10).boxed().toList();

    ChainBuilder createOrder = exec(http("Create Order")
            .post("/api/orders")
            .body(StringBody(session -> {
                // Java lambda ensures fresh random values per request
                long customerId = customerIds.get(ThreadLocalRandom.current().nextInt(customerIds.size()));
                long productId = productIds.get(ThreadLocalRandom.current().nextInt(productIds.size()));
                int quantity = quantities.get(ThreadLocalRandom.current().nextInt(quantities.size()));

                String body = """
                        {
                          "customer_id": %d,
                          "items": [
                            {
                              "product_id": %d,
                              "quantity": %d
                            }
                          ]
                        }
                        """;
                body = body.replaceFirst("%d", String.valueOf(customerId));
                body = body.replaceFirst("%d", String.valueOf(productId));
                body = body.replaceFirst("%d", String.valueOf(quantity));
                return body;
            }))
            .check(
                    status().is(200),
                    jsonPath("$.order_id").exists(),
                    jsonPath("$.order_id").ofLong().saveAs("orderId")
            ));

    ScenarioBuilder orderScenario = scenario("Order Processing").exec(createOrder);

    {
        setUp(orderScenario.injectOpen(
                nothingFor(Duration.ofSeconds(10)),
                rampUsersPerSec(250).to(1000).during(Duration.ofSeconds(180)),
                constantUsersPerSec(500).during(200)
        ).protocols(httpProtocol))
                .assertions(
                        global().responseTime().max().lt(250),  // Max 1s response time
                        global().successfulRequests().percent().gt(99.5)  // 99.5% success
                );
    }
}