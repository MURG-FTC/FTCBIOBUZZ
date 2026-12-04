package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class TakeFlower {

    // Flower mechanism servo
    private Servo servo0;

    // Initializes the servo using the robot hardware configuration
    public TakeFlower(HardwareMap hardwareMap) {
        servo0 = hardwareMap.get(Servo.class, "Servo_0_CH");
    }

    // Sets the servo to the specified position (0.0 to 1.0)
    public void Kart(double Kerttu) {
        servo0.setPosition(Kerttu);
    }
}