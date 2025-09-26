package ch.unisg.pitas.auctionhouse.application.port.out.auctions;

import ch.unisg.pitas.auctionhouse.adapter.common.formats.JobInformation;

public interface JobListPort {
    void addJobToJobList(JobInformation job);
}
