package ru.mts.media.platform.umc.api.gql.event;

import com.netflix.graphql.dgs.DgsQueryExecutor;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.intellij.lang.annotations.Language;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ru.mts.media.platform.umc.Application;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
public class EventLoadTest {
    @Autowired
    DgsQueryExecutor dgsQueryExecutor;

    @Test
    void createEventMutation_loadTest() throws InterruptedException {

        int threads = 10;
        int requestsPerThread = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads * requestsPerThread);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger failureCount = new AtomicInteger();

        @Language("GraphQL") String mutation = """
                mutation CreateEvent($input: SaveEventInput!) {
                  saveEvent(input: $input) { id name startTime endTime venueId }
                }
            """;

        for (int t = 0; t < threads; t++) {
            for (int i = 0; i < requestsPerThread; i++) {
                int idx = t * requestsPerThread + i;
                executor.submit(() -> {
                    try {
                        var now = LocalDateTime.now();
                        var input = new HashMap<String, Object>();
                        input.put("venueId", 2);
                        input.put("name", "LoadTest Event " + idx);
                        input.put("startTime", now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                        input.put("endTime", now.plusHours(2).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

                        var result = dgsQueryExecutor.executeAndExtractJsonPath(
                                mutation,
                                "data.saveEvent",
                                Map.of("input", input)
                        );

                        assertThat(result)
                                .asInstanceOf(InstanceOfAssertFactories.MAP)
                                .containsOnlyKeys("id", "name", "startTime", "endTime", "venueId")
                                .hasFieldOrPropertyWithValue("venueId", 2)
                                .hasFieldOrProperty("id")
                                .hasFieldOrPropertyWithValue("name", "LoadTest Event " + idx);
                        successCount.incrementAndGet();
                    } catch (Exception e) {
                        failureCount.incrementAndGet();
                        System.err.println("Request failed: " + e.getMessage());
                    } finally {
                        latch.countDown();
                    }
                });
            }
        }

        assertThat(latch.await(60, TimeUnit.SECONDS)).isTrue();

        executor.shutdown();
        assertThat(executor.awaitTermination(5, TimeUnit.SECONDS))
                .withFailMessage("Executor didn't terminate in time")
                .isTrue();

        assertThat(failureCount.get())
                .withFailMessage("Failed requests: %d", failureCount.get())
                .isEqualTo(0);

        assertThat(successCount.get())
                .withFailMessage("Expected %d successful requests, got %d",
                        threads * requestsPerThread, successCount.get())
                .isEqualTo(threads * requestsPerThread);

        System.out.printf("Load test completed: %d success, %d failures%n",
                successCount.get(), failureCount.get());

    }
}
