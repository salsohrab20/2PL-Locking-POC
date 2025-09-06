package org.poc.plspringbootdemo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ConcurrentBookingIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String BOOKING_URL_TEMPLATE = "/api/seats/1/book?owner=%s";

    @BeforeEach
    void resetSeat() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));

        jdbcTemplate.update("INSERT INTO seats (id, seat_number, booked, owner) " +
                "VALUES (1, 'A1', false, NULL) ON CONFLICT (id) DO UPDATE SET booked = FALSE, owner = NULL");
    }

    @Test
    void whenTenConcurrentRequests_thenExactlyOneSucceeds() throws Exception {
        int concurrentRequests = 10;
        ExecutorService executor = Executors.newFixedThreadPool(concurrentRequests);

        CountDownLatch readyLatch = new CountDownLatch(concurrentRequests);
        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<ResponseEntity<String>>> futures = new ArrayList<>();

        IntStream.rangeClosed(1, concurrentRequests).forEach(i -> {
            final String owner = "User" + i;
            Callable<ResponseEntity<String>> task = () -> {
                readyLatch.countDown();
                startLatch.await();

                String url = String.format(BOOKING_URL_TEMPLATE, owner);
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Void> req = new HttpEntity<>(headers);
                return restTemplate.postForEntity(url, req, String.class);
            };
            futures.add(executor.submit(task));
        });

        boolean allReady = readyLatch.await(2, TimeUnit.SECONDS);
        if (!allReady) {
            executor.shutdownNow();
            throw new IllegalStateException("Workers did not become ready in time");
        }
        startLatch.countDown();

        List<ResponseEntity<String>> responses = new ArrayList<>();
        for (Future<ResponseEntity<String>> f : futures) {
            try {
                responses.add(f.get(10, TimeUnit.SECONDS));
            } catch (ExecutionException ee) {
                responses.add(new ResponseEntity<>(ee.getCause().toString(), HttpStatus.INTERNAL_SERVER_ERROR));
            }
        }

        executor.shutdown();

        long successCount = responses.stream()
                .filter(r -> r != null && r.getStatusCode() == HttpStatus.OK)
                .count();
        long conflictCount = responses.stream()
                .filter(r -> r != null && r.getStatusCode() == HttpStatus.CONFLICT)
                .count();
        long otherCount = responses.size() - successCount - conflictCount;

        assertEquals(1, successCount, "Exactly one request should have succeeded (200). Responses: " + responses);
        assertEquals(concurrentRequests - 1, conflictCount, "Remaining requests should be 409 Conflict. Responses: " + responses);
        assertEquals(0, otherCount, "There should be no other response codes. Responses: " + responses);
    }
}

