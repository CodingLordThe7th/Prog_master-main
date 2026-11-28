package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.CRServo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

import java.util.HashMap;
import java.util.Map;

public class imuFile {
    private Limelight3A limelight;
    private IMU imu;
    private static final double SCALE_FACTOR = 1.0;
    private static final int APRILTAG_PIPELINE = 8;
    private CRServo servoRot;

    public void init(HardwareMap hardwareMap) {
        imu = hardwareMap.get(IMU.class, "imu");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        servoRot = hardwareMap.get(Servo.class, "servo");

        RevHubOrientationOnRobot.LogoFacingDirection logo = RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usb = RevHubOrientationOnRobot.UsbFacingDirection.FORWARD;
        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(logo, usb);

        if (imu != null) {
            imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));
        }

        if (limelight != null) {
            limelight.pipelineSwitch(APRILTAG_PIPELINE);
            limelight.start();
        }

        servoRot.setPower(1.0);

    }

    public YawPitchRollAngles getRobotYawPitchRollAngles() {
        if (imu != null) {
            return imu.getRobotYawPitchRollAngles();
        }
        return new YawPitchRollAngles(AngleUnit.DEGREES, 0, 0, 0, 0);
    }

    public void readPoseData(Telemetry telemetry) {
        if (imu == null || limelight == null) return;

        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        limelight.updateRobotOrientation(orientation.getYaw(AngleUnit.DEGREES));

        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {
            Pose3D botPose = result.getBotpose();

            Map<String, Object> poseData = new HashMap<>();
            poseData.put("target X", result.getTx());
            poseData.put("target Y", result.getTy());
            poseData.put("target Area", result.getTa());

            if (botPose != null) {
                poseData.put("robot yaw", botPose.getOrientation().getYaw(AngleUnit.DEGREES));
            }

            if (telemetry != null) {
                telemetry.addData("PoseData", poseData.toString());
            }
        }
    }

    public void advancedPoseData(Telemetry telemetry, int Y_threshold) {
        if (imu == null || limelight == null) return;

        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        limelight.updateRobotOrientation(orientation.getYaw(AngleUnit.DEGREES));

        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {
            Pose3D botPose = result.getBotpose();

            Map<String, Object> poseData = new HashMap<>();
            poseData.put("target X", result.getTx());
            poseData.put("target Y", result.getTy());
            poseData.put("target Area", result.getTa());

            if (result.getTx() >= Y_threshold) {
                servoRot.setPower(0);
            }

            if (botPose != null) {
                poseData.put("robot yaw", botPose.getOrientation().getYaw(AngleUnit.DEGREES));
            }

            if (telemetry != null) {
                telemetry.addData("PoseData", poseData.toString());
            }
        }
    }

    public static double getDistanceFromTag(double targetArea) {
        if (targetArea <= 0) return 0.0;
        return SCALE_FACTOR / targetArea;
    }
}
