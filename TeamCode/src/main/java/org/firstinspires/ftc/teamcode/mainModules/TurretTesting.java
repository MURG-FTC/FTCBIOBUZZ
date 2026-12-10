package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

public class TurretTesting {

    public enum ShooterState {
        IDLE,
        SPINNING_UP,
        READY,
        RECOVERY
    }

    private ShooterState state = ShooterState.IDLE;
    // Turret mechanism motors
    private DcMotorEx motor4;
    private DcMotorEx motor5;

    private final ElapsedTime stableTimer = new ElapsedTime();
    private boolean stabilityStarted = false;


    // Stores the highest and lowest measured RPM

    private double LeftMaxRPM = 0.0;
    private double LeftMinRPM = Double.POSITIVE_INFINITY;

    private double RightMaxRPM = 0.0;
    private double RightMinRPM = Double.POSITIVE_INFINITY;

    private double leftBeforeDropRPM = 0.0;
    private double rightBeforeDropRPM = 0.0;

    private double lastLeftRPMDrop = 0.0;
    private double lastRightRPMDrop = 0.0;

    private double currentTargetRPM = 0.0;
    // Encoder ticks per motor revolution
    private static final double TICKS_PER_REVOLUTION = 28.0;

    private static final double TARGET_RPM = 5500.0;
    private static final double REQUIRED_RPM = 3200.0;

    private static final double DROP_THRESHOLD_RPM = 200.0;
    private static final double RECOVERY_TOLERANCE_RPM = 100.0;
    private static final double STABLE_TIME_MS = 300.0;

    private static final double GEAR_RATIO = 84.0 / 29.0;
    private final ElapsedTime recoveryTimer = new ElapsedTime();
    private double recoveryTimeMs = 0.0;

    // Returns the current RPM of motor 4
    public double getMotor4RPM() {
        return Math.abs(motor4.getVelocity()) * 60 / TICKS_PER_REVOLUTION;
    }

    public double getMotor5RPM() {
        return Math.abs(motor5.getVelocity()) * 60 / TICKS_PER_REVOLUTION;
    }

    public double getMotor4OutputRPM() {
        return getMotor4RPM() / GEAR_RATIO;
    }
    public double getMotor5OutputRPM() {
        return getMotor5RPM() / GEAR_RATIO;
    }

    public double getAverageOutputRPM() {
        return (getMotor4OutputRPM() + getMotor5OutputRPM()) / 2.0;
    }

    public double getLastLeftOutputRPMDrop() {
        return lastLeftRPMDrop / GEAR_RATIO;
    }

    public double getLastRightOutputRPMDrop() {
        return lastRightRPMDrop / GEAR_RATIO;
    }

    public boolean isAtSpeed() {
        return getMotor4RPM() >= REQUIRED_RPM
                && getMotor5RPM() >= REQUIRED_RPM;
    }

    // Returns the average RPM of both motors
    public double getAverageRPM() {
        return (getMotor4RPM() + getMotor5RPM()) / 2.0;
    }

    // Resets the recorded RPM statistics
    public void resetRPMStats() {

        // Left motor statistics
        LeftMaxRPM = 0.0;
        LeftMinRPM = Double.POSITIVE_INFINITY;

        // Right motor statistics
        RightMaxRPM = 0.0;
        RightMinRPM = Double.POSITIVE_INFINITY;
    }
    // Initializes both motors using the robot hardware configuration
    public TurretTesting(HardwareMap hardwareMap) {
        motor4 = hardwareMap.get(DcMotorEx.class, "Motor_0_EH");
        motor5 = hardwareMap.get(DcMotorEx.class, "Motor_1_EH");
        motor4.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motor5.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    // Controls the speed and direction of both motors
    public void spin(double rpm) {
        if (rpm != currentTargetRPM) {
            stabilityStarted = false;
            state = ShooterState.SPINNING_UP;
        }
        currentTargetRPM = rpm;
        if (rpm > 0 && state == ShooterState.IDLE) {
            state = ShooterState.SPINNING_UP;
        } else if (rpm == 0) {
            state = ShooterState.IDLE;
            stabilityStarted = false;
        }
        double velocity = rpm * TICKS_PER_REVOLUTION / 60;
        // Runs the motors in opposite directions
        motor4.setVelocity(-velocity);
        motor5.setVelocity(velocity);
    }

    public void spin(boolean spinning) {
        if (spinning) {
            spin(TARGET_RPM);
        } else {
            spin(0);
        }
    }
    public double getRPMDifference() {
        return Math.abs(getMotor4RPM() - getMotor5RPM());
    }

    public void updateRPMStats() {
        double leftRPM = getMotor4RPM();
        double rightRPM = getMotor5RPM();

        // Left motor statistics
        LeftMaxRPM = Math.max(LeftMaxRPM, leftRPM);
        LeftMinRPM = Math.min(LeftMinRPM, leftRPM);

        // Right motor statistics
        RightMaxRPM = Math.max(RightMaxRPM, rightRPM);
        RightMinRPM = Math.min(RightMinRPM, rightRPM);

    }

    private boolean isStable() {
        return Math.abs(getMotor4RPM() - currentTargetRPM) <= RECOVERY_TOLERANCE_RPM && Math.abs(getMotor5RPM() - currentTargetRPM) <= RECOVERY_TOLERANCE_RPM;
    }
    public double getLeftRPMDrop() {
        return leftBeforeDropRPM - LeftMinRPM;
    }
    public double getRightRPMDrop() {
        return rightBeforeDropRPM - RightMinRPM;
    }
    public void updateState() {
        switch (state) {
            case IDLE:
                break;

            case SPINNING_UP:
                if (isStable()) {

                    if (!stabilityStarted) {
                        stableTimer.reset();
                        stabilityStarted = true;
                    }

                    if (stableTimer.milliseconds() >= STABLE_TIME_MS) {
                        leftBeforeDropRPM = getMotor4RPM();
                        rightBeforeDropRPM = getMotor5RPM();

                        state = ShooterState.READY;
                    }

                } else {
                    stabilityStarted = false;
                }
                break;

            case READY:
                if (isStable()) {
                    leftBeforeDropRPM = getMotor4RPM();
                    rightBeforeDropRPM = getMotor5RPM();
                }
                if (currentTargetRPM - getMotor4RPM() >= DROP_THRESHOLD_RPM  || currentTargetRPM - getMotor5RPM() >= DROP_THRESHOLD_RPM) {
                    resetRPMStats();

                    LeftMaxRPM = leftBeforeDropRPM;
                    RightMaxRPM = rightBeforeDropRPM;

                    state = ShooterState.RECOVERY;
                    recoveryTimer.reset();

                    updateRPMStats();
                }
                break;

            case RECOVERY:
                updateRPMStats();

                if (isStable()) {
                    recoveryTimeMs = recoveryTimer.milliseconds();

                    lastLeftRPMDrop = Math.max(0, getLeftRPMDrop());
                    lastRightRPMDrop = Math.max(0, getRightRPMDrop());

                    state = ShooterState.READY;
                }
                break;
        }
    }
    public double getLastLeftRPMDrop() {
        return lastLeftRPMDrop;
    }
    public double getLastRightRPMDrop() {
        return lastRightRPMDrop;
    }
    public double getRecoveryTimeMs() {
        return recoveryTimeMs;
    }
    public ShooterState getState() {
        return state;
    }
    public void stop() {
        spin(0);
    }
}