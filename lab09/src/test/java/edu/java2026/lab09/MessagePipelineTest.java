package edu.java2026.lab09;

import java.util.ArrayList;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class MessagePipelineTest {
    @Test void mainConsumerReceivesExactlyOneHundredTranslatedMessages() throws Exception {
        var messages = new ArrayList<String>();
        Thread caller = Thread.currentThread();
        MessagePipeline.run(100, message -> { assertSame(caller, Thread.currentThread()); messages.add(message); });
        assertEquals(100, messages.size());
        assertTrue(messages.stream().allMatch(s -> s.matches("Потік № [67] переклав повідомлення \\[Потік № [1-5] згенерував повідомлення [1-9][0-9]*\\]")));
        var payloads = messages.stream().map(s -> s.substring(s.indexOf('['))).toList();
        assertEquals(100, new HashSet<>(payloads).size());
    }
    @Test void workersAreDaemonThreadsAndAreStoppedOnExit() throws Exception {
        MessagePipeline.run(1, message -> {
            var workers = Thread.getAllStackTraces().keySet().stream()
                    .filter(t -> t.getName().matches("(producer|translator)-[1-7]")).toList();
            assertEquals(7, workers.size()); assertTrue(workers.stream().allMatch(Thread::isDaemon));
        });
        assertTrue(Thread.getAllStackTraces().keySet().stream().noneMatch(t -> t.getName().matches("(producer|translator)-[1-7]")));
    }
    @Test void rejectsInvalidMessageCount() { assertThrows(IllegalArgumentException.class, () -> MessagePipeline.run(0, s -> {})); }
}
