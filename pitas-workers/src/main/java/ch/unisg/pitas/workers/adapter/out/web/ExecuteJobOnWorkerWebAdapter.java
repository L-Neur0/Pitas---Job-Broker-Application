package ch.unisg.pitas.workers.adapter.out.web;

import ch.unisg.pitas.workers.adapter.out.formats.JobRequestDTO;
import ch.unisg.pitas.workers.adapter.out.formats.JobResultDTO;
import ch.unisg.pitas.workers.application.port.out.ExecuteJobOnWorkerPort;
import ch.unisg.pitas.workers.domain.JobExecutionData;
import ch.unisg.pitas.workers.domain.Worker;
import ch.unisg.pitas.workers.domain.Worker.WorkerId;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@Component
public class ExecuteJobOnWorkerWebAdapter implements ExecuteJobOnWorkerPort {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public JobExecutionData.OutputData executeJob(Worker.WorkerLocation workerLocation, JobExecutionData.JobId jobId, JobExecutionData.InputData inputData, String resultCallbackUrl) {
        String urlString = workerLocation.getValue() + "runjob";
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            JobRequestDTO jobRequestDTO = new JobRequestDTO(jobId.getValue(), inputData.getValue());
            String jsonInputString = objectMapper.writeValueAsString(jobRequestDTO);

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new RuntimeException("Failed to execute job on worker");
            }

            try (InputStream is = connection.getInputStream()) {
                JobResultDTO jobResultDTO = objectMapper.readValue(is, JobResultDTO.class);
                return new JobExecutionData.OutputData(jobResultDTO.getResult());
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to execute job on worker", e);
        }

    }
}