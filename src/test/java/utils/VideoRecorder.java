package utils;

import org.monte.media.Format;                          // Class Format: mô tả cấu hình media (file, video, audio...).
import org.monte.media.FormatKeys;                      // Chứa các hằng số key cho Format (MediaTypeKey, MimeTypeKey...).
import org.monte.media.math.Rational;                   // Đại diện cho tỉ lệ (ví dụ 15 fps) dưới dạng phân số.
import org.monte.screenrecorder.ScreenRecorder;         // Lớp ScreenRecorder gốc của Monte Media để quay màn hình.

import java.awt.*;                                      // Chứa GraphicsConfiguration, Rectangle, Toolkit... cho màn hình.
import java.io.File;                                    // Đại diện cho đường dẫn/thư mục trên ổ đĩa.

import static org.monte.media.FormatKeys.*;             // Import tĩnh các key cho Format (MediaTypeKey, MimeTypeKey...).
import static org.monte.media.VideoFormatKeys.*;        // Import tĩnh các key cho video (EncodingKey, FrameRateKey...).

/**
 * VideoRecorder: tiện ích ghi video màn hình cho từng test case.
 *
 * Flow tổng:
 * - startRecording(tênTest)  -> khởi tạo ScreenRecorder, bắt đầu ghi.
 * - chạy test bình thường.
 * - stopRecording()          -> dừng ghi, file .avi được lưu vào thư mục tương ứng.
 */
public class VideoRecorder extends ScreenRecorder {

    // Biến static giữ instance duy nhất của recorder cho test hiện tại (để start/stop từ BaseTest).
    private static VideoRecorder recorder;

    /**
     * Constructor: cấu hình ScreenRecorder với:
     * - cfg: cấu hình màn hình cần quay (độ phân giải, màu...).
     * - captureArea: vùng màn hình sẽ được quay (Rectangle).
     * - movieFolder: thư mục nơi lưu file video (.avi).
     */
    public VideoRecorder(GraphicsConfiguration cfg, Rectangle captureArea, File movieFolder) throws Exception {
        // Gọi constructor cha ScreenRecorder với đầy đủ cấu hình.
        super(cfg,
                captureArea,                                              // Vùng màn hình cần quay (ở đây là full screen).
                new Format(MediaTypeKey, FormatKeys.MediaType.FILE,      // Định nghĩa format file xuất ra:
                        MimeTypeKey, MIME_AVI),                          // - Loại file: AVI.
                new Format(MediaTypeKey, FormatKeys.MediaType.VIDEO,     // Định nghĩa format video màn hình:
                        EncodingKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE, // - Codec TechSmith (phù hợp screen capture).
                        CompressorNameKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE, // - Tên compressor.
                        DepthKey, 24,                                    // - Độ sâu màu: 24-bit.
                        FrameRateKey, Rational.valueOf(15),              // - 15 fps: đủ mượt, file không quá nặng.
                        QualityKey, 1.0f,                                // - Chất lượng tối đa.
                        KeyFrameIntervalKey, 15 * 60),                   // - Keyframe mỗi 15*60 frame (~60 giây).
                new Format(MediaTypeKey, FormatKeys.MediaType.VIDEO,     // Định nghĩa track cho con trỏ chuột:
                        EncodingKey, "black",                            // - Vẽ con trỏ màu đen.
                        FrameRateKey, Rational.valueOf(15)),             // - 15 fps cho chuyển động chuột.
                null,                                                    // Không thu âm thanh (audioFormat = null).
                movieFolder);                                            // Thư mục lưu file .avi cho test này.
    }

    public static void startRecording(String testName) throws Exception {
//        nếu đang chạy CI thì không tạo record
        if(System.getenv("CI") != null) return;

//        define folder lưu record
        File videoDir = new File("test-output/videos/" + testName);
        if(!videoDir.exists()) {
            boolean ignored = videoDir.mkdirs();

            GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDefaultConfiguration();

            Rectangle captureArea = new Rectangle(
                    Toolkit.getDefaultToolkit().getScreenSize()
            );

            recorder = new VideoRecorder(gc, captureArea, videoDir);
            recorder.start();
        }
    }

    public static void stopRecording() throws  Exception {
        if (recorder != null) {
            recorder.stop();
        }
    }
}