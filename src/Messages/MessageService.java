package Messages;
import java.util.ArrayList;
import java.util.List;

public class MessageService {

    private final List<Message> messages = new ArrayList<>();
    public static final String TREASURER_INBOX = "TREASURER";
    public static final String ADMIN_INBOX = "ADMIN";
    private int nextMessageId = 1;


    public void sendMessages(String senderEmail, String receiverEmail, MessageType messageType, String content){
        Message message = new Message(nextMessageId++, senderEmail, receiverEmail, messageType, content, java.time.LocalDateTime.now());
        messages.add(message);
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

    public void markAsRead(int messageId){
        for (Message message : messages){
            if (message.getMessageId() == messageId){
                message.setRead(true);
                return;
            }
        }
    }

}
