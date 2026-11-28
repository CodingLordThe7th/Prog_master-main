package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import com.acmerobotics.roadrunner.geometry.Vector2d;
import org.firstinspires.ftc.teamcode.drive.SampleMecanumDrive;
import org.firstinspires.ftc.teamcode.trajectorysequence.TrajectorySequence;

import java.util.List;

/*
 * Using Limelight for AprilTag localization and IMU to reduce spatial ambiguity.
 */
@Autonomous(name = "Main Auto File", group = "Linear OpMode")
public class AutoOpMain extends LinearOpMode {
    private final imuFile imu = new imuFile();
    private final Pollen pollenTracker = new PollenTracker();
    private static final double SCALE_FACTOR = 1.0;
    private final AprilTag apriltag = new AprilTagConfig();
    private final Drivetrain drive = new Drivetrain();
    private final double distanceFromHive = 0.0;

    @Override
    public void runOpMode() {

        final double Pose2dx = 12.0;
        final double Pose2dy = -60;
        final double Pose2drot = Math.toRadians(90);

        final double upperTyThreshold = 2.0;
        final double lowerTyThreshold = 1.0;
        final double minTaThreshold = 0.0;
        final double maxTaThreshold = 1.0;
        boolean isProperPlace = false;

        Limelight3A limelight;

        // initializing all objects
        imu.init(hardwareMap);
        apriltag.init(hardwareMap);
        drive.init(hardwareMap);
        pollenTracker.init(hardwareMap);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
       // YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();

  /*      if (apriltag.getAprilTagProcessor() != null) {
            List<AprilTagDetection> dets = apriltag.getAprilTagProcessor().getDetections();
            if (dets != null) {
                for (AprilTagDetection d : dets) {
                    if (d.robotPose != null) {
                        double x_variance = 0.0;
                        double y_variance = 0.0;
                        double yaw_variance = 0.0;

                        double low_x_variance = d.robotPose.getPosition().x - x_variance;
                        double high_x_variance = d.robotPose.getPosition().x + x_variance;
                        double low_y_variance = d.robotPose.getPosition().y - y_variance;
                        double high_y_variance = d.robotPose.getPosition().y + y_variance;
                        double low_yaw_variance = d.robotPose.getOrientation().getYaw(AngleUnit.DEGREES) - yaw_variance;
                        double high_yaw_variance = d.robotPose.getOrientation().getYaw(AngleUnit.DEGREES) + yaw_variance;

                    }
                }
            }
        }
*/

       /* TrajectorySequence myPath = drive.trajectorySequenceBuilder(startPose)
                .forward(24) // Drive straight 24 inches
                .splineTo(new Vector2d(36, -30), Math.toRadians(0)) // Curve to exact X, Y coordinates
                .turn(Math.toRadians(90)) // Turn in place 90 degrees
                .build();
        drive.followTrajectorySequence(myPath);
        */

        // Wait for the game to start (driver presses PLAY)
        waitForStart();

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        // Run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            telemetry.addData("Status", "Running");
            telemetry.update();
        }
    }
}
