package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;


public class MoveRobot {

    public enum DriveGear {
        LOW(0.35),
        MEDIUM(0.6),
        HIGH(1.0);

        public final double maxSpeed;
        DriveGear(double maxSpeed) {
            this.maxSpeed = maxSpeed;
        }
    }

    private DcMotor leftMotor;
    private DcMotor rightMotor;
    private DcMotor backMotor;

    public MoveRobot(HardwareMap hardwareMap) {
        leftMotor = hardwareMap.get(DcMotor.class, "Motor_0_CH");
        rightMotor = hardwareMap.get(DcMotor.class, "Motor_1_CH");
        backMotor = hardwareMap.get(DcMotor.class, "Motor_2_CH");
    }

    public void move(double drive, double strafe, DriveGear driveGear) {
        leftMotor.setPower(drive * driveGear.maxSpeed);
        rightMotor.setPower(-drive * driveGear.maxSpeed);
        backMotor.setPower(strafe * driveGear.maxSpeed);
    }
}
