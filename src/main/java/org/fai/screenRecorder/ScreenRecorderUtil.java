package org.fai.screenRecorder;

import org.fai.driver.DriverManager;
import org.monte.media.av.Format;
import org.monte.media.av.FormatKeys;
import org.monte.media.av.codec.video.VideoFormatKeys;
import org.monte.media.math.Rational;
import org.monte.media.screenrecorder.ScreenRecorder;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;



public class ScreenRecorderUtil extends ScreenRecorder {
	
	private final String testName;
	private static File VIDEO_FOLDER = new File("test-output/videos");
	public static ScreenRecorderUtil screenRecorder;
	private static Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    private static Rectangle captureSize = new Rectangle(screenSize);
    static ThreadLocal<ScreenRecorderUtil> recorder = new ThreadLocal<>();

    public ScreenRecorderUtil(GraphicsConfiguration cfg, File movieFolder, String testName) throws IOException, AWTException{

    	super(cfg, captureSize, new Format(
	            FormatKeys.MediaTypeKey, FormatKeys.MediaType.FILE,
	            FormatKeys.MimeTypeKey, FormatKeys.MIME_AVI),

	        new Format(
	            FormatKeys.MediaTypeKey, FormatKeys.MediaType.VIDEO,
	            VideoFormatKeys.EncodingKey, VideoFormatKeys.ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
	            VideoFormatKeys.CompressorNameKey, VideoFormatKeys.ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
	            VideoFormatKeys.DepthKey, 24,
	            VideoFormatKeys.FrameRateKey, Rational.valueOf(15),
	            VideoFormatKeys.QualityKey, 1.0f,
	            VideoFormatKeys.KeyFrameIntervalKey, 15 * 60),

	        new Format(
	            FormatKeys.MediaTypeKey, FormatKeys.MediaType.VIDEO,
	            VideoFormatKeys.EncodingKey, "black",
	            VideoFormatKeys.FrameRateKey, Rational.valueOf(30)),

	        null, movieFolder);
    	
        this.testName = testName;
    }
    
    public ScreenRecorderUtil(GraphicsConfiguration cfg, Rectangle captureArea, File movieFolder, String testName)
            throws Exception {
        super(cfg, captureArea, new Format(FormatKeys.MediaTypeKey, FormatKeys.MediaType.FILE, FormatKeys.MimeTypeKey, FormatKeys.MIME_AVI),
                new Format(FormatKeys.MediaTypeKey, FormatKeys.MediaType.VIDEO, VideoFormatKeys.EncodingKey, VideoFormatKeys.ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                		VideoFormatKeys.CompressorNameKey, VideoFormatKeys.ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                		VideoFormatKeys.DepthKey, 24, VideoFormatKeys.FrameRateKey, Rational.valueOf(15),
                		VideoFormatKeys.QualityKey, 1.0f,
                        VideoFormatKeys.KeyFrameIntervalKey, 15 * 60),
                new Format(
        	            FormatKeys.MediaTypeKey, FormatKeys.MediaType.VIDEO,
        	            VideoFormatKeys.EncodingKey, "black",
        	            VideoFormatKeys.FrameRateKey, Rational.valueOf(30)),
                null, movieFolder);
    	
        this.testName = testName;
    }
    
    @Override
    protected File createMovieFile(Format fileFormat) throws IOException {
        if (!movieFolder.exists()) {
            movieFolder.mkdirs();
        }
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
        return new File(movieFolder, testName + "-" + timestamp + "." +
        		org.monte.media.av.Registry.getInstance().getExtension(fileFormat));
    }
    
    public static void screenRecordingStart(Method method) throws Exception {
        String testName = method.getName();
        System.out.println("In Start recording");

//        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
//                .getDefaultScreenDevice().getDefaultConfiguration();
//        
//        screenRecorder = new ScreenRecorderUtil(gc,  VIDEO_FOLDER, testName);
//        screenRecorder.start();
        
     // Get browser window rectangle
        org.openqa.selenium.Point pos = DriverManager.getDriver().manage().window().getPosition();
        org.openqa.selenium.Dimension size = DriverManager.getDriver().manage().window().getSize();
        Rectangle screenRect = new Rectangle(pos.getX(), pos.getY(), size.getWidth(), size.getHeight());
        System.out.println(pos.getX() +","+ pos.getY());
        // Get screen config
        //GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
        
     // Get correct GraphicsConfig based on browser location
        GraphicsDevice[] devices = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        GraphicsConfiguration config = null;
        for (GraphicsDevice device : devices) {
            for (GraphicsConfiguration gc : device.getConfigurations()) {
            	System.out.println(gc.getBounds());
                if (gc.getBounds().contains(pos.getX(), pos.getY())) {
                    config = gc;
                    break;
                }
            }
            if (config != null) break;
        }

        if (config == null) {
            throw new RuntimeException("Failed to determine screen configuration for browser position");
        }

        // Start recording
        String name = Thread.currentThread().getName();
        ScreenRecorderUtil screenRecorder = new ScreenRecorderUtil(config, screenRect, VIDEO_FOLDER, testName);
        screenRecorder.start();
        recorder.set(screenRecorder);
    }
	
	public static void screenRecordingStop() throws Exception {
        
        System.out.println("In Stop Recording");
        if(recorder != null) {
        	recorder.get().stop();
        	//screenRecorder.stop();
        }

    }
}
