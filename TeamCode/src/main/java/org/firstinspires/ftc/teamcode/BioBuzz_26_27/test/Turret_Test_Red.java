package org.firstinspires.ftc.teamcode.BioBuzz_26_27.test;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;
import com.qualcomm.hardware.limelightvision.LLResultTypes;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;


@TeleOp
@Disabled

public class Turret_Test_Red extends OpMode {
    private DcMotor back_right = null;
    private DcMotor front_left = null;
    private DcMotor front_right = null;
    private DcMotor back_left = null;
    private DcMotor intake = null;
    private DcMotorEx pollenLauncher = null;
    private DcMotor channel = null;

    private double speedMod = 1;

    private double deadzone = 0.1;
    //Pollen Launcher Variables
    private Servo pollenStopper = null;
    private Servo pollenLauncherVert = null;
    private Servo pollenLauncherHoriz = null;
    private boolean pollenLauncherState = false;
    private boolean lastPollenLauncherState = false;
    private boolean currPollenLauncherState = false;
    //pidf variables
    public double highVelocity = 1200;
    public double lowVelocity = 732;
    public double curTargetVelocity = highVelocity;
    public double F = 8.75;
    public double P = 200;
    double[] stepSizes = {10.0, 1.0, 0.1, 0.001, 0.0001};
    int stepIndex = 0;

    //autoaim vars
    private static final double MAX_POS = 0.75;
    private static final double MIN_POS = 0.25;
    private double kP = 0.01;
    private double servoPos = 0.5;
    private static final double TURRET_SIGN = -1.0;
    private static final double TURRET_DEG_PER_SERVO_UNIT = 54.0;
    private static final double TX_DEADBAND_DEG = 0.75;
    private static final double MAX_STEP_PER_FRAME = 0.02;
    private boolean hasTarget = false;
    private double targetTx = 0;
    private int chosenTagId = 0;
    private double lastHeading = 0;

    //Channel Variables
    private boolean channelState = false;
    private boolean lastChannelState = false;
    private boolean currChannelState = false;

    //Intake Variables
    private boolean intakeState = false;
    private boolean lastIntakeState = false;
    private boolean currIntakeState = false;

    //limelight vars
    private Limelight3A limelight;
    private IMU imu;



    @Override

    public void init() {
        front_left = hardwareMap.get(DcMotor.class, "lf");
        front_right = hardwareMap.get(DcMotor.class, "rf");
        back_left = hardwareMap.get(DcMotor.class, "lr");
        back_right = hardwareMap.get(DcMotor.class, "rr");
        intake = hardwareMap.get(DcMotor.class, "intake");
        channel = hardwareMap.get(DcMotor.class, "channel");
        pollenLauncher = hardwareMap.get(DcMotorEx.class, "pollenLauncher");
        pollenLauncher.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.UP, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);
        imu.initialize((new IMU.Parameters(revHubOrientationOnRobot)));
        pollenStopper = hardwareMap.get(Servo.class, "pollenStopper");
        pollenLauncherVert = hardwareMap.get(Servo.class, "pollenLauncherVert");
        pollenLauncherHoriz = hardwareMap.get(Servo.class, "pollenLauncherHoriz");

        //telemetry.addData("Stopper position: ", pollenStopper.getPosition());
        telemetry.addData("Strafe position", back_left.getCurrentPosition());
        telemetry.addData("Left position", front_left.getCurrentPosition());
        telemetry.addData("Right position", back_right.getCurrentPosition());
        telemetry.update();

