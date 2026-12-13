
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
import org.firstinspires.ftc.teamcode.robot_modules.sensors.LimelightModule;
import org.firstinspires.ftc.teamcode.robot_modules.transition.ServoTransition;

@Autonomous(name = "Blue Auto Short")
public class BlueShortAuto extends OpMode {

    private Follower follower;
    private MotorIntake motorIntake;
    private ServoTransition servoTransition;
    private Flywheel outtake;
    private LimelightModule limelight;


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
        return Paths.line(parkingStart, parking)
                .linear(parkingStart, parking);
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
        return stateTimerStart >= 0
                && (getRuntime() - stateTimerStart) >= seconds;
    }

    private void resetTimer() {
        stateTimerStart = -1.0;
    }

    public void statePathUpdate() {

        switch (pathState) {

            case MOVE_TO_SHOOT:

                // Start flywheel
                outtake.run(true);

                // Move to shooting position
                follower.follow(shooting());

                resetTimer();

                pathState = PathState.SPIN_UP_WAIT;

                break;

            case SPIN_UP_WAIT:

                // Keep flywheel running
                outtake.run(true);

                // Wait until robot reaches shooting position
                if (!follower.isBusy()) {

                    if (stateTimerStart < 0) {
                        startTimer();
                    }

                    // Wait 8 seconds for flywheel spin-up
                    if (elapsedSeconds(8.0)) {

                        startTimer();

                        pathState = PathState.FEED_AND_WAIT;
                    }
                }

                break;

            case FEED_AND_WAIT:

                // Continuously run transition servo
                servoTransition.run(new Boolean[]{true, false});

                // Keep flywheel running
                outtake.run(true);

                // Feed for 3 seconds
                if (elapsedSeconds(3.0)) {

                    // Stop transition
                    servoTransition.stop();

                    // Stop flywheel
                    outtake.stop();

                    // Start parking path
                    follower.follow(parking());

                    resetTimer();

                    pathState = PathState.PARKING;
                }

                break;

            case PARKING:

                // Ensure transition stays stopped
                servoTransition.stop();

                if (!follower.isBusy()) {
                    pathState = PathState.DONE;
                }

                break;

            case DONE:

                // Ensure all mechanisms are stopped
                servoTransition.stop();
                outtake.stop();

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

        limelight = new LimelightModule(hardwareMap, "limelight");

        servoTransition = new ServoTransition(hardwareMap, "transition");

        outtake = new Flywheel(hardwareMap, "outtake");
    }

    @Override
    public void loop() {

        // Update Pedro Pathing
        follower.update();

        // Update autonomous state machine
        statePathUpdate();

        // Telemetry
        telemetry.addData("State", pathState);
        telemetry.addData("Follower Busy", follower.isBusy());

        if (stateTimerStart >= 0) {
            telemetry.addData(
                    "State Timer",
                    getRuntime() - stateTimerStart
            );
        } else {
            telemetry.addData("State Timer", "Not Started");
        }

        telemetry.update();
    }

    @Override
    public void stop() {

        servoTransition.stop();
        outtake.stop();
    }
}
