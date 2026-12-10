package org.firstinspires.ftc.teamcode.pedro.Subsystems;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad2;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class DriveTrain {
    private DcMotor flm;
    private DcMotor frm;
    private DcMotor blm;
    private DcMotor brm;
    private DcMotor inta;
    private DcMotor ki;
    private IMU imu;

    private double speedLimit = 0.8;
    private double drive = 0;
    private double rotate = 0;
    private double strafe = 0;
    private double yawAngle = 0;
    private boolean ifGamepadUp = true;
    private Follower follower;


    public DriveTrain(HardwareMap hardwareMap, Follower follower){
        this.follower = follower;
        flm = hardwareMap.get(DcMotor.class, "frontLeftMotor");
        frm = hardwareMap.get(DcMotor.class, "frontRightMotor");
        blm = hardwareMap.get(DcMotor.class, "backLeftMotor");
        brm = hardwareMap.get(DcMotor.class, "backRightMotor");
//        inta = hardwareMap.get(DcMotor.class,"intakeMotor");
//        ki = hardwareMap.get(DcMotor.class,"kickMotor");
        flm.setDirection(DcMotorSimple.Direction.REVERSE);
        blm.setDirection(DcMotorSimple.Direction.REVERSE);
//        inta.setDirection(DcMotorSimple.Direction.REVERSE);
//        ki.setDirection(DcMotorSimple.Direction.REVERSE);
        flm.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frm.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        blm.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        brm.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//        inta.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
//        ki.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        flm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        blm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        brm.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        inta.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//        ki.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // IMU wth wilted rose emoji
//        imu = hardwareMap.get(IMU.class, "REVimu");

//        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
//                RevHubOrientationOnRobot.LogoFacingDirection.UP;
//        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
//                RevHubOrientationOnRobot.UsbFacingDirection.RIGHT; // MAYBE CHANGE BACK TO FORWARD IF IT BREAKS ANYTHING
//        RevHubOrientationOnRobot orientationOnRobot =
//                new RevHubOrientationOnRobot(logoDirection, usbDirection);
//        IMU.Parameters parameters = new IMU.Parameters(orientationOnRobot);
//        imu.initialize(parameters);
//        imu.resetYaw();

    }


    public void drive(Gamepad gamepad1){
        // Press dpadUp to set ZERO ANGLE!
        follower.update();
        if (gamepad1.dpadUpWasPressed()){
//            imu.resetYaw();
            Pose currentPose = follower.pose();
            follower.setPose(new Pose(currentPose.x(), currentPose.y(), 0));
            ifGamepadUp = true;
        }
        else{
            ifGamepadUp = false;
        }

        // turbo/slow button, slowwwwwwwwwww fasttttttt
        // max
        if (gamepad1.rightBumperWasPressed()){
            if (speedLimit == 1.0) speedLimit = 0.8;
            else speedLimit = 1.0;
        }
        // min
        else if (gamepad1.leftBumperWasPressed()){
            if (speedLimit == 0.4) speedLimit = 0.8;
            else speedLimit = 0.4;

        }
        // mid

         //   if (gamepad1.yWasPressed()){
         //       if (ki.getPower() == 1.0){
           //         ki.setPower(0);
         //           inta.setPower(0);
         //       }
          //      else{
           //         ki.setPower(0.5);
             //       inta.setPower(0.5);
               // }
           // }


        // get the values from the controller
        if (Math.abs(gamepad1.left_stick_y) > .05) drive = -1 * gamepad1.left_stick_y;
        else drive = 0;

        if (Math.abs(gamepad1.right_stick_x) > .05) rotate = gamepad1.right_stick_x;
        else rotate = 0;

        if (Math.abs(gamepad1.left_stick_x) > .05) strafe = gamepad1.left_stick_x;
        else strafe = 0;



        // field oriented control!
//        yawAngle = -1 * imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        yawAngle = -1*(follower.pose().heading());
        double sinTemp = Math.sin(yawAngle);
        double cosTemp = Math.cos(yawAngle);
        double fieldX = strafe * cosTemp - drive * sinTemp;
        double fieldY = strafe * sinTemp + drive * cosTemp;
        double flp = fieldY + fieldX + rotate;
        double frp = fieldY - fieldX - rotate;
        double blp = fieldY - fieldX + rotate;
        double brp = fieldY + fieldX - rotate;

        // find total. divide if over 1. normalizeeeee
        double tempMax = Math.max(1, Math.abs(flp));
        tempMax = Math.max(tempMax, Math.abs(frp));
        tempMax = Math.max(tempMax, Math.abs(blp));
        tempMax = Math.max(tempMax, Math.abs(brp));

        // adjust according to speed limit, SPINNNNNNN!!!!!!!!!!
        flm.setPower(flp / tempMax * speedLimit);
        frm.setPower(frp / tempMax * speedLimit);
        blm.setPower(blp / tempMax * speedLimit);
        brm.setPower(brp / tempMax * speedLimit);

//        if (yawAngle == 0){
//            yawAngle = yawAngle + 0.00001;
//            if (yawAngle == 0)
//        }




    }
//    public void resetIMU(){
//        imu.resetYaw();
//    }
    public double sendYawAngle(){
        return yawAngle;
    }
    public boolean sendDpadUpWasPressed(){
        return ifGamepadUp;
    }



}