
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Odometry Test")
public class OdometryTest extends LinearOpMode {

    @Override
    public void runOpMode() {

        Odometry odometry = new Odometry(hardwareMap);

        telemetry.addLine("Odometry Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            odometry.update();

            telemetry.addData("X Position", odometry.getX());
            telemetry.addData("Y Position", odometry.getY());
            telemetry.addData("Heading", odometry.getHeading());

            telemetry.update();
        }
    }
}
