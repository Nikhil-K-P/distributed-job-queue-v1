public class AnalyticsPipelineHandler implements JobHandler {

    @Override
    public String process(String payload) {
        try {
            int n = 10, seconds = 1;
            for (int i = 0; i < n; i++) {
                Thread.sleep(seconds * 1000);
            }
            return "Pipeline Successful!";
        } catch (Exception e) {
            throw new RuntimeException("Error occurred in pipeline", e);
        }
    }

}

