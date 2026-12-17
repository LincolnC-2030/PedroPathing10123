package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.hardware.motors.GoBILDA5201Series;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Light;
import com.qualcomm.robotcore.hardware.LightBlinker;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcontroller.external.samples.ConceptRevLED;
import org.firstinspires.ftc.teamcode.pedro.Subsystems.DriveTrain;
import org.firstinspires.ftc.teamcode.pedro.Subsystems.RGBIndicator;
import org.firstinspires.ftc.teamcode.pedro.Subsystems.Shooter;

@TeleOp(name = "Driver Control Field Oriented")
public class DriverControlFO extends OpMode {
    DriveTrain driveTrain;

    private enum DriveState{
        MANUAL,
        AUTO,
        DRIFTING
    }
    private DriveState currentState = DriveState.MANUAL;
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private Pose currentPose = poseFactory.of(0.0,0.0,0.0);
    private Pose shootingPose = poseFactory.of(0.0,0.0,0.0);
    private Pose turnPose = poseFactory.of(0.0,0.0,0.0);
    //private Pose driftPose = poseFactory.of(0.0,0.0,0.0);

    private double targetVelocity = 1200;
    private boolean shooting = false;
    private RGBIndicator rgb;

    private Shooter shooter;




    @Override
    public void init() {
        rgb = new RGBIndicator(hardwareMap);
        rgb.setZERO();
        follower = Constants.create(hardwareMap);
        follower.setPose(currentPose);
        follower.update();
        shooter = new Shooter(hardwareMap);
        driveTrain = new DriveTrain(hardwareMap, follower);
//        driveTrain.resetIMU();

    }

    @Override
    public void start() {

    }

    @Override
    public void loop() {
        rgb.setRAINBOW();
        follower.update();
        switch (currentState) {
            case MANUAL:
                driveTrain.drive(gamepad1);
                if (gamepad1.aWasPressed()){
                    if (gamepad1.left_trigger_pressed){
                        shootingPose = follower.pose();
                    }
                    else{
                        currentPose = follower.pose();
                        Path pathToShooter = line(currentPose,shootingPose).linear(currentPose,shootingPose);
                        follower.follow(pathToShooter);
                        currentState = DriveState.AUTO;
                    }
                }
                if (gamepad2.leftBumperWasPressed()) {
                    if (gamepad2.y) {
                        shooter.setIntake(.3);
                    }
                    else {
                        shooter.setIntake(.9);
                    }
                }
                if (gamepad2.leftBumperWasReleased()) shooter.setIntake(0);
                if (gamepad2.left_trigger_pressed) {
                    if (gamepad2.y) {
                        shooter.setIntake(-.3);
                    } else {
                        shooter.setIntake(-.9);
                    }
                }
                if (gamepad2.leftTriggerWasReleased()) shooter.setIntake(0);
                if (gamepad2.rightBumperWasPressed()) {
                    if (gamepad2.y) {
                        shooter.setKicker(.3);
                    } else {
                        shooter.setKicker(.9);
                    }
                }
                if (gamepad2.rightBumperWasReleased()) shooter.setKicker(0);
                if (gamepad2.rightTriggerWasPressed()){
                    if (gamepad2.y) {
                        shooter.setKicker(-.3);
                    }
                    else {
                        shooter.setKicker(-.9);
                    }
                }
                if (gamepad2.rightTriggerWasReleased()) shooter.setKicker(0);

//                if (gamepad1.bWasPressed()){
//                    currentPose = follower.pose();
//                    turnPose = poseFactory.of(currentPose.x()+0.0001, currentPose.y()+0.0001,follower.pose().heading()-180*-1);
//                    Path pathTurn = line(currentPose,turnPose).linear(currentPose,turnPose);
//                    follower.follow(pathTurn);
//                    currentState = DriveState.AUTO;
//                }
//                if (gamepad1.yWasPressed()){
//                    currentState = DriveState.DRIFTING;
//                }
                if (gamepad2.aWasPressed()){
                    shooting = true;
                }

                if (shooting){
                    shooter.setVelocity(targetVelocity, true);
                }
                if (gamepad2.bWasPressed()){
                    shooter.setVelocity(0, false);
                    shooting = false;
                }
                if (gamepad2.dpadUpWasPressed()){
                    targetVelocity = targetVelocity + 25;
                    if (shooting) {
                        shooter.setVelocity(targetVelocity, true);
                    }

                }
                if (gamepad2.dpadDownWasPressed()){
                    targetVelocity = targetVelocity - 25;
                    if (shooting) {
                        shooter.setVelocity(targetVelocity, true);
                    }

                }
                if (gamepad2.dpadLeftWasPressed()){
                    targetVelocity = targetVelocity - 100;
                    if (shooting) {
                        shooter.setVelocity(targetVelocity, true);
                    }

                }
                if (gamepad2.dpadRightWasPressed()){
                    targetVelocity = targetVelocity + 100;
                    if (shooting) {
                        shooter.setVelocity(targetVelocity, true);
                    }

                }
                if (gamepad2.xWasPressed()){
                    shooter.pushThatPollen(0);
                }

                break;
            case AUTO:
                gamepad1.rumble(25);
                rgb.setGREEN();
                boolean driverInterrupt = Math.abs(gamepad1.left_stick_y) > 0.1 ||
                        Math.abs(gamepad1.left_stick_x) > 0.1 ||
                        Math.abs(gamepad1.right_stick_x) > 0.1 ||
                        Math.abs(gamepad1.right_stick_y) > 0.1;
                if (!follower.isBusy() || driverInterrupt){
                    follower.stop();
                    currentState = DriveState.MANUAL;
                    rgb.setZERO();
                }
                break;
//            case DRIFTING:
//                driveTrain.drive(gamepad1);
//                currentPose = follower.pose();
//                driftPose = poseFactory.of(currentPose.x()+0.0001, currentPose.y()+0.0001,30);
//                Path pathDrift = line(currentPose,driftPose).linear(currentPose,driftPose);
//                if (gamepad1.yWasPressed()){
//                    currentState = DriveState.MANUAL;
//                }
//                break;


        }
        telemetry.addData("Drive State:", currentState);
        telemetry.addData("yawAngle:",driveTrain.sendYawAngle());
        telemetry.addData("UpPressed?:", driveTrain.sendDpadUpWasPressed());
        telemetry.addData("Left Motor Velocity:", shooter.getVelocityLeft());
        telemetry.addData("Right Motor Velocity:", shooter.getVelocityRight());
        telemetry.addData("Target Velocity",targetVelocity);
        telemetry.update();

    }
}