package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot_modules.MotorIntake;
import org.firstinspires.ftc.teamcode.robot_modules.flowers.DeployableRamp;
import org.firstinspires.ftc.teamcode.robot_modules.outtake.Flywheel;
import org.firstinspires.ftc.teamcode.robot_modules.transition.MotorTransition;

@Autonomous(name = "Red Auto Short")
public class RedAutoShort extends OpMode {

    private Follower follower;
    boolean forwards = true;
    boolean backwards = false;
    public Boolean[] directions = {forwards, backwards};
    MotorIntake motorIntake;

    MotorTransition motorTransition;

    Flywheel outtake;



    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose start = poseFactory.of(58.1618, 133.3847, 270);
    private final Pose shooting = poseFactory.of(58.1618, 129.9403, 270);
    private final Pose parkingStart = poseFactory.of(58.1618, 129.9403, 270);
    private final Pose parking = poseFactory.of(8.6942, 113.5537, 270);

    public Path shooting() {
        return Paths.line(start, shooting).linear(start, shooting);
    }

    public Path parking() {
        return Paths.line(parkingStart, parking).linear(parkingStart, parking);
    }


    public enum pathState {
        SHOOTING,
        PARKING,
        DONE
    }

    pathState pathState;
    public void statePathUpdate() {
        switch(pathState) {
            case SHOOTING:
                if (!follower.isBusy()) {
                    outtake.run(true);
                    follower.follow(shooting());
                    waitMs(8000);
                    motorTransition.run(new Boolean[]{true,false});
                    waitMs(3000);
                    pathState = pathState.PARKING;
                }
                break;
            case PARKING:
                if (!follower.isBusy()) {
                    motorTransition.stop();
                    follower.follow(parking());
                    outtake.stop();
                    pathState = pathState.DONE;
                }
                break;
            case DONE:
                break;
        }
    }


    @Override
    public void init() {
        pathState = pathState.SHOOTING;
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        motorIntake = new MotorIntake(hardwareMap, "intake");
        motorTransition = new MotorTransition(hardwareMap, "transition");
        outtake = new Flywheel(hardwareMap, "Outtake");
    }

    @Override
    public void loop() {
        if (pathState == pathState.SHOOTING){
            outtake.run(true);
        }
        follower.update();
        statePathUpdate();
    }
}
