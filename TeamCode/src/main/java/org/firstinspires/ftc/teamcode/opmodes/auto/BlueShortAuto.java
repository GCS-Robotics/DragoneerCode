package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot_modules.MotorIntake;
import org.firstinspires.ftc.teamcode.robot_modules.outtake.Flywheel;
import org.firstinspires.ftc.teamcode.robot_modules.transition.ServoTransition;

@Autonomous(name = "Blue Auto Short")
public class BlueShortAuto extends OpMode {

    private Follower follower;
    private MotorIntake motorIntake;
    private ServoTransition servoTransition;
    private Flywheel outtake;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(82.8933, 8.4137, 270);
    private final Pose shooting = poseFactory.of(82.8933, 13.0373, 270);
    private final Pose parkingStart = poseFactory.of(82.8933, 13.0373, 270);
    private final Pose parking = poseFactory.of(131.2674, 27.8484, 270);

    private double stateTimerStart = -1.0;

    public Path shooting() {
        return Paths.line(start, shooting).linear(start, shooting);
    }

    public Path parking() {
        return Paths.line(parkingStart, parking).linear(parkingStart, parking);
    }

    public enum PathState {
        MOVE_TO_SHOOT,
        SPIN_UP_WAIT,
        FEED_AND_WAIT,
        PARKING,
        DONE
    }

    private PathState pathState;

    private void startTimer() {
        stateTimerStart = getRuntime();
    }

    private boolean elapsedSeconds(double seconds) {
        return stateTimerStart >= 0 && (getRuntime() - stateTimerStart) >= seconds;
    }

    private void resetTimer() {
        stateTimerStart = -1.0;
    }

    public void statePathUpdate() {
        switch (pathState) {
            case MOVE_TO_SHOOT:
                outtake.run(true);
                follower.follow(shooting());
                resetTimer();
                pathState = PathState.SPIN_UP_WAIT;
                break;

            case SPIN_UP_WAIT:
                if (!follower.isBusy()) {
                    if (stateTimerStart < 0) {
                        startTimer();
                    }
                    // 8000 ms = 8.0 seconds
                    if (elapsedSeconds(8.0)) {
                        startTimer();
                        pathState = PathState.FEED_AND_WAIT;
                    }
                }
                break;

            case FEED_AND_WAIT:
                // 3000 ms = 3.0 seconds
                if (elapsedSeconds(3.0)) {
                    servoTransition.run(new Boolean[]{true, false});
                    follower.follow(parking());
                    outtake.stop();
                    resetTimer();
                    pathState = PathState.PARKING;
                }
                break;

            case PARKING:
                servoTransition.stop();
                if (!follower.isBusy()) {
                    pathState = PathState.DONE;
                }
                break;

            case DONE:
                break;
        }
    }

    @Override
    public void init() {
        pathState = PathState.MOVE_TO_SHOOT;
        resetTimer();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        motorIntake = new MotorIntake(hardwareMap, "intake");
        servoTransition = new ServoTransition(hardwareMap, "transition");
        outtake = new Flywheel(hardwareMap, "outtake");
    }

    @Override
    public void loop() {
        if (pathState == PathState.MOVE_TO_SHOOT || pathState == PathState.SPIN_UP_WAIT || pathState == PathState.FEED_AND_WAIT) {
            outtake.run(true);
        }
        follower.update();
        statePathUpdate();
        telemetry.addData("State", pathState);
        telemetry.update();
    }
}