package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Automated.AutoFlowerIntake;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Automated.AutoIntake;
//import org.firstinspires.ftc.teamcode.Commands.TeleOp.Automated.ToggleFlywheels;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual.ManualIntakeCommand;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual.ManualJankyAlign;
//import org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual.ManualKickerCommand;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual.ManualScoreCommand;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual.ManualShootCommand;
//import org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual.ManualSpindexerCommand;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual.ManualTransferCommand;
import org.firstinspires.ftc.teamcode.Commands.Test.TestLimelightAlignCommand;
import org.firstinspires.ftc.teamcode.Commands.Test.TestLimelightShootCommand;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Localization;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.PivotSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
//import org.firstinspires.ftc.teamcode.Subsystems.StorageSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;

@TeleOp(name="Red Teleop")
public class RedAllianceTeleop extends OpMode {

    //PINPOINT
    private GoBildaPinpointDriver pinpoint;
    private PinpointLocalizer pinpointLocalizer;

    //SUBSYSTEM
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private IntakeSubsystem intakeSubsystem;
    private PivotSubsystem pivotSubsystem;
    private TransferSubsystem transferSubsystem;
    private ShooterSubsystem shooterSubsystem;

    //DRIVER
    private AutoFlowerIntake autoFlowerIntake;
    private AutoIntake autoIntake;
    private ManualJankyAlign manualJankyAlign;

    //SECONDARY
    private ManualIntakeCommand manualIntakeCommand;
    private ManualShootCommand manualShootCommand;
    private ManualTransferCommand manualTransferCommand;
    private ManualScoreCommand manualScoreCommand;


//    private Limelight3A limelight;
//    private LimelightLocalizer limelightLocalizer;
//    private Localization localization;
//    private AutoScore autoScore;
//    private PanicResetRotation panicResetRotation;
//    private ToggleFlywheels toggleFlywheels;
//    private BrakeCommand brakeCommand;
//    private PivotCommand pivotCommand;
//    private ManualPivotCommand manualPivotCommand;
//    private LimelightToggle limelightToggle;

    private Limelight3A limelight;
    private TestLimelightAlignCommand testLimelightAlignCommand;
    private TestLimelightShootCommand testLimelightShootCommand;

    //MISC
    private final ElapsedTime elapsedTime = new ElapsedTime();
    private double lastTime;
    private double time;
    private double dt;


    public void init() {
        //////////////////////////////////////////////
        //           PINPOINT SECTION               //
        //////////////////////////////////////////////
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setEncoderResolution(Constants.PinpointConstants.kEncoderResolution, DistanceUnit.MM);
        pinpoint.setOffsets(Constants.PinpointConstants.kPodXOffset,
                Constants.PinpointConstants.kPodYOffset,
                DistanceUnit.INCH);
        pinpoint.setEncoderDirections(Constants.PinpointConstants.kPodXDirection,
                Constants.PinpointConstants.kPodYDirection);
        try {
//            pinpoint.setPosition(Localization.getRobotPose());
            pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));

        }
        catch (NullPointerException n) {
            pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));
        }
        finally {
            pinpoint.initialize();
        }
        pinpoint.initialize();
        pinpointLocalizer = new PinpointLocalizer(pinpoint);

        //////////////////////////////////////////////
        //           SUBSYSTEM SECTION              //
        //////////////////////////////////////////////
        mecanumDriveSubsystem = new MecanumDriveSubsystem(this.hardwareMap, this);
        intakeSubsystem = new IntakeSubsystem(this);
        pivotSubsystem = new PivotSubsystem(this);
        transferSubsystem = new TransferSubsystem(this);
        shooterSubsystem = new ShooterSubsystem(this);

        //////////////////////////////////////////////
        //             DRIVER SECTION               //
        //////////////////////////////////////////////
        //Does not include the drive, which is created above in subsystems
        autoFlowerIntake = new AutoFlowerIntake(intakeSubsystem, transferSubsystem, pivotSubsystem, gamepad1);
        autoIntake = new AutoIntake(intakeSubsystem, transferSubsystem, gamepad1);
        manualJankyAlign = new ManualJankyAlign(mecanumDriveSubsystem, pinpointLocalizer, gamepad1);


        //////////////////////////////////////////////
        //           SECONDARY SECTION              //
        //////////////////////////////////////////////
        manualIntakeCommand = new ManualIntakeCommand(intakeSubsystem, gamepad2);
        manualShootCommand = new ManualShootCommand(shooterSubsystem, gamepad2);
        manualScoreCommand = new ManualScoreCommand(transferSubsystem, shooterSubsystem, gamepad2);
        manualTransferCommand = new ManualTransferCommand(transferSubsystem, gamepad2);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(60);
        limelight.pipelineSwitch(0); //You configure the pipeline in the http://limelight.local:5801/, make sure to press the button on top middle screen, change ID filter
        limelight.start();

        testLimelightAlignCommand = new TestLimelightAlignCommand(mecanumDriveSubsystem, limelight);
        testLimelightShootCommand = new TestLimelightShootCommand(shooterSubsystem, transferSubsystem, limelight, gamepad2);

