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
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutonomousIntake;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutonomousLimelightShoot;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutonomousShoot;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.Encoder.EncoderDriveCommand;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.Encoder.EncoderStrafeCommand;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.LimelightWait;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Automated.AutoIntake;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;


//IDK donet work pls hel;lp


@Autonomous(name="Auto Assist", group = "Linear OpMode")
public class AutoAssist extends LinearOpMode {
    private ShooterSubsystem shooterSubsystem;
    private TransferSubsystem transferSubsystem;
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private GoBildaPinpointDriver pinpoint;
    private PinpointLocalizer pinpointLocalizer;

    private AutoMoveLeft autoMoveLeft;
    private AutoPath autoPath;
    private AutoTurn autoTurn;
    private AutonomousShoot autonomousShoot;
    private ElapsedTime elapsedTime;
    private AutoIntakeCommand autoIntakeCommand;
    private AutonomousIntake autonomousIntake;

    private Limelight3A limelight;
    private AutonomousLimelightShoot autonomousLimelightShoot;
    private LimelightWait limelightWait;

    private EncoderDriveCommand encoderDriveCommand;
    private EncoderStrafeCommand encoderStrafeCommand;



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
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 59, 9, AngleUnit.DEGREES, -90));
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

        limelightWait = new LimelightWait(limelight);

        autonomousLimelightShoot = new AutonomousLimelightShoot(this, shooterSubsystem, transferSubsystem, intakeSubsystem, elapsedTime);
        autoIntakeCommand = new AutoIntakeCommand(intakeSubsystem, transferSubsystem);
        autoPath = new AutoPath(mecanumDriveSubsystem, pinpointLocalizer, this);
        autonomousIntake = new AutonomousIntake(intakeSubsystem, transferSubsystem, this, elapsedTime);

        encoderDriveCommand = new EncoderDriveCommand(mecanumDriveSubsystem, pinpointLocalizer,this, telemetry, elapsedTime);
        encoderStrafeCommand = new EncoderStrafeCommand(mecanumDriveSubsystem, pinpointLocalizer,this, telemetry, elapsedTime);
        waitForStart();
        elapsedTime.startTime();
        limelightWait.operate();
        sleep(1000);
//        autonomousLimelightShoot.operate(1650);
//        autonomousShoot.operate(1667);
//        shooterSubsystem.shutdown();
//        transferSubsystem.shutdown();
//        intakeSubsystem.shutdown();
//        Pose2D pose1 = new Pose2D(DistanceUnit.INCH, 24, 48, AngleUnit.DEGREES,-90);
//        autoPath.operate(pose1, autoIntakeCommand, false, telemetry);
//        autoTurn.operate(179.99);
//        Pose2D pose2 = new Pose2D(DistanceUnit.INCH, 12, 96, AngleUnit.DEGREES, 179.99);
//        autoPath.operate(pose2, autoIntakeCommand, false, telemetry);

        autonomousShoot.operate(1667);
        intakeSubsystem.shutdown();
         shooterSubsystem.shutdown();
        encoderDriveCommand.operate(-8, "FORWARD", autoIntakeCommand, false);
        encoderStrafeCommand.operate(59, "RIGHT", autoIntakeCommand, false);
        sleep(500);
        autoTurn.operate(0);



    }


}
