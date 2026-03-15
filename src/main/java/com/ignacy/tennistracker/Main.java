package com.ignacy.tennistracker;

import org.bytedeco.javacpp.Loader;
import org.bytedeco.javacv.*;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_core.Point;
import javax.swing.JFrame;
import java.util.LinkedList;

import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_imgproc.*;

public class Main {
    public static void main(String[] args) {
        Loader.load(org.bytedeco.opencv.global.opencv_core.class);

        String videoPath = "videos/tennis_video.mp4";

        try (FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(videoPath)) {
            grabber.start();
            BallDetector detector = new BallDetector();
            BallTracker tracker = new BallTracker();
            OpenCVFrameConverter.ToMat converter = new OpenCVFrameConverter.ToMat();

            CanvasFrame canvas = new CanvasFrame("Tennis Tracker Pro", 1.0);
            canvas.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            while (canvas.isVisible()) {
                Frame frame = grabber.grab();
                if (frame == null) break;

                Mat img = converter.convert(frame);
                if (img == null) continue;

                Rect ball = tracker.track(detector.detect(img));

                LinkedList<Point> path = tracker.getPath();
                for (int i = 1; i < path.size(); i++) {
                    Point p1 = path.get(i - 1);
                    Point p2 = path.get(i);
                    int thickness = (int) (Math.sqrt(32 / (double)(i + 1)) * 2.5);
                    line(img, p1, p2, new Scalar(0, 0, 255, 0), thickness, LINE_AA, 0);
                }

                if (ball != null) {
                    circle(img, new Point(ball.x() + ball.width()/2, ball.y() + ball.height()/2),
                            (int)(ball.width()/2 + 2), new Scalar(0, 255, 255, 0), 2, LINE_AA, 0);
                }

                canvas.showImage(converter.convert(img));
                Thread.sleep(15);
            }
            grabber.stop();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
