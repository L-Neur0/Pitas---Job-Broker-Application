package ch.unisg.pitas.auctionhouse.adapter.common.formats;

public class JobInformation {
    private String jobName;
    private String jobType;
    private int maxCredits;
    private String inputData;
    private String resultCallback;

    // Constructor
    public JobInformation(String jobName, String jobType, int maxCredits, String inputData, String resultCallback) {
        this.jobName = jobName;
        this.jobType = jobType;
        this.maxCredits = maxCredits;
        this.inputData = inputData;
        this.resultCallback = resultCallback;
    }


    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }

    public int getMaxCredits() { return maxCredits; }
    public void setMaxCredits(int maxCredits) { this.maxCredits = maxCredits; }

    public String getInputData() { return inputData; }
    public void setInputData(String inputData) { this.inputData = inputData; }

    public String getOriginalJobUri() { return resultCallback; }
}
