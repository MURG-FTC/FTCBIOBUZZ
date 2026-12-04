package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

public class MoveRobot {

    // Drive gears with movement and turning speed limits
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

    // Drivetrain motors
    private DcMotorEx leftMotor;
    private DcMotorEx rightMotor;
    private DcMotorEx backMotor;

    // Current motor power values
    private double currentLeftPower = 0.0;
    private double currentRightPower = 0.0;
    private double currentBackPower = 0.0;

    // Maximum initial motor power when starting from zero
    private static final double START_POWER = 0.3;

    // Maximum motor power change per second
    private static final double ACCELERATION = 2.5;
    // Maximum target motor velocity in encoder ticks per second
    private static final double MAX_VELOCITY = 2000.0;

    // Measures time between movement updates
    private final ElapsedTime timer = new ElapsedTime();

    // Initializes motors using the robot hardware configuration
    public MoveRobot(HardwareMap hardwareMap) {
        leftMotor = hardwareMap.get(DcMotorEx.class, "Motor_0_CH");
        rightMotor = hardwareMap.get(DcMotorEx.class, "Motor_1_CH");
        backMotor = hardwareMap.get(DcMotorEx.class, "Motor_2_CH");

        // Enables encoder-based velocity control
        leftMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    // Controls forward, backward, sideways and rotational movement
    public void move(double drive, double strafe, double turning,
                     DriveGear driveGear) {

        // Deadzone to prevent unintended joystick movement
        if (Math.abs(drive) < 0.05 &&
                Math.abs(strafe) < 0.05 &&
                Math.abs(turning) < 0.05) {

            stop();
            return;
        }

        // Calculates elapsed time, limited to 0.05 seconds
        double dt = Math.min(timer.seconds(), 0.05);
        timer.reset();

        // Calculates the maximum allowed power change per update
        double maxChange = dt * ACCELERATION;

        // Calculates target motor powers based on movement
        // inputs and the selected drive gear
        double leftPower = turning * driveGear.turnSpeed
                + drive * driveGear.maxSpeed;

        double rightPower = turning * driveGear.turnSpeed
                - drive * driveGear.maxSpeed;

        double backPower = turning * driveGear.turnSpeed
                - strafe * driveGear.maxSpeed;

        // Finds the highest absolute motor power
        double maxPower = Math.max(
                Math.abs(backPower),
                Math.max(Math.abs(leftPower), Math.abs(rightPower))
        );

        // Normalizes motor powers to stay within the -1 to 1 range
        double max = Math.max(maxPower, 1.0);

        // Applies smooth acceleration to the left motor
        currentLeftPower = applyAcceleration(
                currentLeftPower,
                leftPower / max,
                maxChange
        );

        // Applies smooth acceleration to the right motor
        currentRightPower = applyAcceleration(
                currentRightPower,
                rightPower / max,
                maxChange
        );

        // Applies smooth acceleration to the back motor
        currentBackPower = applyAcceleration(
                currentBackPower,
                backPower / max,
                maxChange
        );

        // Sends the calculated power values to the motors
        leftMotor.setVelocity(currentLeftPower * MAX_VELOCITY);
        rightMotor.setVelocity(currentRightPower * MAX_VELOCITY);
        backMotor.setVelocity(currentBackPower * MAX_VELOCITY);
    }

    // Gradually adjusts motor power towards the target value
    private double applyAcceleration(double currentPower,
                                     double targetPower,
                                     double maxChange) {

        // Applies initial power when starting from zero
        // without exceeding the target power
        if (currentPower == 0 && targetPower != 0) {
            return Math.signum(targetPower) *
                    Math.min(Math.abs(targetPower), START_POWER);
        }

        // Calculates the difference between current and target power
        double difference = targetPower - currentPower;

        // Limits power changes for smooth acceleration and deceleration
        double change = Math.max(
                -maxChange,
                Math.min(difference, maxChange)
        );

        // Returns the updated motor power
        return currentPower + change;
    }
    // Returns the actual velocity of the left motor in ticks per second
    public double getLeftVelocity() {
        return leftMotor.getVelocity();
    }
    // Returns the actual velocity of the right motor in ticks per second
    public double getRightVelocity() {
        return rightMotor.getVelocity();
    }
    // Returns the actual velocity of the back motor in ticks per second
    public double getBackVelocity() {
        return backMotor.getVelocity();
    }
    // Immediately sets all motor powers to zero
    public void stop() {
        leftMotor.setVelocity(0);
        rightMotor.setVelocity(0);
        backMotor.setVelocity(0);

        // Resets stored motor power values
        currentLeftPower = 0.0;
        currentRightPower = 0.0;
        currentBackPower = 0.0;

        // Resets the acceleration timer
        timer.reset();
    }
}