//        limelightToggle = new LimelightToggle(shooterSubsystem, gamepad2);
//        autoScore = new AutoScore(mecanumDriveSubsystem, storageSubsystem, shooterSubsystem, limelight, gamepad1);
//        panicResetRotation = new PanicResetRotation(gamepad1);
//        toggleFlywheels = new ToggleFlywheels(shooterSubsystem, gamepad2);
//        brakeCommand = new BrakeCommand(mecanumDriveSubsystem, gamepad2);
//        pivotCommand = new PivotCommand(pivotSubsystem, gamepad2);
//        limelightLocalizer = new LimelightLocalizer(limelight);
//        localization = new Localization(pinpointLocalizer, limelightLocalizer, this, Localization.getRobotPose());
//        pinpoint.setPosition(Localization.getRobotPose());
//        limelight = hardwareMap.get(Limelight3A.class, "limelight");
//        limelight.setPollRateHz(60);
//        limelight.pipelineSwitch(0); //You configure the pipeline in the http://limelight.local:5801/, make sure to press the button on top middle screen, change ID filter
//        limelight.start();
        telemetry.addData("Rotation: ", pinpointLocalizer.getHeading());
        telemetry.update();

        lastTime = 0;
        elapsedTime.startTime();
        time = 0;
        dt = 0;
    }
    public void updatetime() {
        time = elapsedTime.seconds();
        dt = time - lastTime;
        lastTime = time;

        if (dt <= 0 || dt >= 0.2) {
            dt = 0.02;
        }
    }

    @Override
    public void loop() {
        ////MISC
        updatetime();
        pinpoint.update();
        pinpointLocalizer.update();


        //////////////////////////////////////////////
        //             DRIVER SECTION               //
        //////////////////////////////////////////////
        mecanumDriveSubsystem.operate(gamepad1, this.telemetry, Constants.PinpointConstants.redAlliance, pinpointLocalizer);
        autoFlowerIntake.operate();
//        manualJankyAlign.operate(Constants.PinpointConstants.redAlliance);
        autoIntake.operate();



        //////////////////////////////////////////////
        //           SECONDARY SECTION              //
        //////////////////////////////////////////////
        manualIntakeCommand.operate();
//        manualScoreCommand.operate(telemetry);
        manualShootCommand.operate();
        manualTransferCommand.operate();

        testLimelightAlignCommand.operate(gamepad1, telemetry);
        testLimelightShootCommand.operate(telemetry);

        //////////////////////////////////////////////
        //           SUBSYSTEM SECTION              //
        //////////////////////////////////////////////
        intakeSubsystem.update();
        pivotSubsystem.update();
        transferSubsystem.update();
        shooterSubsystem.update();
        mecanumDriveSubsystem.update();


        ////KOLBY YOU NEED TO FIGURE OUT WHAT TO DO WITH THIS
//        mecanumDriveSubsystem.updateBrake()
//        autoScore.operate(Constants.PinpointConstants.redAlliance, dt);
//        panicResetRotation.operate(localization);
//        toggleFlywheels.operate();
//        brakeCommand.operate();
//        pivotCommand.operate(gamepad2);
//        manualJankyAlign.operate(Constants.PinpointConstants.redAlliance);
//        localization.operate(dt);
//        limelightLocalizer.update(pinpointLocalizer);
//        limelightToggle.operate();
//        limelight.getLatestResult();

    }

    public void stop() {
        mecanumDriveSubsystem.shutdown();
//        limelightToggle.shutdown();
        intakeSubsystem.shutdown();
        transferSubsystem.shutdown();
        pivotSubsystem.shutdown();
        shooterSubsystem.shutdown();
    }
}
