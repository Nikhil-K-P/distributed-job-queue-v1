public class VideoProcessingHandler implements JobHandler {

    @Override
    public String process(String payload) {
        if(payload.equals("InvalidFormat")) {
            throw new IllegalArgumentException("Does not support " + payload + " format");
        }
        try {
            int n = 5, seconds = 1;
            for (int i = 0; i < n; i++){
                Thread.sleep(seconds * 1000);
            }
            return "Video Processing Successful!";
        } catch (Exception e) {
            throw new RuntimeException("Error occurred in processing video", e);
        }
    }

}
