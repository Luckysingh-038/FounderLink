package com.founderlink.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.founderlink.messaging.dto.MessageRequest;
import com.founderlink.messaging.dto.MessageResponse;
import com.founderlink.messaging.entity.Message;
import com.founderlink.messaging.exception.InvalidInputException;
import com.founderlink.messaging.repository.MessageRepository;
import com.founderlink.messaging.service.MessageService;

@ExtendWith(MockitoExtension.class)
public class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private MessageService messageService;

    private MessageRequest request;
    private Message message;

    @BeforeEach
    public void setUp() {

        // Setup request
        request = new MessageRequest();
        request.setSenderId(1L);
        request.setReceiverId(2L);
        request.setContent("Hello! Interested in your startup");

        // Setup message entity
        message = new Message();
        message.setId(1L);
        message.setSenderId(1L);
        message.setReceiverId(2L);
        message.setContent("Hello! Interested in your startup");
        message.setCreatedAt(LocalDateTime.now());
    }

    // ─── SEND MESSAGE TESTS ───

    @Test
    public void testSendMessage_Success() {
        when(messageRepository.save(any(Message.class)))
            .thenReturn(message);

        MessageResponse response =
            messageService.sendMessage(request);

        assertNotNull(response);
        assertEquals(1L, response.getSenderId());
        assertEquals(2L, response.getReceiverId());
        assertEquals("Hello! Interested in your startup",
            response.getContent());
        verify(messageRepository, times(1))
            .save(any(Message.class));
    }

    @Test
    public void testSendMessage_NullSenderId() {
        request.setSenderId(null);

        assertThrows(InvalidInputException.class, () -> {
            messageService.sendMessage(request);
        });
    }

    @Test
    public void testSendMessage_NullReceiverId() {
        request.setReceiverId(null);

        assertThrows(InvalidInputException.class, () -> {
            messageService.sendMessage(request);
        });
    }

    @Test
    public void testSendMessage_EmptyContent() {
        request.setContent("");

        assertThrows(InvalidInputException.class, () -> {
            messageService.sendMessage(request);
        });
    }

    @Test
    public void testSendMessage_SameSenderReceiver() {
        request.setReceiverId(1L);

        assertThrows(InvalidInputException.class, () -> {
            messageService.sendMessage(request);
        });
    }

    // ─── GET MESSAGES TESTS ───

    @Test
    public void testGetSentMessages_Success() {
        when(messageRepository.findBySenderId(anyLong()))
            .thenReturn(Arrays.asList(message));

        List<MessageResponse> responses =
            messageService.getSentMessages(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getSenderId());
    }

    @Test
    public void testGetSentMessages_EmptyList() {
        when(messageRepository.findBySenderId(anyLong()))
            .thenReturn(Arrays.asList());

        List<MessageResponse> responses =
            messageService.getSentMessages(999L);

        assertNotNull(responses);
        assertEquals(0, responses.size());
    }

    @Test
    public void testGetReceivedMessages_Success() {
        when(messageRepository.findByReceiverId(anyLong()))
            .thenReturn(Arrays.asList(message));

        List<MessageResponse> responses =
            messageService.getReceivedMessages(2L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(2L, responses.get(0).getReceiverId());
    }

    @Test
    public void testGetAllMessages_Success() {
        when(messageRepository.findAll())
            .thenReturn(Arrays.asList(message));

        List<MessageResponse> responses =
            messageService.getAllMessages();

        assertNotNull(responses);
        assertEquals(1, responses.size());
    }

    @Test
    public void testGetConversation_Success() {
        when(messageRepository.findBySenderIdAndReceiverId(1L, 2L))
            .thenReturn(Arrays.asList(message));
        when(messageRepository.findBySenderIdAndReceiverId(2L, 1L))
            .thenReturn(Arrays.asList());

        List<MessageResponse> responses =
            messageService.getConversation(1L, 2L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
    }
}