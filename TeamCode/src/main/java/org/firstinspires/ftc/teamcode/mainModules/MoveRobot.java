package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;


public class MoveRobot {

    public enum DriveGear {
        LOW(0.35, 0.4),
        MEDIUM(0.6, 0.5),
        HIGH(1.0, 0.8);

        public final double maxSpeed;
        public final double turnSpeed;
        DriveGear(double maxSpeed, double turnSpeed) {
            this.maxSpeed = maxSpeed;
            this.turnSpeed = turnSpeed;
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

    public void move(double drive, double strafe, double turning, DriveGear driveGear) {
        double leftPower = turning * driveGear.turnSpeed + drive * driveGear.maxSpeed;
        double rightPower = turning * driveGear.turnSpeed - drive * driveGear.maxSpeed;
        double backPower = turning * driveGear.turnSpeed - strafe * driveGear.maxSpeed;
        double maxPower = Math.max(
                Math.abs(backPower),
                Math.max(Math.abs(leftPower), Math.abs(rightPower))
        );
        double max = Math.max(maxPower, 1.0);

        leftMotor.setPower(leftPower / max);
        rightMotor.setPower(rightPower / max);
        backMotor.setPower(backPower / max);
    }

}
