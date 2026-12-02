package org.firstinspires.ftc.teamcode.mainModules;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.HardwareMap;
public class TakeFlower {

    private Servo servo0;
    public TakeFlower(HardwareMap hardwareMap) {
        servo0 = hardwareMap.get(Servo.class, "Servo_0_CH");
    }
    public void Kart(double Kerttu) {
        servo0.setPosition(Kerttu);
    }
}
