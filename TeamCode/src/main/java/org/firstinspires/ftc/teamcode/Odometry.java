package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.DcMotor;

public class Odometry {

    private DcMotorEx leftOdo;
    private DcMotorEx rightOdo;
    private DcMotorEx centerOdo;

    private static final double TICKS_PER_REV = 2000;
    private static final double WHEEL_DIAMETER = 1.37795;
    private static final double GEAR_RATIO = 1.0;

    private static final double TRACK_WIDTH = 12.0;
    private static final double CENTER_OFFSET = 5.0;

    private static final double TICKS_PER_INCH =
            (TICKS_PER_REV * GEAR_RATIO) /
                    (Math.PI * WHEEL_DIAMETER);

    private int lastLeft;
    private int lastRight;
    private int lastCenter;

    private double x = 0;
    private double y = 0;
    private double heading = 0;

    public Odometry(HardwareMap hardwareMap) {

        leftOdo = hardwareMap.get(DcMotorEx.class, "leftOdo");
        rightOdo = hardwareMap.get(DcMotorEx.class, "rightOdo");
        centerOdo = hardwareMap.get(DcMotorEx.class, "centerOdo");

        leftOdo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightOdo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        centerOdo.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        leftOdo.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightOdo.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        centerOdo.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        lastLeft = leftOdo.getCurrentPosition();
        lastRight = rightOdo.getCurrentPosition();
        lastCenter = centerOdo.getCurrentPosition();
    }

    public void update() {

        int currentLeft = leftOdo.getCurrentPosition();
        int currentRight = rightOdo.getCurrentPosition();
        int currentCenter = centerOdo.getCurrentPosition();

        double leftChange =
                (currentLeft - lastLeft) / TICKS_PER_INCH;

        double rightChange =
                (currentRight - lastRight) / TICKS_PER_INCH;

        double centerChange =
                (currentCenter - lastCenter) / TICKS_PER_INCH;

        lastLeft = currentLeft;
        lastRight = currentRight;
        lastCenter = currentCenter;

        double deltaHeading =
                (rightChange - leftChange) / TRACK_WIDTH;

        double forwardChange =
                (leftChange + rightChange) / 2.0;

        double sidewaysChange =
                centerChange + CENTER_OFFSET * deltaHeading;

        double middleHeading = heading + deltaHeading / 2.0;

        double fieldX =
                sidewaysChange * Math.cos(middleHeading)
                        - forwardChange * Math.sin(middleHeading);

        double fieldY =
                sidewaysChange * Math.sin(middleHeading)
                        + forwardChange * Math.cos(middleHeading);

        x += fieldX;
        y += fieldY;

        heading += deltaHeading;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getHeading() {
        return Math.toDegrees(heading);
    }

    public void resetPosition(double newX, double newY,
                              double newHeading) {

        x = newX;
        y = newY;
        heading = Math.toRadians(newHeading);

        lastLeft = leftOdo.getCurrentPosition();
        lastRight = rightOdo.getCurrentPosition();
        lastCenter = centerOdo.getCurrentPosition();
    }
}
