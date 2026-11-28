package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@Autonomous(name = "BioBuzz Full Auto", group = "BioBuzz")
public class BioBuzzFullAuto extends LinearOpMode {

    // 1. Declare all hardware variables
    private ColorSensor colorSensor;
    private DistanceSensor distanceSensor;
    private DcMotor leftDrive;
    private DcMotor rightDrive;
    private DcMotorEx outtakeMotor;
    private DcMotor liftMotor;
    private Servo feederServo;

    @Override
    public void runOpMode() {
        // 2. Map hardware (Names in quotes MUST match your Driver Station configuration)
        colorSensor    = hardwareMap.get(ColorSensor.class, "sensor_color_distance");
        distanceSensor = hardwareMap.get(DistanceSensor.class, "sensor_color_distance");
        leftDrive      = hardwareMap.get(DcMotor.class, "left_drive");
        rightDrive     = hardwareMap.get(DcMotor.class, "right_drive");
        outtakeMotor   = hardwareMap.get(DcMotorEx.class, "outtake_motor");
        liftMotor      = hardwareMap.get(DcMotor.class, "lift_motor");
        feederServo    = hardwareMap.get(Servo.class, "feeder_servo");

        // Reverse one side of the drivetrain so positive power drives both sides forward
        rightDrive.setDirection(DcMotorSimple.Direction.REVERSE);

        // Make drivetrain motors brake immediately when power is set to 0
        leftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Use built-in encoder PID so setVelocity() holds exact RPM/ticks-per-second
        outtakeMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Start with the feeder servo closed (holding pollen/nectar back)
        feederServo.setPosition(0.2);

        telemetry.addData("Status", "Initialized. Ready to start.");
        telemetry.update();

        // Wait for the driver to press PLAY on the Driver Station
        waitForStart();

        // 3. Main autonomous loop (runs automatically once PLAY is pressed)
        while (opModeIsActive()) {
            // Read current distance and RGB color values from the sensor
            double distanceCm = distanceSensor.getDistance(DistanceUnit.CM);
            int redValue      = colorSensor.red();
            int greenValue    = colorSensor.green();
            int blueValue     = colorSensor.blue();

            // STEP A: Track & drive toward pollen/nectar until within 5 cm
            if (redValue > 100 && greenValue > 100 && distanceCm > 5.0) {
                leftDrive.setPower(0.3);
                rightDrive.setPower(0.3);
                outtakeMotor.setVelocity(0.0); // Keep flywheel off while driving
                feederServo.setPosition(0.2);  // Keep feeder closed
                telemetry.addData("Action", "Pollen detected! Driving forward...");

                // STEP B: Once at the target (<= 5 cm), stop driving, spin up flywheel, and shoot at RPM
            } else if (redValue > 100 && greenValue > 100 && distanceCm <= 5.0) {
                leftDrive.setPower(0.0);
                rightDrive.setPower(0.0);

                double targetVelocity  = 1500.0; // Target flywheel speed (ticks/sec)
                double currentVelocity = outtakeMotor.getVelocity();
                outtakeMotor.setVelocity(targetVelocity);

                // Wait until flywheel reaches proper RPM before feeding pollen/nectar
                if (currentVelocity >= targetVelocity - 50.0) {
                    feederServo.setPosition(0.8); // Push pollen into spinning flywheel
                    telemetry.addData("Action", "Flywheel at RPM! Shooting...");
                } else {
                    feederServo.setPosition(0.2); // Hold pollen back while spinning up
                    telemetry.addData("Action", "Spinning up flywheel... Waiting for RPM.");
                }

                // STEP C: Nothing detected -> stop everything safely
            } else {
                leftDrive.setPower(0.0);
                rightDrive.setPower(0.0);
                outtakeMotor.setVelocity(0.0);
                feederServo.setPosition(0.2);
                telemetry.addData("Action", "Searching / Idle.");
            }

            // 4. Display live sensor, motor, lift, and battery telemetry
            telemetry.addData("Distance (cm)", String.format("%.1f", distanceCm));
            telemetry.addData("RGB Values", "R:" + redValue + " G:" + greenValue + " B:" + blueValue);
            telemetry.addData("Drive Power", "L:" + leftDrive.getPower() + " R:" + rightDrive.getPower());