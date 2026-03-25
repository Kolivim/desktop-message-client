package desktop.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageUiDto {

    /** Кому предназначено сообщение */
    private String userName;

    private MessageDto messageDto;

    private String author;

    private boolean isUserAuthor;


    public MessageUiDto(String userName, MessageDto messageDto, String author) {
        this.userName = userName;
        this.messageDto = messageDto;
        this.author = author;
        setUserAuthor(userName);
    }


    private boolean setUserAuthor(String userName){
        if(author != null && userName != null) isUserAuthor = userName.equals(author);
        return isUserAuthor;
    }

}