        //actions on init
        pollenStopper.setPosition(0.40);
        pollenLauncherHoriz.setPosition(0.5);
        limelight.setPollRateHz(100);
        lastHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
        pollenLauncher.setPIDFCoefficients(DcMotorEx.RunMode.RUN_USING_ENCODER, pidfCoefficients);
    }

    @Override

    public void start(){
        limelight.start();
    }
    @Override

    public void loop() {
        //Driving
        double drive = -1 * gamepad1.left_stick_y;
        double strafe = -gamepad1.right_stick_x;
        double twist = -gamepad1.left_stick_x;


        double[] speeds = {
                -1 * (drive - strafe - twist) * speedMod, //Front Left
                -(-drive - strafe - twist) * speedMod, //Front Right
                (-drive + strafe - twist) * speedMod, //Back Left
                (drive + strafe - twist) * speedMod //Back Right
        };
        double max = Math.abs(speeds[0]);
        for (int i = 0; i < speeds.length; i++) {
            if (max < Math.abs(speeds[i])) max = Math.abs(speeds[i]);
        }
        if (max > 1) {
            for (int i = 0; i < speeds.length; i++) speeds[i] /= max;
        }


        //Motors
        front_left.setPower(speeds[0]);
        front_right.setPower(speeds[1]);
        back_left.setPower(speeds[2]);
        back_right.setPower(speeds[3]);
        front_left.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        front_right.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        back_left.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        back_right.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        pollenLauncher.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        front_left.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        back_left.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        front_right.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        back_right.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        pollenLauncher.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        limelight.updateRobotOrientation(orientation.getYaw());

        //Methods
        //launcherTick();
        launcherTick2();
        intakeTick();
        telemetryThing();
        channelTick();
        stopBalls();
        autoAim();
    }

    /*public void launcherTick() {
        currPollenLauncherState = gamepad1.right_trigger > 0.5;
        if(currPollenLauncherState && !lastPollenLauncherState){
            pollenLauncherState = !pollenLauncherState;
        }
        lastPollenLauncherState = currPollenLauncherState;
        if(pollenLauncherState) {
            telemetry.addData("This is being called", "This is being called");
            pollenLauncher.setVelocity(6000);
        } else {
            pollenLauncher.setVelocity(0.0);
        }
    }
    */
    public void launcherTick2() {
        /*
        if(gamepad1.yWasPressed()){
            if(curTargetVelocity == highVelocity){
                curTargetVelocity = lowVelocity;
            } else {
                curTargetVelocity = highVelocity;
            }
        }
        if(gamepad1.xWasPressed()){
            stepIndex = (stepIndex+1) % stepSizes.length;
        }
        if(gamepad1.dpadLeftWasPressed()){
            F -= stepSizes[stepIndex];
        }
        if(gamepad1.dpadRightWasPressed()){
            F += stepSizes[stepIndex];
        }
        if(gamepad1.dpadDownWasPressed()){
            P -= stepSizes[stepIndex];
        }
        if(gamepad1.dpadUpWasPressed()){
            P += stepSizes[stepIndex];
        }
        */
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
        pollenLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        pollenLauncher.setVelocity(curTargetVelocity);
        double curVelocity = pollenLauncher.getVelocity();
        double error = curTargetVelocity - curVelocity;

        telemetry.addData("Target Velocity", curTargetVelocity);
        telemetry.addData("Current Velocity", "%2f", curVelocity);
        telemetry.addData("Error", "%2f",  error);
        //telemetry.addData("Tuning P", "%4f (D-pad U/D",P);
        //telemetry.addData("Tuning F", "%4f (D-pad L/R",F);
        //telemetry.addData("Step Size", "%4f (B button)", stepSizes[stepIndex]);


    }

    public void channelTick(){
        currChannelState = gamepad1.aWasPressed();
        if(currChannelState && !lastChannelState){
            channelState = !channelState;
        }
        lastChannelState = currChannelState;
        if(channelState) {
            channel.setPower(1.0);
        } else {
            channel.setPower(0.0);
        }
    }

    public void intakeTick() {
        currIntakeState = gamepad1.left_trigger > 0.5;
        if(currIntakeState && !lastIntakeState){
            intakeState = !intakeState;
        }
        lastIntakeState = currIntakeState;
        if(intakeState) {
            intake.setPower(1.0);
        } else {
            intake.setPower(-1.0);
        }

    }

    public void stopBalls(){
        if(gamepad1.bWasPressed()){
            pollenStopper.setPosition(0.6);
        }
        if(gamepad1.bWasReleased()){
            pollenStopper.setPosition(0.40);
        }
    }

    public void autoAim(){
        LLResult Result = limelight.getLatestResult();
        hasTarget = false;
        telemetry.addData("Tag ID", chosenTagId);
        telemetry.addData("Target X (tx)", hasTarget ? targetTx : 0.0);
        telemetry.addData("Servo pos", servoPos);
        telemetryThing();
        telemetry.update();
        boolean useAltPipeline = false;
        if (gamepad2.bWasPressed()) {
            useAltPipeline = !useAltPipeline;
            limelight.pipelineSwitch(useAltPipeline ? 4 : 3);
        }
        hasTarget = false;
        targetTx = 0;
        telemetry.addData("change check", useAltPipeline);
        if (Result != null && Result.isValid()) {
            for (LLResultTypes.FiducialResult tag : Result.getFiducialResults()) {
                if (tag.getFiducialId() == 32 || tag.getFiducialId() == 35) {
                    targetTx = tag.getTargetXDegrees();
                    chosenTagId = tag.getFiducialId();
                    hasTarget = true;
                    break;
                }
            }
            /*if(hasTarget && (gamepad1.right_stick_x > 0.1 || gamepad1.right_stick_x < -0.1)){
                double currentHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
                double deltaHeading = currentHeading - lastHeading;
                lastHeading = currentHeading;
                if(deltaHeading > 180) {
                    deltaHeading -= 360;
                } else if(deltaHeading < -180){
                    deltaHeading+= 360;
                }
                double DEG_PER_POS = 360.0;
                double targetPos = 0;
                double diffKP = 0.02;
                targetPos += deltaHeading / DEG_PER_POS;
                targetPos +=(targetTx*diffKP)/DEG_PER_POS;
                targetPos = Range.clip(targetPos, MIN_POS, MAX_POS);
                pollenLauncherHoriz.setPosition(targetPos);
            }
             */
            if (hasTarget && Math.abs(targetTx) > TX_DEADBAND_DEG) {
                double error = Math.abs(targetTx);
                double x;
                if (error <= 3.0) {
                // At 3 degrees or closer, lock X to its max (lowest kp)
                    x = 2700.0;
                } else if (error >= 27.5) {
                // At 27.5 degrees or further, lock X to its min (highest kp)
                    x = 540.0;
                } else {
                    // Scale X linearly between 54 (at 27.5 deg) and 270 (at 3 deg)
                    x = 540.0 + (88.16 * (27.5 - error));
                }
                kP = 27.5 / x;
                double rawAdjust = TURRET_SIGN * (targetTx / TURRET_DEG_PER_SERVO_UNIT) * kP;
                double clampedAdjust = Range.clip(rawAdjust, -MAX_STEP_PER_FRAME, MAX_STEP_PER_FRAME);
                servoPos = Range.clip(servoPos + clampedAdjust, MIN_POS, MAX_POS);
                pollenLauncherHoriz.setPosition(servoPos);
            }
        }
    }




    public void telemetryThing() {
        //telemetry.addData("Strafe position", back_left.getCurrentPosition());
        //telemetry.addData("Left position", front_left.getCurrentPosition());
        //telemetry.addData("Right position", back_right.getCurrentPosition());
        telemetry.update();
    }
}