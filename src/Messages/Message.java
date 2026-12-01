package Messages;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Message {

    private final int messageId;
    private final String senderEmail;
    private final String receiverEmail;
    private final MessageType messageType;
    private final String content;
    private final LocalDateTime createdAt;
    private boolean read;

    public Message(int messageId, String senderEmail, String receiverEmail, MessageType messageType, String content, LocalDateTime createdAt){
        this.messageId = messageId;
        this.senderEmail = senderEmail;
        this.receiverEmail = receiverEmail;
        this.messageType = messageType;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.read = false;
    }

    public int getMessageId(){
        return messageId;
    }

    public String getSenderEmail(){
        return senderEmail;
    }

    public String getReceiverEmail(){
        return receiverEmail;
    }

    public MessageType getMessageType(){
        return messageType;
    }

    public String getContent(){
        return content;
    }

    public LocalDateTime getCreatedAt(){
        return createdAt;
    }

    public boolean isRead(){
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

}
