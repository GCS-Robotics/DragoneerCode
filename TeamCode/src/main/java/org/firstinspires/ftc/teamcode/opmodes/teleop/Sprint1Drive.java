package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot_modules.MotorIntake;
import org.firstinspires.ftc.teamcode.robot_modules.Module;
import org.firstinspires.ftc.teamcode.robot_modules.sensors.LimelightModule;
import org.firstinspires.ftc.teamcode.robot_modules.drive.Mecanum;
import org.firstinspires.ftc.teamcode.robot_modules.RunModule;
import org.firstinspires.ftc.teamcode.robot_modules.outtake.SimpleShooter;
import org.firstinspires.ftc.teamcode.robot_modules.transition.MotorTransition;

@Disabled
@TeleOp(name = "Sprint One Drive", group = "Drive")
public class Sprint1Drive extends OpMode {
    public RunModule drive, intake, transition, shooter;
    public Module limelight;
    private Module[] modules;
    @Override
    public void init(){
        drive = new Mecanum(hardwareMap, "frontRight", "backRight", "frontLeft", "backLeft");
        intake = new MotorIntake(hardwareMap, "intake");
        transition = new MotorTransition(hardwareMap, "transitionMotor");
        shooter = new SimpleShooter(hardwareMap, "shooter");
        limelight = new LimelightModule(hardwareMap, "limelight");
        modules = new Module[]{drive, intake, transition, shooter};
    }
    @Override
    public void loop(){
        drive.run(gamepad1);
        intake.run(gamepad2.left_trigger);
        transition.run(new Boolean[]{gamepad2.b, gamepad2.x});
        shooter.run(gamepad2.right_trigger);
        RunModule.postTelemetries(modules, telemetry);
    }
    @Override
    public void stop(){
        RunModule.stopModules(modules);
    }
}
