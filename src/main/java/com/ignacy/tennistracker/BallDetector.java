package com.ignacy.tennistracker;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_video.BackgroundSubtractorMOG2;
import java.util.ArrayList;
import java.util.List;
import static org.bytedeco.opencv.global.opencv_core.*;
import static org.bytedeco.opencv.global.opencv_imgproc.*;
import static org.bytedeco.opencv.global.opencv_video.createBackgroundSubtractorMOG2;

public class BallDetector {
    private final Scalar LOWER_HSV = new Scalar(30, 90, 150, 0);
    private final Scalar UPPER_HSV = new Scalar(60, 255, 255, 0);
    private final BackgroundSubtractorMOG2 backSub = createBackgroundSubtractorMOG2(100, 25, false);

    public List<Rect> detect(Mat frame) {
        if (frame == null || frame.empty()) return new ArrayList<>();


        int cutHeight = (int) (frame.rows() * 0.85);
        Mat roi = new Mat(frame, new Rect(0, 0, frame.cols(), cutHeight));

        Mat hsv = new Mat();
        Mat mask = new Mat();
        Mat maskMOG = new Mat();

        GaussianBlur(roi, roi, new Size(7, 7), 0);
        cvtColor(roi, hsv, COLOR_BGR2HSV);
        inRange(hsv, new Mat(LOWER_HSV), new Mat(UPPER_HSV), mask);
        backSub.apply(roi, maskMOG);
        bitwise_and(mask, maskMOG, mask);

        Mat kernel = getStructuringElement(MORPH_ELLIPSE, new Size(5, 5));
        erode(mask, mask, kernel, new Point(-1, -1), 2, BORDER_CONSTANT, null);
        dilate(mask, mask, kernel, new Point(-1, -1), 2, BORDER_CONSTANT, null);

        MatVector contours = new MatVector();
        findContours(mask, contours, RETR_EXTERNAL, CHAIN_APPROX_SIMPLE);

        List<Rect> candidates = new ArrayList<>();
        double maxArea = 0;
        Rect bestRect = null;

        for (int i = 0; i < contours.size(); i++) {
            Mat c = contours.get(i);
            double area = contourArea(c);
            if (area < 3 || area > 1000) continue;

            Rect r = boundingRect(c);
            double ratio = (double) r.width() / r.height();
            if (ratio < 0.2 || ratio > 3.0) continue;

            if (area > maxArea) {
                maxArea = area;
                bestRect = r;
            }
        }

        if (bestRect != null) candidates.add(bestRect);

        roi.release(); hsv.close(); mask.close(); maskMOG.close();
        return candidates;
    }
}