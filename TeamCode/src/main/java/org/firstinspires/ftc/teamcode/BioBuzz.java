package org.firstinspires.ftc.teamcode; //place where the code is located (EST-korea, 2026)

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

@TeleOp(name = "BioBuzz")
public class BioBuzz extends LinearOpMode {

    private boolean LastRightBumper = false;
    private boolean LastLeftBumper = false;
    private int gear = 1;
    private MoveRobot driveBase;
    private TurretTesting turret;
    private TakeFlower take;

    private BallIntake intake;
    private boolean TurretOn = false;
    private boolean IntakeOn = false;
    private boolean takeOn = false;

    private boolean LastXPressed = false;
    private boolean LastYPressed = false;

    private boolean LastBPressed = false;

    @Override
    public void runOpMode() {

        turret = new TurretTesting(hardwareMap);
        driveBase = new MoveRobot(hardwareMap);
        intake = new BallIntake(hardwareMap);
        take = new TakeFlower(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {
            double drive = -gamepad2.left_stick_y;
            double strafe = gamepad2.left_stick_x;
            double turning = gamepad2.right_stick_x;

            if (gamepad2.right_bumper && !LastRightBumper && gear < 3) {
                gear += 1;
            }
            if (gamepad2.left_bumper && !LastLeftBumper && gear > 1) {
                gear -= 1;
            }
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

            driveBase.move(drive, strafe, turning, currentDriveGear);
            boolean currentXPressed = gamepad1.x;
            boolean currentYPressed = gamepad1.y;
            boolean currentBPressed = gamepad1.b;

            if (currentBPressed && !LastBPressed) {
                takeOn = !takeOn;
            }
            if (takeOn) {
                take.Kart(1.0);
            } else {
                take.Kart(0);
            }

            if (currentXPressed && !LastXPressed) {
                TurretOn = !TurretOn;
            }
                if (TurretOn) {
                turret.spin(1.0);
            } else {
                turret.spin(0);
            }

            if (currentYPressed && !LastYPressed) {
                IntakeOn = !IntakeOn;
            }
            if (IntakeOn) {
                intake.eat(1.0);
            } else {
                intake.eat(0);
            }



            LastRightBumper = gamepad2.right_bumper;
            LastLeftBumper = gamepad2.left_bumper;
            LastXPressed = currentXPressed;
            LastYPressed = currentYPressed;
            LastBPressed = currentBPressed;
            telemetry.addData("Gear", gear);
            telemetry.update();
        }
        driveBase.move(0, 0, 0, DriveGear.LOW);
        turret.spin(0);
        intake.eat(0);
        take.Kart(0);
    }
}