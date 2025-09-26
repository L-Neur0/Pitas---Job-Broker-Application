package ch.unisg.pitas.workers.application.port.out;

import ch.unisg.pitas.workers.domain.JobExecutionData;

public interface DeliverResultToAuctionHousePort {
    void deliverResult(String resultCallbackUrl, JobExecutionData.OutputData outputData);
}