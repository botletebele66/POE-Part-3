package PROG_Part_2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import java.io.File;
import java.util.List;
import org.junit.Test;

public class MessageStorageTest {
    private MessageStorage storage;
    private static final String TEST_FILE = "test_messages.json";

    @BeforeEach
    public void setUp() {
        // Use a test file instead of the production one
        storage = new MessageStorage() {
            @Override
            protected String getStorageFileName() {
                return TEST_FILE;
            }
        };
        
        // Clean up test file before each test
        new File(TEST_FILE).delete();
    }

    @Test
    public void testAddAndGetMessages() {
        Message message = new Message(1, "Recipient", "Test message");
        storage.addMessage(message);
        
        List<Message> messages = storage.getMessages();
        assertEquals(1, messages.size());
        assertEquals(message.getContent(), messages.get(0).getContent());
    }

    @Test
    public void testSaveAndLoadMessages() {
        Message message1 = new Message(1, "Recipient1", "Message 1");
        Message message2 = new Message(2, "Recipient2", "Message 2");
        
        storage.addMessage(message1);
        storage.addMessage(message2);
        assertTrue(storage.saveMessages());
        
        // Create new storage to test loading
        MessageStorage newStorage = new MessageStorage() {
            @Override
            protected String getStorageFileName() {
                return TEST_FILE;
            }
        };
        
        assertTrue(newStorage.loadMessages());
        List<Message> loadedMessages = newStorage.getMessages();
        assertEquals(2, loadedMessages.size());
        assertEquals(message1.getContent(), loadedMessages.get(0).getContent());
        assertEquals(message2.getContent(), loadedMessages.get(1).getContent());
    }

    @Test
    public void testGetNextMessageNumber() {
        assertEquals(1, storage.getNextMessageNumber());
        
        storage.addMessage(new Message(1, "Recipient", "Message"));
        assertEquals(2, storage.getNextMessageNumber());
        
        storage.addMessage(new Message(5, "Recipient", "Message"));
        assertEquals(6, storage.getNextMessageNumber());
    }
}