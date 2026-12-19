package org.firstinspires.ftc.teamcode.BioBuzz_26_27.Qual_3;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

@Autonomous

public class Up_Blue_Qual_3 extends OpMode {

    private Limelight3A limelight;

    //Motors
    private DcMotorEx front_left = null;
    private DcMotorEx front_right = null;
    private DcMotorEx back_right = null;
    private DcMotorEx back_left = null;
    private DcMotorEx intake = null;
    private DcMotorEx pollenLauncher = null;
    private DcMotorEx channel = null;

    //Servos
    private Servo pollenStopper = null;
    private Servo pollenLauncherHoriz = null;

    //Random vars
    int lf_pos, rf_pos, rr_pos, lr_pos;// i# is the pos of the motor
    int t0, t1, t2, t3;
    int tolerance = 6;
    private boolean shootCheck = false;
    private boolean channelCheck = false;
    private boolean intakeCheck = false;
    public double highVelocity = 1200;
    public double curTargetVelocity = highVelocity;
    public double F = 8.75;
    public double P = 200;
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

    @Override
    public void init() {
        shortInit();
    }

    @Override
    public void start() {
        //autoaim();
        pollenStopper.setPosition(0.40);
        pollenLauncherHoriz.setPosition(0.5);
        shoot();
        sleep(3000);
        shoot();
        drive(5);
        strafe(-45);
        drive(85);
        strafe(-5);
    }

    @Override
    public void loop(){
        //LEAVE BLANK
    }

    public void shortInit(){
        front_left = hardwareMap.get(DcMotorEx.class, "lf");//0
        front_right = hardwareMap.get(DcMotorEx.class, "rf");//1
        back_right = hardwareMap.get(DcMotorEx.class, "rr");//2
        back_left = hardwareMap.get(DcMotorEx.class, "lr");//3
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        pollenLauncher = hardwareMap.get(DcMotorEx.class, "pollenLauncher");
        channel = hardwareMap.get(DcMotorEx.class, "channel");
        pollenLauncher = hardwareMap.get(DcMotorEx.class, "pollenLauncher");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        pollenStopper = hardwareMap.get(Servo.class, "pollenStopper");
        pollenLauncherHoriz = hardwareMap.get(Servo.class, "pollenLauncherHoriz");

        front_left.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        front_right.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        back_right.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        back_left.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        channel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        front_left.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        front_right.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        back_right.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        back_left.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        pollenLauncher.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        channel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        front_left.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        front_right.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        back_right.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        back_left.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        pollenLauncher.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        channel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        front_left.setTargetPosition(front_left.getCurrentPosition());
        front_right.setTargetPosition(front_right.getCurrentPosition());
        back_right.setTargetPosition(back_right.getCurrentPosition());
        back_left.setTargetPosition(back_left.getCurrentPosition());
        intake.setTargetPosition(intake.getCurrentPosition());
        channel.setTargetPosition(channel.getCurrentPosition());
        pollenLauncher.setTargetPosition(pollenLauncher.getCurrentPosition());


        front_left.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        front_right.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        back_right.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        back_left.setMode(DcMotor.RunMode.RUN_TO_POSITION);


        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(5);
        limelight.start();

    }

    public void drive(int dist){
        dcPos();
        t0 = lf_pos - pulses(dist);
        t1 = rf_pos + pulses(dist);
        t2 = rr_pos + pulses(dist);
        t3 = lr_pos - pulses(dist);
        front_left.setTargetPosition(t0);
        front_right.setTargetPosition(t1);
        back_right.setTargetPosition(t2);
        back_left.setTargetPosition(t3);
        int notAbs = dist/Math.abs(dist);
        front_left.setVelocity(1500 * notAbs);
        front_right.setVelocity(-1500 * notAbs);
        back_right.setVelocity(1500 * notAbs);
        back_left.setVelocity(-1500 * notAbs);

        while((dist > 0) ? (lf_pos < t0 - tolerance || rf_pos < t1 - tolerance || rr_pos < t2 - tolerance || lr_pos < t3 - tolerance) : (lf_pos > t0 + tolerance || rf_pos > t1 + tolerance || rr_pos > t2 + tolerance || lr_pos > t3 + tolerance)){
            dcPos();
        }
        sleep(100);
    }

