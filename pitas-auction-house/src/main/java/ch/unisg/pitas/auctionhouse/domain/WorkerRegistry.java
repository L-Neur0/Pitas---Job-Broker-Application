package ch.unisg.pitas.auctionhouse.domain;

import lombok.Value;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Registry that keeps a track of workers internal to the PITAS application and the types of jobs
 * they can achieve. One worker may correspond to multiple job types. This mapping is used when
 * bidding for jobs: the auction house will only bid for jobs for which there is a known worker.
 * This class is a singleton.
 */

// Check if it is a singleton
@Component
public class WorkerRegistry {
    private static final Logger LOGGER = LogManager.getLogger(WorkerRegistry.class);
    private static WorkerRegistry registry;

    private final Map<Auction.AuctionedJobType, Set<WorkerIdentifier>> workers;

    private WorkerRegistry() {
        this.workers = new Hashtable<>();
    }

    public static synchronized WorkerRegistry getInstance() {
        if (registry == null) {
            registry = new WorkerRegistry();
        }

        return registry;
    }

    /**
     * Adds an worker to the registry for a given job type.
     *
     * @param jobType the type of the job
     * @param workerIdentifier the identifier of the worker (can be any string)
     * @return true unless a runtime exception occurs
     */
    public boolean addWorker(Auction.AuctionedJobType jobType, WorkerIdentifier workerIdentifier) {
        Set<WorkerIdentifier> jobTypeExecs = workers.getOrDefault(jobType,
            Collections.synchronizedSet(new HashSet<>()));

        jobTypeExecs.add(workerIdentifier);
        workers.put(jobType, jobTypeExecs);

        LOGGER.info("Added worker " + workerIdentifier.getValue() + " for job type "
            + jobType.getValue());

        return true;
    }

    /**
     * Removes an worker from the registry. The worker is disassociated from all known job types.
     *
     * @param workerIdentifier the identifier of the worker (can be any string)
     * @return true unless a runtime exception occurs
     */
    public boolean removeWorker(WorkerIdentifier workerIdentifier) {
        Iterator<Auction.AuctionedJobType> iterator = workers.keySet().iterator();

        while (iterator.hasNext()) {
            Auction.AuctionedJobType jobType = iterator.next();
            Set<WorkerIdentifier> set = workers.get(jobType);

            set.remove(workerIdentifier);

            if (set.isEmpty()) {
                iterator.remove();
            }
        }

        return true;
    }

    /**
     * Checks if the registry contains a worker for a given job type. Used during an auction to
     * decide if a bid should be placed.
     *
     * @param jobType the job type being auctioned
     * @return true if there is a mapping for the given job type
     */
    public boolean containsJobType(Auction.AuctionedJobType jobType) {
        return workers.containsKey(jobType);
    }

    // Value Object for the worker identifier
    @Value
    public static class WorkerIdentifier {
        String value;
    }

    /**
     * Returns the current state of the registry.
     *
     * @return a map of job types to sets of worker identifiers
     */
    public Map<Auction.AuctionedJobType, Set<WorkerIdentifier>> getRegistry() {
        return Collections.unmodifiableMap(workers);
    }
}
