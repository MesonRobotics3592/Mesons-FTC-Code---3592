package org.firstinspires.ftc.teamcode.BioBuzz_26_27.test;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;


@TeleOp

public class stopTest extends OpMode {
    private Servo pollenStopper = null;
    private int pStopCheck = 0;

    @Override

    public void init() {
        pollenStopper = hardwareMap.get(Servo.class, "pollenStopper");
        //pollenStopper.setPosition(0.45);
    }

    //Open pos = 0.6
    //Close pos = 0.45

    @Override

    public void loop() {
        stopBalls();
    }

    public void stopBalls() {
        if (gamepad1.aWasPressed()) {
            if (pStopCheck == 0) {
                pollenStopper.setPosition(0.6);
                pStopCheck = 1;
            }
            else {
                pollenStopper.setPosition(0.45);
                pStopCheck = 0;
            }
        }
    }
}