    public void twist(int deg){
        dcPos();
        int pulse = (int)(pulses(deg)/3.7);
        t0 = lf_pos - pulse;
        t1 = rf_pos - pulse;
        t2 = rr_pos - pulse;
        t3 = lr_pos - pulse;
        front_left.setTargetPosition(t0);
        front_right.setTargetPosition(t1);
        back_right.setTargetPosition(t2);
        back_left.setTargetPosition(t3);
        int notAbs = deg/Math.abs(deg);
        front_left.setVelocity(1500 * notAbs);
        front_right.setVelocity(1500 * notAbs);
        back_right.setVelocity(1500 * notAbs);
        back_left.setVelocity(1500 * notAbs);
        while((deg > 0) ? (lf_pos < t0 - tolerance || rf_pos > t1 + tolerance || rr_pos > t2 + tolerance || lr_pos < t3 - tolerance) : (lf_pos > t0 + tolerance || rf_pos < t1 - tolerance || rr_pos < t2 - tolerance || lr_pos > t3 + tolerance)){
            dcPos();
        }
        sleep(100);
    }

    public void strafe(int dist){
        dcPos();
        t0 = lf_pos - pulses(dist);
        t1 = rf_pos - pulses(dist);
        t2 = rr_pos + pulses(dist);
        t3 = lr_pos + pulses(dist);
        front_left.setTargetPosition(t0);
        front_right.setTargetPosition(t1);
        back_right.setTargetPosition(t2);
        back_left.setTargetPosition(t3);
        int notAbs = dist/Math.abs(dist);
        front_left.setVelocity(1500 * notAbs);
        front_right.setVelocity(1500 * notAbs);
        back_right.setVelocity(1500 * notAbs);
        back_left.setVelocity(1500 * notAbs);
        while((dist > 0) ? (lf_pos < t0 - tolerance || rf_pos > t1 + tolerance || rr_pos < t2 - tolerance || lr_pos > t3 + tolerance) : (lf_pos > t0 + tolerance || rf_pos < t1 - tolerance || rr_pos > t2 + tolerance || lr_pos < t3 - tolerance)){
            dcPos();
        }
        sleep(100);
    }

    public void shoot(){
        pollenLauncher.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        boolean check = true;
        if(check) {
            sleep(1000);
            intake.setVelocity(-5000);
            channel.setVelocity(5000);
            PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
            pollenLauncher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
            pollenLauncher.setVelocity(curTargetVelocity);
            double curVelocity = pollenLauncher.getVelocity();
            double error = curTargetVelocity - curVelocity;
            sleep(3000);
            pollenStopper.setPosition(0.6);
            sleep(3000);
            check = false;
        } else if(check == false){
            pollenLauncher.setVelocity(0);
            intake.setVelocity(0);
            channel.setVelocity(0);
            pollenStopper.setPosition(0.40);
            check = true;
        }
    }
    public void channelOn(){
        if(!channelCheck){
            channel.setPower(-1);
        } else {
            channel.setPower(0);
        }
    }

    public void intake(int dist){
        if(!intakeCheck) {
            intake.setPower(1);
            sleep(1000);
            intakeCheck = true;
        } else {
            intake.setPower(0);
            intakeCheck = false;
        }
    }
    /*
    public void autoAim(){
        LLResult Result = limelight.getLatestResult();
        hasTarget = false;
        telemetry.update();
        boolean useAltPipeline = false;
        if (!useAltPipeline) {
            useAltPipeline = !useAltPipeline;
            limelight.pipelineSwitch(useAltPipeline ? 6 : 5);
        }
        hasTarget = false;
        targetTx = 0;
        if (Result != null && Result.isValid()) {
            for (LLResultTypes.FiducialResult tag : Result.getFiducialResults()) {
                if (tag.getFiducialId() == 32 || tag.getFiducialId() == 35) {
                    targetTx = tag.getTargetXDegrees();
                    chosenTagId = tag.getFiducialId();
                    hasTarget = true;
                    break;
                }
            }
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
     */

    public void dcPos(){
        lf_pos = front_left.getCurrentPosition();
        rf_pos = front_right.getCurrentPosition();
        rr_pos = back_right.getCurrentPosition();
        lr_pos = back_left.getCurrentPosition();
    }

    public void sleep(long time){
        //Waits in milliseconds
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static int pulses(int dist){
        //dist in inches
        return((int)(dist / (Math.PI *  3.8) * 384.5));
    }
}