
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
import org.firstinspires.ftc.teamcode.robot_modules.outtake.FlywheelManual;
import org.firstinspires.ftc.teamcode.robot_modules.sensors.LimelightModule;
import org.firstinspires.ftc.teamcode.robot_modules.transition.ServoTransition;

@Autonomous(name = "Red Auto Shoot First")
public class RedAutoShootFirst extends OpMode {

    private Follower follower;
    private MotorIntake motorIntake;
    private ServoTransition servoTransition;
    private FlywheelManual outtake;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(58.8962, 8.5172, 270);
    private final Pose shooting = poseFactory.of(58.6893, 11.7961, 270);
    private final Pose parkingStart = poseFactory.of(58.6893, 11.7961, 270);
    private final Pose parking = poseFactory.of(9.3168, 96.3228, 270);
    private final Pose parkingControl1 = poseFactory.of(8.0219, 44.3155, 0);

    public Path shooting() {
        return Paths.line(start, shooting).linear(start, shooting);
    }

    public Path parking() {
        return Paths.curve(parkingStart, parkingControl1, parking).linear(parkingStart, parking);
    }

    private double stateTimerStart = -1.0;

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

                outtake.run(true);

                follower.follow(shooting());

                resetTimer();

                pathState = PathState.SPIN_UP_WAIT;

                break;

            case SPIN_UP_WAIT:

                outtake.run(true);

                if (!follower.isBusy()) {

                    if (stateTimerStart < 0) {
                        startTimer();
                    }

                    // Wait 2 seconds for flywheel spin-up
                    if (elapsedSeconds(5.0)) {

                        startTimer();

                        pathState = PathState.FEED_AND_WAIT;
                    }
                }

                break;

            case FEED_AND_WAIT:

                // Continuously run transition servo
                servoTransition.run(new Boolean[]{false, true});

                outtake.run(true);

                // Feed for 3 seconds
                if (elapsedSeconds(3.0)) {

                    servoTransition.stop();

                    outtake.stop();

                    follower.follow(parking());

                    resetTimer();

                    pathState = PathState.PARKING;
                }

                break;

            case PARKING:

                // Ensure mechanisms remain stopped
                servoTransition.stop();

                if (!follower.isBusy()) {
                    pathState = PathState.DONE;
                }

                break;

            case DONE:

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

        servoTransition = new ServoTransition(hardwareMap, "transition");

        outtake = new FlywheelManual(hardwareMap, "outtake");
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
            telemetry.addData("State Timer",
                    getRuntime() - stateTimerStart);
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
