package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

public class Outake {
    private Servo servoPositional;
    private CRServo servoRot;
    private DcMotorEx flyWheelMotor;

    public void init(HardwareMap hardwareMap) {
        servoPositional = hardwareMap.get(Servo.class, "servo_pos");
        servoRot = hardwareMap.get(CRServo.class, "servo_rot");
        flyWheelMotor = hardwareMap.get(DcMotorEx.class, "name");
    }

    public void setServoRot(double power) {
        if (servoRot != null) {
            servoRot.setPower(power);
        }
    }

    public void setFlyWheelVelocity(double P, double I, double D, double F, int TarVelocity) {
        if (flyWheelMotor != null) {
            PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, I, D, F);
            flyWheelMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
            flyWheelMotor.setVelocity(TarVelocity);
        }
    }
}
