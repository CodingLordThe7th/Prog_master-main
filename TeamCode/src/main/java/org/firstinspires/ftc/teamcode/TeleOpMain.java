package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.PIDCoefficients;

@TeleOp(name = "TeleOpMain")
public class TeleOpMain extends OpMode {
    private final Intake intake = new Intake();
    private final Outake outake = new Outake();
    private final Drivetrain drive = new Drivetrain();
    private String rotation_type = "counterclockwise";
    public static final double NEW_P = 2.5;
    public static final double NEW_I = 0.1;
    public static final double NEW_D = 0.2;

    @Override
    public void init() {
        intake.init(hardwareMap);
        outake.init(hardwareMap);
        drive.init(hardwareMap);
        telemetry.addData("Status", "Initialized Successfully");
    }

    @Override
    public void loop() {
        /* inverts the sign of the controller -1 -> 1, 1 -> -1
         also reduces power */

        double up_y = -gamepad1.left_stick_y;
        double left_x = gamepad1.left_stick_x;
        double right_x = gamepad1.right_stick_x;
        double down_y = -gamepad1.right_stick_y;

        double SpeedForward = up_y / 2.0;
        double SpeedLeft = left_x / 2.0;
        double outake_motor_limiter = 2.0;

        /* Initializing new PID coefficients for drivetrain*/

        drive.setUpDrive(gamepad1);

        double motor_revs = intake.getMotorRevs(2);
        telemetry.addData("Intake Motor Revolutions", motor_revs);

        // Intake Logic. Press A once, clockwise, Press A again, counterclockwise
        if (gamepad1.a && rotation_type.equals("counterclockwise")) {
            intake.setMotorSpeed(1.0);
            rotation_type = "clockwise";
        } else if (gamepad1.a && rotation_type.equals("clockwise")) {
            intake.setMotorSpeed(-1.0);
            rotation_type = "counterclockwise";
        } else {
            intake.setMotorSpeed(0);
        }

        // set example target velocity as 15000 and put in example coefficients
        if (gamepad1.b) {
            outake.setFlyWheelVelocity(1, 1, 1, 1, 15000);
        } else {
            outake.setFlyWheelVelocity(1, 1, 1, 1, 0);
        }

        if (gamepad1.left_stick_y != 0) {
            outake.setServoRot(1.0 / outake_motor_limiter);
        } else {
            outake.setServoRot(0);
        }

        drive.PIDCoefficients(NEW_P, NEW_I, NEW_D);

        // runs until driver presses STOP button
    }
}
