// --- NEW IMPORTS ---
package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

// --- NEW HARDWARE VARIABLES ---
public class pollenTracker {
        private ColorSensor colorSensor;
        private DistanceSensor distanceSensor;
        private DcMotor leftDrive;
        private DcMotor rightDrive;
        private DcMotorEx outtakeMotor;
        private DcMotor liftMotor;
        private Servo feederServo;

        public void init() {
                // --- NEW SETUP INSIDE runOpMode() ---
                colorSensor = hardwareMap.get(ColorSensor.class, "sensor_color_distance");
                distanceSensor = hardwareMap.get(DistanceSensor.class, "sensor_color_distance");
                leftDrive = hardwareMap.get(DcMotor.class, "left_drive");
                rightDrive = hardwareMap.get(DcMotor.class, "right_drive");
                outtakeMotor = hardwareMap.get(DcMotorEx.class, "outtake_motor");
                liftMotor = hardwareMap.get(DcMotor.class, "lift_motor");
                feederServo = hardwareMap.get(Servo.class, "feeder_servo");

                outtakeMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                feederServo.setPosition(0.2);
        }
        public void pollenData() {
// --- NEW TELEMETRY LINES (INSIDE while LOOP) ---
                double voltage = hardwareMap.voltageSensor.iterator().next().getVoltage();

                telemetry.addData("Outtake Power: ", outtakeMotor.getPower());
                telemetry.addData("Lift Encoder Position: ", liftMotor.getCurrentPosition());
                telemetry.addData("Roller Speed: ", outtakeMotor.getVelocity());
                telemetry.addData("Battery Voltage: ", String.format("%.2f V", voltage));
                telemetry.update();
        }

        public void pollenDrive() {
                double distanceCm = distanceSensor.getDistance(DistanceUnit.CM);
                int redValue = colorSensor.red();
                int greenValue = colorSensor.green();
                int blueValue = colorSensor.blue();

                // STEP A: Track & drive toward pollen/nectar until within 5 cm
                if (redValue > 100 && greenValue > 100 && blueValue > 100 && distanceCm > 5.0) {
                        leftDrive.setPower(0.3);
                        rightDrive.setPower(0.3);
                        outtakeMotor.setVelocity(0.0); // Keep flywheel off while driving
                        feederServo.setPosition(0.2);  // Keep feeder closed
                        telemetry.addData("Action", "Pollen detected! Driving forward...");

                        // STEP B: Once at the target (<= 5 cm), stop driving, spin up flywheel, and shoot at RPM
                } else if (redValue > 100 && greenValue > 100 && blueValue > 100 && distanceCm <= 5.0) {
                        leftDrive.setPower(0.0);
                        rightDrive.setPower(0.0);
                        liftMotor.setPower(1.0);
                        ElapsedTime intakeTimer = new ElapsedTime();
                // after a certain amount of seconds, stop timer
                } else if (intakeTimer.seconds() >= 2){
                        leftMotor.setPower(0.0);
                        intakeTimer.reset();
                }
                else {
                        leftDrive.setPower(0.0);
                        rightDrive.setPower(0.0);
                        outtakeMotor.setVelocity(0.0);
                        feederServo.setPosition(0.2);
                        telemetry.addData("Action", "Searching / Idle.");
                }
        }
        public void ShooterFunction(boolean correctPosition) {// STEP C: Once the bot is at the proper position, start up flywheel
                if (correctPosition == True) {
                        leftDrive.setPower(0.0);
                        rightDrive.setPower(0.0);
                        outtakeMotor.setVelocity(0.0);
                        feederServo.setPosition(0.2);
                        double targetVelocity = 1500.0; // Target flywheel speed (ticks/sec)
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
                }// STEP D: Nothing detected -> stop everything safely
        }
}

