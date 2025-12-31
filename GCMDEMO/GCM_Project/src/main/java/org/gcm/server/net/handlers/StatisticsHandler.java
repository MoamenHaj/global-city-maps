package org.gcm.server.net.handlers;

import org.gcm.common.Message;
import org.gcm.common.dto.DailyStatisticsDto;
import org.gcm.common.enums.MessageType;
import org.gcm.common.ocsf.ConnectionToClient;
import org.gcm.server.service.StatisticsService;

import java.time.LocalDate;

public class StatisticsHandler {
    private final StatisticsService statisticsService;

    public StatisticsHandler(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    public void handle(Message request, ConnectionToClient client) throws Exception {
        Object data = request.getData();
        Object[] arr = (Object[]) data; // expected: { userId, date }

        Long userId = (Long) arr[0];
        LocalDate date = (LocalDate) arr[1];

        DailyStatisticsDto dto = statisticsService.getDailyStatistics(userId, date);
        client.sendToClient(new Message(MessageType.GET_DAILY_STATISTICS_RESPONSE, dto));
    }
}
