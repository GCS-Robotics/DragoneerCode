package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot_modules.Module;
import org.firstinspires.ftc.teamcode.robot_modules.drive.Mecanum;
import org.firstinspires.ftc.teamcode.robot_modules.flowers.FlowerCollectors;
import org.firstinspires.ftc.teamcode.robot_modules.Intake;
import org.firstinspires.ftc.teamcode.robot_modules.RunModule;
import org.firstinspires.ftc.teamcode.robot_modules.outtake.Flywheel;
import org.firstinspires.ftc.teamcode.robot_modules.outtake.FlywheelManual;
import org.firstinspires.ftc.teamcode.robot_modules.sensors.LimelightModule;
import org.firstinspires.ftc.teamcode.robot_modules.transition.ServoTransition;
import org.firstinspires.ftc.teamcode.robot_modules.outtake.SimpleShooter;
import org.firstinspires.ftc.teamcode.robot_modules.drive.Tank;

@TeleOp(name = "Starter Bot Drive", group = "Drive")
public class StarterBotDrive extends OpMode {
    public RunModule drive, intake, transition, shooter, flowerCollector;

    public Module limelight;
    private Module[] modules;

    private boolean shooterRunning = false;
    @Override
    public void init(){
        // Initializing Modules
        drive = new Mecanum(hardwareMap, "frontRight", "backRight", "frontLeft", "backLeft");
        intake = new Intake(hardwareMap, "intake");
        transition = new ServoTransition(hardwareMap, "transition");
        shooter = new FlywheelManual(hardwareMap, "outtake");
        limelight = new LimelightModule(hardwareMap, "limelight");
        flowerCollector = new FlowerCollectors(hardwareMap, new String[]{"left_intake", "right_intake"});
        modules = new Module[]{drive, intake, transition, shooter, flowerCollector, limelight};
    }
    @Override
    public void loop(){
        drive.run(gamepad1);
        ((LimelightModule)limelight).aprilTag();
        transition.run(new Boolean[]{false, gamepad2.x});
        intake.run(gamepad2.left_trigger > 0.1);
        shooter.run(shooterRunning);
        if(gamepad2.bWasPressed()){
            shooterRunning = !shooterRunning;
        }
        flowerCollector.run(gamepad2.a);
        RunModule.postTelemetries(modules, telemetry);
        if (gamepad2.dpadUpWasPressed()) {
            ((FlywheelManual)shooter).setTargetRPM(Math.min(6000, ((FlywheelManual)shooter).getTargetRPM()+100));
        }
        if (gamepad2.dpadDownWasPressed()) {
            ((FlywheelManual)shooter).setTargetRPM(Math.max(0, ((FlywheelManual)shooter).getTargetRPM()-100));
        }
        if (gamepad2.dpadRightWasPressed()) {
            ((FlywheelManual)shooter).setTargetRPM(Math.min(6000, ((FlywheelManual)shooter).getTargetRPM()+50));
        }
        if (gamepad2.dpadLeftWasPressed()) {
            ((FlywheelManual)shooter).setTargetRPM(Math.max(0, ((FlywheelManual)shooter).getTargetRPM()-50));
        }
    }
    @Override
    public void stop(){
        RunModule.stopModules(modules);
    }
}