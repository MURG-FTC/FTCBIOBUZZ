package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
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

    private double currentLeftPower = 0.0;
    private double currentRightPower = 0.0;
    private double currentBackPower = 0.0;
    private static final double START_POWER = 0.3;
    private static final double ACCELERATION = 2.5;

    private final ElapsedTime timer = new ElapsedTime();

    public MoveRobot(HardwareMap hardwareMap) {
        leftMotor = hardwareMap.get(DcMotor.class, "Motor_0_CH");
        rightMotor = hardwareMap.get(DcMotor.class, "Motor_1_CH");
        backMotor = hardwareMap.get(DcMotor.class, "Motor_2_CH");
    }

    public void move(double drive, double strafe, double turning, DriveGear driveGear) {
        if (Math.abs(drive) < 0.05 && Math.abs(strafe) < 0.05 && Math.abs(turning) < 0.05) {
            stop();
            return;
        }
        double dt = Math.min(timer.seconds(), 0.05);
        timer.reset();
        double maxChange = dt * ACCELERATION;

        double leftPower = turning * driveGear.turnSpeed + drive * driveGear.maxSpeed;
        double rightPower = turning * driveGear.turnSpeed - drive * driveGear.maxSpeed;
        double backPower = turning * driveGear.turnSpeed - strafe * driveGear.maxSpeed;
        double maxPower = Math.max(
                Math.abs(backPower),
                Math.max(Math.abs(leftPower), Math.abs(rightPower))
        );
        double max = Math.max(maxPower, 1.0);
        currentLeftPower = applyAcceleration(
                currentLeftPower,
                leftPower / max,
                maxChange
        );
        currentRightPower = applyAcceleration(
                currentRightPower,
                rightPower / max,
                maxChange
        );
        currentBackPower = applyAcceleration(
                currentBackPower,
                backPower / max,
                maxChange
        );
        leftMotor.setPower(currentLeftPower);
        rightMotor.setPower(currentRightPower);
        backMotor.setPower(currentBackPower);
    }
    private double applyAcceleration(double currentPower,
                                     double targetPower,
                                     double maxChange) {

        if (currentPower == 0 && targetPower != 0) {
            return Math.signum(targetPower) *
                    Math.min(Math.abs(targetPower), START_POWER);
        }

        double difference = targetPower - currentPower;
        double change = Math.max(-maxChange, Math.min(difference, maxChange));

        return currentPower + change;
    }
    public void stop() {
        leftMotor.setPower(0);
        rightMotor.setPower(0);
        backMotor.setPower(0);

        currentLeftPower = 0.0;
        currentRightPower = 0.0;
        currentBackPower = 0.0;

        timer.reset();
    }
}
