package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Intake {

    private DcMotor intake_motor;

    public void init(HardwareMap hardwareMap) {
        intake_motor = hardwareMap.get(DcMotor.class, "name of motor");
        intake_motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intake_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public double getMotorRevs(double ticksPerRev) {
        if (intake_motor == null || ticksPerRev == 0) return 0;
        return intake_motor.getCurrentPosition() / ticksPerRev;
    }

    public void setMotorSpeed(double speed) {
        if (intake_motor != null) {
            intake_motor.setPower(speed);
        }
    }
}
