package com.korpark;

import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:concurrency;DB_CLOSE_DELAY=-1"})
class ConcurrencyTest {
    @Autowired ParkingService service;
    @Test void concurrentDuplicateEntriesReserveOnlyOneSpace() throws Exception {
        ExecutorService executor=Executors.newFixedThreadPool(2);
        CountDownLatch ready=new CountDownLatch(2),start=new CountDownLatch(1);
        Callable<Boolean> attempt=()->{ready.countDown();start.await();try{service.enter("99하9999","normal");return true;}catch(IllegalArgumentException expected){return false;}};
        try {
            Future<Boolean> a=executor.submit(attempt),b=executor.submit(attempt);
            assertTrue(ready.await(5,TimeUnit.SECONDS));start.countDown();
            assertNotEquals(a.get(10,TimeUnit.SECONDS),b.get(10,TimeUnit.SECONDS));
            assertEquals(1,service.activeVisits().stream().filter(v->v.plate().equals("99하9999")).count());
        } finally {start.countDown();executor.shutdownNow();}
    }
}
