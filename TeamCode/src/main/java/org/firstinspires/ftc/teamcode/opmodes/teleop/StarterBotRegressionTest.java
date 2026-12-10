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

@TeleOp(name = "StarterBotRegression", group = "Drive")
public class StarterBotRegressionTest extends OpMode {
    public RunModule drive, intake, transition, shooter, flowerCollector;

    public Module limelight;
    private Module[] modules;

    private double[] pidf = new double[]{0.003, 0.123, 0, 0};
    private boolean shooterRunning = false;
    @Override
    public void init(){
        // Initializing Modules
        drive = new Mecanum(hardwareMap, "frontRight", "backRight", "frontLeft", "backLeft");
        intake = new Intake(hardwareMap, "intake");
        transition = new ServoTransition(hardwareMap, "transition");
        shooter = new Flywheel(hardwareMap, "outtake");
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
        ((Flywheel)shooter).setTargetRPM((int) (Math.min(6000, ((LimelightModule) limelight).getFlywheelSpeed())));
        shooter.run(shooterRunning);
        if(gamepad2.bWasPressed()){
            shooterRunning = !shooterRunning;
        }
        flowerCollector.run(gamepad2.a);
        RunModule.postTelemetries(modules, telemetry);

    }
    @Override
    public void stop(){
        RunModule.stopModules(modules);
    }
}