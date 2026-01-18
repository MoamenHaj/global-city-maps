package org.gcm.server.service;

import org.gcm.common.dto.SupportRequestDto;
import org.gcm.server.entity.SupportRequest;
import org.gcm.server.repo.GcmRepository;
import java.util.ArrayList;
import java.util.List;

public class SupportService {
    private static SupportService instance;
    private GcmRepository repository;

    private SupportService() {
        repository = GcmRepository.getInstance();
    }

    public static SupportService getInstance() {
        if (instance == null) instance = new SupportService();
        return instance;
    }

    /**
     * Creates a request. Tries to answer automatically with a Bot.
     */
    public SupportRequestDto createRequest(Long userId, String subject, String description) {
        String botResponse = null;
        //  Default status is OPEN
        String status = "OPEN";

        // --- BOT LOGIC ---
        String lowerDesc = description.toLowerCase();
        if (lowerDesc.contains("price") || lowerDesc.contains("cost")) {
            botResponse = "Bot: You can view prices in the Catalog tab. Prices vary by city duration.";
            status = "TREATED_BY_BOT";
        } else if (lowerDesc.contains("password") || lowerDesc.contains("login")) {
            botResponse = "Bot: You can reset your password using the 'Forgot Password' link on the login screen.";
            status = "TREATED_BY_BOT";
        } else if (lowerDesc.contains("refund")) {
            botResponse = "Bot: For refund requests, please contact us by phone at *5544.";
            status = "TREATED_BY_BOT";
        }
        // -----------------

        SupportRequest entity = new SupportRequest(userId, subject, description, botResponse, status);
        repository.save(entity);

        return new SupportRequestDto(
                entity.getRequestId(), entity.getUserId(), entity.getSubject(),
                entity.getDescription(), entity.getResponse(), entity.getStatus(), entity.getCreatedDate()
        );
    }

    public List<SupportRequestDto> getAllRequests() {
        // Assuming repository has a generic findAll or you use HQL
        // You might need to add "from SupportRequest" to your Repository or use simple find
        List<SupportRequest> entities = repository.findAll(SupportRequest.class);
        List<SupportRequestDto> dtos = new ArrayList<>();

        for (SupportRequest req : entities) {
            dtos.add(new SupportRequestDto(
                    req.getRequestId(), req.getUserId(), req.getSubject(),
                    req.getDescription(), req.getResponse(), req.getStatus(), req.getCreatedDate()
            ));
        }
        return dtos;
    }
    public List<SupportRequest> getUserNotifications(Long userId) {
        return repository.findUserNotifications(userId);
    }

    public boolean answerRequest(Long requestId, String answer) {
        SupportRequest req = repository.findById(SupportRequest.class, requestId);
        if (req == null) return false;

        req.setResponse(answer);
        req.setStatus("CLOSED");
        repository.update(req);
        return true;
    }
    public List<SupportRequestDto> getNotificationRequestsByUserId(Long userId) {
        return repository.findNotificationRequestsByUserId(userId);
    }

    // Helper to get only OPEN requests for the Worker/Manager Table
    public List<SupportRequestDto> getOpenRequests() {
        List<SupportRequest> entities = repository.findAll(SupportRequest.class);
        List<SupportRequestDto> openRequests = new ArrayList<>();

        for (SupportRequest req : entities) {
            if ("OPEN".equals(req.getStatus())) { // Filter only OPEN
                openRequests.add(new SupportRequestDto(
                        req.getRequestId(), req.getUserId(), req.getSubject(),
                        req.getDescription(), req.getResponse(), req.getStatus(), req.getCreatedDate()
                ));
            }
        }
        return openRequests;
    }


}