package Messages;
import java.util.ArrayList;
import java.util.List;
import CSV.FileHandler;
import java.io.IOException;

public class MessageService {

    private final List<Message> messages = new ArrayList<>();
    private final FileHandler fileHandler;
    private final String filePath = "src/CSV/Messages.CSV";
    public static final String TREASURER_INBOX = "TREASURER";
    public static final String ADMIN_INBOX = "ADMIN";
    private int nextMessageId = 1;

    public MessageService(FileHandler fileHandler) throws IOException {
        this.fileHandler = fileHandler;
        messages.addAll(fileHandler.loadMessages(filePath));

        for (Message message : messages){
            if (message.getMessageId() >= nextMessageId){
                nextMessageId = message.getMessageId() + 1;
            }
        }

    }

    public void sendMessages(String senderEmail, String receiverEmail, MessageType messageType, String content){
        Message message = new Message(nextMessageId++, senderEmail, receiverEmail, messageType, content, java.time.LocalDateTime.now());
        messages.add(message);

        try {
            fileHandler.saveMessages(messages, filePath);
        } catch (IOException e){
            throw new RuntimeException("Could not save messages", e);
        }
    }

    public List<Message> getMessagesForUser(String email){
        List<Message> userMessages = new ArrayList<>();

        for (Message message : messages){
            if (message.getReceiverEmail().equalsIgnoreCase(email)){
                userMessages.add(message);
            }
        }
        return userMessages;
    }

    public void markAsRead(int messageId) {
        for (Message message : messages) {
            if (message.getMessageId() == messageId && !message.isRead()) {
                message.setRead(true);

                try {
                    fileHandler.saveMessages(messages, filePath);
                } catch (IOException e) {
                    throw new RuntimeException("Could not save messages", e);
                }

                return;
            }
        }
    }

    public void saveMessages() throws IOException {
        fileHandler.saveMessages(messages, filePath);
    }

}
