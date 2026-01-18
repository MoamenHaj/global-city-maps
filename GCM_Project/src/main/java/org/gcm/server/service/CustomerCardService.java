package org.gcm.server.service;

import org.gcm.common.dto.CustomerCardDto;
import org.gcm.common.dto.CustomerLookupDto;
import org.gcm.common.dto.PurchaseReportDto;
import org.gcm.server.entity.AppUser;
import org.gcm.server.repo.GcmRepository;

import java.util.List;

public class CustomerCardService {
    private static CustomerCardService instance;
    private final GcmRepository repository = GcmRepository.getInstance();

    private CustomerCardService() {}

    public static CustomerCardService getInstance() {
        if (instance == null) instance = new CustomerCardService();
        return instance;
    }

    public CustomerCardDto getCustomerCard(Long userId) {
        AppUser user = repository.findById(AppUser.class, userId);
        if (user == null) return null;

        List<PurchaseReportDto> history = repository.getPurchaseReport(userId);

        return new CustomerCardDto(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                history
        );

    }

    public boolean updateCustomerCard(CustomerCardDto dto) {
        if (dto == null || dto.getUserId() == null) return false;
        return repository.updateCustomerContact(dto.getUserId(),dto.getUsername(), dto.getEmail(), dto.getPhone());
    }
    public List<CustomerLookupDto> getAllCustomers() {
        return repository.searchCustomers("");
    }
}
