package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDCoefficients;

public class Drivetrain {
    private DcMotorEx frontLeft;
    private DcMotorEx frontRight;
    private DcMotorEx backLeft;
    private DcMotorEx backRight;

    public void init(HardwareMap hardwareMap) {
        frontLeft = hardwareMap.get(DcMotorEx.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotorEx.class, "frontRight");
        backLeft = hardwareMap.get(DcMotorEx.class, "backLeft");
        backRight = hardwareMap.get(DcMotorEx.class, "backRight");

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void setUpDrive(double y, double x, double rx) {
        double frontLeftPower = y + x + rx;
        double backLeftPower = y - x + rx;
        double frontRightPower = y - x - rx;
        double backRightPower = y + x - rx;
        double denominator = Math.max(
                Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0
        );

        frontLeftPower /= denominator;
        backLeftPower /= denominator;
        frontRightPower /= denominator;
        backRightPower /= denominator;

        if (frontLeft != null) frontLeft.setPower(frontLeftPower);
        if (backLeft != null) backLeft.setPower(backLeftPower);
        if (frontRight != null) frontRight.setPower(frontRightPower);
        if (backRight != null) backRight.setPower(backRightPower);
    }

    public void setUpDrive(Gamepad gamepad1) {
        if (gamepad1 != null) {
            setUpDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        }
    }

    public void PIDCoefficients(double P, double I, double D) {
        PIDCoefficients pidNew = new PIDCoefficients(P, I, D);
        if (frontLeft != null) frontLeft.setPIDCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidNew);
        if (frontRight != null) frontRight.setPIDCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidNew);
        if (backLeft != null) backLeft.setPIDCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidNew);
        if (backRight != null) backRight.setPIDCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidNew);
    }
}
