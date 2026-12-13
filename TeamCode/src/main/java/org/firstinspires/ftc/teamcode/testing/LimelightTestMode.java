package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot_modules.Module;
import org.firstinspires.ftc.teamcode.robot_modules.sensors.LimelightModule;

@Disabled
@TeleOp(name = "LimelighttestMode", group = "Drive")
public class LimelightTestMode extends OpMode {
    public Module limelight;
    boolean aprilTagging = true;

    private Module[] modules;
    @Override
    public void init(){
        limelight = new LimelightModule(hardwareMap, "limelight");
        modules = new Module[]{limelight};
    }
    @Override
    public void loop(){
        Module.postTelemetries(modules, telemetry);
    }
    @Override
    public void stop(){
        Module.stopModules(modules);
    }
}
