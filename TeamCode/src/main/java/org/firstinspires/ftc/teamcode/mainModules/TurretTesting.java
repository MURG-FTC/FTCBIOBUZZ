package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class TurretTesting {

    // Turret mechanism motors
    private DcMotor motor4;
    private DcMotor motor5;

    // Initializes both motors using the robot hardware configuration
    public TurretTesting(HardwareMap hardwareMap) {
        motor4 = hardwareMap.get(DcMotor.class, "Motor_0_EH");
        motor5 = hardwareMap.get(DcMotor.class, "Motor_1_EH");
    }

    // Controls the speed and direction of both motors
    public void spin(double power) {

        // Runs the motors in opposite directions
        motor4.setPower(-power);
        motor5.setPower(power);
    }
}