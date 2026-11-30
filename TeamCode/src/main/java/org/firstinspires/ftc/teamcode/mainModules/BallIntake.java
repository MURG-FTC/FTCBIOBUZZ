package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;

import com.qualcomm.robotcore.hardware.HardwareMap;
public class BallIntake {
    private DcMotor motor3;

    public BallIntake(HardwareMap hardwareMap) {
        motor3 = hardwareMap.get(DcMotor.class, "Motor_3_CH");
    }

    public void eat(double hungry) {
        motor3.setPower(hungry);
    }
}
