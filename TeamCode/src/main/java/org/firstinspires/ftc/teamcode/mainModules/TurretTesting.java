package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;

import com.qualcomm.robotcore.hardware.HardwareMap;
public class TurretTesting {

    private DcMotor motor4;
    private DcMotor motor5;

    public TurretTesting(HardwareMap hardwareMap) {
        motor4 = hardwareMap.get(DcMotor.class, "Motor_0_EH");

        motor5 = hardwareMap.get(DcMotor.class, "Motor_1_EH");
    }

    public void spin(double power) {
        motor4.setPower(-power);
        motor5.setPower(power);
    }

}