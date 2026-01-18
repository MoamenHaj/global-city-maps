package org.gcm.server.net.handlers;

import org.gcm.common.Message;
import org.gcm.common.dto.DailyStatisticsDto;
import org.gcm.common.dto.PeriodicalReportDto;
import org.gcm.common.enums.MessageType;
import org.gcm.common.ocsf.ConnectionToClient;
import org.gcm.server.service.StatisticsService;
import org.gcm.server.service.ReportService;

import java.time.LocalDate;

public class StatisticsHandler {
    private final StatisticsService statisticsService;

    public StatisticsHandler(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    public void handle(Message request, ConnectionToClient client) throws Exception {
        // Check the type of message first!!!!
        switch (request.getType()) {

            case GET_DAILY_STATISTICS_REQUEST:
                handleDailyStatistics(request, client);
                break;

            case GET_PERIODICAL_REPORT:
                handlePeriodicalReport(request, client);
                break;

            case LOG_ACTIVITY:
                Object[] logData = (Object[]) request.getData(); // { userId, cityId, type }
                Long uId = (Long) logData[0];
                Long cId = (Long) logData[1];
                String type = (String) logData[2];

                // Call the service
                ReportService.getInstance().saveActivity(uId, cId, type);
                break;

            default:
                System.out.println("StatisticsHandler received unknown message: " + request.getType());
                break;
        }
    }

    // --- The Logic for Daily Stats  ---
    private void handleDailyStatistics(Message request, ConnectionToClient client) throws Exception {
        Object data = request.getData();
        Object[] arr = (Object[]) data; // expected: { userId, date }

        Long userId = (Long) arr[0];
        LocalDate date = (LocalDate) arr[1];

        DailyStatisticsDto dto = statisticsService.getDailyStatistics(userId, date);
        client.sendToClient(new Message(MessageType.GET_DAILY_STATISTICS_RESPONSE, dto));
    }

    // --- The Logic for Periodical Reports (New) ---
    private void handlePeriodicalReport(Message request, ConnectionToClient client) throws Exception {
        Object[] params = (Object[]) request.getData(); // Expected: { cityId, from, to }

        Long cityId = (Long) params[0];
        LocalDate from = (LocalDate) params[1];
        LocalDate to = (LocalDate) params[2];

        // Call the ReportService
        PeriodicalReportDto report = ReportService.getInstance().generateReport(cityId, from, to);

        client.sendToClient(new Message(MessageType.GET_PERIODICAL_REPORT_RESPONSE, report));
    }
}
