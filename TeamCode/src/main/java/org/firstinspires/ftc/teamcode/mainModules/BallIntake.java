package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class BallIntake {

    // Ball intake motor
    private DcMotor motor3;

    // Initializes the intake motor using the robot hardware configuration
    public BallIntake(HardwareMap hardwareMap) {
        motor3 = hardwareMap.get(DcMotor.class, "Motor_3_CH");
    }

    // Controls the intake motor speed and direction
    public void ballsucker(double speed) {
        motor3.setPower(speed);
    }
}