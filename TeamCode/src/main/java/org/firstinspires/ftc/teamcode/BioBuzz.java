package org.firstinspires.ftc.teamcode; // Package location (EST-Korea, 2026)

/*

   \|\||
 -' ||||/
/7   |||||/
/    |||||||/`-.____________
\-' |||||||||               `-._
 -|||||||||||               |` -`.
  ||||||               \   |   `\\
   |||||\  \______...---\_  \    \\
      |  \  \           | \  |    ``-.__--.
      |  |\  \         / / | |       ``---'
    _/  /_/  /      __/ / _| |
   (,__/(,__/      (,__/ (,__/
         LÕVI
       EI JAKSA
         ENAM

*/

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mainModules.BallIntake;
import org.firstinspires.ftc.teamcode.mainModules.TakeFlower;
import org.firstinspires.ftc.teamcode.mainModules.TurretTesting;
import org.firstinspires.ftc.teamcode.mainModules.MoveRobot;
import static org.firstinspires.ftc.teamcode.mainModules.MoveRobot.DriveGear;

// Registers BioBuzz as a driver-controlled OpMode
@TeleOp(name = "BioBuzz")
public class BioBuzz extends LinearOpMode {

    // Previous bumper states used to detect individual button presses
    private boolean LastRightBumper = false;
    private boolean LastLeftBumper = false;

    private boolean LastAPressed = false;
    private boolean measuringRPM = false;

    // Current drive gear (1 = LOW, 2 = MEDIUM, 3 = HIGH)
    private int gear = 1;

    // Robot hardware modules
    private MoveRobot driveBase;
    private TurretTesting turret;
    private TakeFlower take;
    private BallIntake intake;

    // Current activation states of the robot mechanisms
    private boolean TurretOn = false;
    private boolean IntakeOn = false;
    private boolean takeOn = false;

    // Previous button states used for toggle controls
    private boolean LastXPressed = false;
    private boolean LastYPressed = false;
    private boolean LastBPressed = false;

    @Override
    public void runOpMode() {

        // Initializes all robot hardware modules
        turret = new TurretTesting(hardwareMap);
        driveBase = new MoveRobot(hardwareMap);
        intake = new BallIntake(hardwareMap);
        take = new TakeFlower(hardwareMap);

        // Waits for the start command from the Driver Station
        waitForStart();

        // Main control loop
        while (opModeIsActive()) {

            // Reads movement inputs from the second gamepad
            double drive = -gamepad2.left_stick_y;
            double strafe = gamepad2.left_stick_x;
            double turning = gamepad2.right_stick_x;

            // Shifts up one gear when the right bumper is pressed
            if (gamepad2.right_bumper && !LastRightBumper && gear < 3) {
                gear += 1;
            }

            // Shifts down one gear when the left bumper is pressed
            if (gamepad2.left_bumper && !LastLeftBumper && gear > 1) {
                gear -= 1;
            }

            // Selects the speed configuration based on the current gear
            DriveGear currentDriveGear = DriveGear.LOW;

            if (gear == 1) {
                currentDriveGear = DriveGear.LOW;
            }
            if (gear == 2) {
                currentDriveGear = DriveGear.MEDIUM;
            }
            if (gear == 3) {
                currentDriveGear = DriveGear.HIGH;
            }

            // Updates drivetrain movement using the selected gear
            driveBase.move(drive, strafe, turning, currentDriveGear);

            // Reads mechanism control buttons from the first gamepad
            boolean currentXPressed = gamepad1.x;
            boolean currentYPressed = gamepad1.y;
            boolean currentBPressed = gamepad1.b;
            boolean currentAPressed = gamepad1.a;

            // Toggles the flower mechanism when B is pressed
            if (currentBPressed && !LastBPressed) {
                takeOn = !takeOn;
            }

            // Sets the flower mechanism servo position
            if (takeOn) {
                take.Kart(1.0);
            } else {
                take.Kart(0);
            }

            // Toggles the turret when X is pressed
            if (currentXPressed && !LastXPressed) {
                TurretOn = !TurretOn;
            }

            // Runs or stops the turret motors
            if (TurretOn) {
                turret.spin(1.0);
            } else {
                turret.spin(0);
            }

            // Starts a new RPM measurement
            if (currentAPressed && !LastAPressed && TurretOn) {
                turret.resetRPMStats();
                measuringRPM = true;
            }

            // Updates RPM statistics while measurement is active
            if (measuringRPM && TurretOn) {
                turret.updateRPMStats();
            }

// Stops measuring when the turret is turned off
            if (!TurretOn) {
                measuringRPM = false;
            }

            // Toggles the ball intake when Y is pressed
            if (currentYPressed && !LastYPressed) {
                IntakeOn = !IntakeOn;
            }

            // Runs or stops the ball intake motor
            if (IntakeOn) {
                intake.ballsucker(1.0);
            } else {
                intake.ballsucker(0);
            }

            // Stores button states for the next control loop
            // Prevents repeated toggling while holding a button
            LastRightBumper = gamepad2.right_bumper;
            LastLeftBumper = gamepad2.left_bumper;
            LastXPressed = currentXPressed;
            LastYPressed = currentYPressed;
            LastBPressed = currentBPressed;
            LastAPressed = currentAPressed;

            // Displays the current drive gear on the Driver Station
            telemetry.addData("Gear", gear);
            telemetry.addData("Left Motor Velocity", driveBase.getLeftVelocity());
            telemetry.addData("Right Motor Velocity", driveBase.getRightVelocity());
            telemetry.addData("Back Motor Velocity", driveBase.getBackVelocity());
            telemetry.addData("Motor 4 RPM", turret.getMotor4RPM());
            telemetry.addData("Motor 5 RPM", turret.getMotor5RPM());
            telemetry.addData("Average RPM", turret.getAverageRPM());

            if (Double.isFinite(turret.getMinRPM())) {
                telemetry.addData("Max RPM", turret.getMaxRPM());
                telemetry.addData("Min RPM", turret.getMinRPM());
                telemetry.addData("RPM Drop", turret.getRPMDrop());
            }

            telemetry.addData("Measuring RPM", measuringRPM);
            telemetry.update();
        }

        // Stops all motors when the OpMode ends
        driveBase.stop();
        turret.spin(0);
        intake.ballsucker(0);

        // Returns the flower mechanism to its default position
        take.Kart(0);
    }
}