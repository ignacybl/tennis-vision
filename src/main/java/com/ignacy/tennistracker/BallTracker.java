package com.ignacy.tennistracker;

import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_core.Point;
import java.util.LinkedList;
import java.util.List;

public class BallTracker {
    private LinkedList<Point> pts = new LinkedList<>();
    private final int BUFFER_SIZE = 45;
    private Point lastPos = null;

    private final double MAX_ALLOWED_JUMP = 200.0;
    private final int MAX_BALL_SIZE = 50;

    public Rect track(List<Rect> detected) {
        if (detected.isEmpty()) {
            if (pts.size() > 0) {
                pts.removeLast();
            }
            if (pts.isEmpty()) lastPos = null;
            return null;
        }

        Rect bestCandidate = null;

        if (lastPos == null) {
            bestCandidate = detected.get(0);
        } else {
            double minDistance = Double.MAX_VALUE;

            for (Rect r : detected) {
                if (r.width() > MAX_BALL_SIZE || r.height() > MAX_BALL_SIZE) continue;

                Point currentCenter = new Point(r.x() + r.width()/2, r.y() + r.height()/2);
                double dist = calculateDistance(lastPos, currentCenter);

                if (dist < minDistance && dist < MAX_ALLOWED_JUMP) {
                    minDistance = dist;
                    bestCandidate = r;
                }
            }
        }

        if (bestCandidate != null) {
            Point currentCenter = new Point(bestCandidate.x() + bestCandidate.width()/2,
                    bestCandidate.y() + bestCandidate.height()/2);

            pts.addFirst(currentCenter);
            if (pts.size() > BUFFER_SIZE) pts.removeLast();

            lastPos = currentCenter;
            return bestCandidate;
        }

        if (pts.size() > 0) pts.removeLast();
        return null;
    }

    public LinkedList<Point> getPath() {
        return pts;
    }

    private double calculateDistance(Point p1, Point p2) {
        return Math.sqrt(Math.pow(p1.x() - p2.x(), 2) + Math.pow(p1.y() - p2.y(), 2));
    }
}