package org.firstinspires.ftc.teamcode.AutoPath;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutoIntakeCommand;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutoMoveLeft;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutoPath;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutoTurn;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutonomousLimelightShoot;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutonomousShoot;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;


//IDK donet work pls hel;lp


@Autonomous(name="Red Score and Leave", group = "Linear OpMode")
public class RedScoreLeave extends LinearOpMode {
    private ShooterSubsystem shooterSubsystem;
    private TransferSubsystem transferSubsystem;
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private GoBildaPinpointDriver pinpoint;
    private PinpointLocalizer pinpointLocalizer;
    private AutonomousLimelightShoot autonomousLimelightShoot;

    private AutoMoveLeft autoMoveLeft;
    private AutoTurn autoTurn;
    private AutonomousShoot autonomousShoot;
    private ElapsedTime elapsedTime;
    private Limelight3A limelight;
    private AutoIntakeCommand autoIntakeCommand;
    private AutoPath autoPath;

    @Override
    public void runOpMode() {

        elapsedTime = new ElapsedTime();
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setEncoderResolution(Constants.PinpointConstants.kEncoderResolution, DistanceUnit.MM);
        pinpoint.setOffsets(Constants.PinpointConstants.kPodXOffset,
                Constants.PinpointConstants.kPodYOffset,
                DistanceUnit.INCH);

        pinpoint.setEncoderDirections(Constants.PinpointConstants.kPodXDirection,
                Constants.PinpointConstants.kPodYDirection);
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 90));
        pinpoint.initialize();

        pinpointLocalizer = new PinpointLocalizer(pinpoint);

        mecanumDriveSubsystem = new MecanumDriveSubsystem(hardwareMap, this);
        shooterSubsystem = new ShooterSubsystem(this);
        transferSubsystem = new TransferSubsystem(this);
        intakeSubsystem = new IntakeSubsystem(this);


        autoMoveLeft = new AutoMoveLeft(mecanumDriveSubsystem, this, elapsedTime);
        autoTurn = new AutoTurn(mecanumDriveSubsystem, pinpointLocalizer, this);
        autonomousShoot = new AutonomousShoot(this,
                shooterSubsystem, transferSubsystem, intakeSubsystem, elapsedTime);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(60);
        limelight.pipelineSwitch(0); //You configure the pipeline in the http://limelight.local:5801/, make sure to press the button on top middle screen, change ID filter
        limelight.start();
        autonomousLimelightShoot = new AutonomousLimelightShoot(this, shooterSubsystem, transferSubsystem, intakeSubsystem, elapsedTime);
        autoIntakeCommand = new AutoIntakeCommand(intakeSubsystem, transferSubsystem);
        autoPath = new AutoPath(mecanumDriveSubsystem, pinpointLocalizer, this);

        waitForStart();
        elapsedTime.startTime();
//        autonomousLimelightShoot.operate(1667);
        autonomousShoot.operate(1667);
        shooterSubsystem.shutdown();
        transferSubsystem.shutdown();
        intakeSubsystem.shutdown();
        autoPath.operate(new Pose2D(DistanceUnit.INCH, 0,0,AngleUnit.DEGREES, 0), autoIntakeCommand, false, telemetry);



    }


}
