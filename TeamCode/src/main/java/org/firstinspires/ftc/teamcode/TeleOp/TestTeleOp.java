package org.firstinspires.ftc.teamcode.TeleOp;


import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Automated.AutoIntake;
import org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual.ManualJankyAlign;
import org.firstinspires.ftc.teamcode.Commands.Test.FullShooterCommand;
import org.firstinspires.ftc.teamcode.Commands.Test.TestFlowerArm;
import org.firstinspires.ftc.teamcode.Commands.Test.TestFlywheelPID;
import org.firstinspires.ftc.teamcode.Commands.Test.TestIntakeCommand;
import org.firstinspires.ftc.teamcode.Commands.Test.TestLimelightAlignCommand;
import org.firstinspires.ftc.teamcode.Commands.Test.TestLimelightShootCommand;
import org.firstinspires.ftc.teamcode.Commands.Test.TestTransferCommand;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.PivotSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;


@TeleOp(name="TEST ONLY")
@Config
public class TestTeleOp extends OpMode {

    GoBildaPinpointDriver pinpoint;



    //declaring subsystems and commands here
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private PinpointLocalizer pinpointLocalizer;
    private PivotSubsystem pivotSubsystem;
    private TransferSubsystem transferSubsystem;
    private AutoIntake autoIntake;
    private Limelight3A limelight;

//    private IntakeCommand intakeCommand;
//    private StorageCommand storageCommand;
    private TestTransferCommand testTransferCommand;
    private TestLimelightAlignCommand testLimelightAlignCommand;
    private IntakeSubsystem intakeSubsystem;
    private TestIntakeCommand testIntakeCommand;
//    private StorageSubsystem storageSubsystem;
//    private ManualSpindexerCommand manualSpindexerCommand;


    private ShooterSubsystem shooterSubsystem;
    private ManualJankyAlign manualJankyAlign;
    private FullShooterCommand fullShooterCommand;
//    private TestStorageCommand testStorageCommand;
    private TestFlywheelPID testFlywheelPID;
    private TestFlowerArm testFlowerArm;
    public static double alignkP = .02125;
    public static double alignkFF = .05;


    private TestLimelightShootCommand testLimelightShootCommand;

//    private TestAutoAlign autoAlignCommand;




    public void init () {

        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setEncoderResolution(Constants.PinpointConstants.kEncoderResolution, DistanceUnit.MM);
        pinpoint.setOffsets(Constants.PinpointConstants.kPodXOffset,
                Constants.PinpointConstants.kPodYOffset,
                DistanceUnit.INCH);

        pinpoint.setEncoderDirections(Constants.PinpointConstants.kPodXDirection,
                Constants.PinpointConstants.kPodYDirection);
//

        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 12, 12, AngleUnit.DEGREES, 0));
//        Localization.setEstimatedPose(pinpointLocalizer.getPose());
        pinpoint.initialize();

        pinpointLocalizer = new PinpointLocalizer(pinpoint);

        mecanumDriveSubsystem = new MecanumDriveSubsystem(hardwareMap,this);
        pivotSubsystem = new PivotSubsystem(this);
        intakeSubsystem = new IntakeSubsystem(this);
        testIntakeCommand = new TestIntakeCommand(intakeSubsystem, gamepad1);

//        storageSubsystem = new StorageSubsystem(this);
        transferSubsystem = new TransferSubsystem(this);
//        manualSpindexerCommand = new ManualSpindexerCommand(storageSubsystem, gamepad2);

        shooterSubsystem = new ShooterSubsystem(this);
        fullShooterCommand = new FullShooterCommand(shooterSubsystem, gamepad1);

//        testStorageCommand = new TestStorageCommand(storageSubsystem, gamepad2);
        testTransferCommand = new TestTransferCommand(transferSubsystem, gamepad1);
        testFlywheelPID = new TestFlywheelPID(shooterSubsystem, gamepad1);
        testFlowerArm = new TestFlowerArm(pivotSubsystem, gamepad2);
        manualJankyAlign = new ManualJankyAlign(mecanumDriveSubsystem, pinpointLocalizer, gamepad1);
//        storageSubsystem = new StorageSubsystem(this) ;

//        intakeCommand = new IntakeCommand(intakeSubsystem, gamepad1);

//        storageCommand = new StorageCommand(storageSubsystem, gamepad1);




//        autoAlignCommand = new TestAutoAlign(mecanumDriveSubsystem, gamepad1);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(60);
        limelight.pipelineSwitch(0); //You configure the pipeline in the http://limelight.local:5801/, make sure to press the button on top middle screen, change ID filter
        limelight.start();

        autoIntake = new AutoIntake(intakeSubsystem, transferSubsystem, gamepad1);

        testLimelightAlignCommand = new TestLimelightAlignCommand(mecanumDriveSubsystem, limelight);
        testLimelightShootCommand = new TestLimelightShootCommand(shooterSubsystem, transferSubsystem, limelight, gamepad1);
    }

    @Override
    public void loop(){
        pinpoint.update();
        pinpointLocalizer.update();

//        Localization.setPose2d(pinpointLocalizer.getX(), pinpointLocalizer.getY());
//        testIntakeCommand.operate(this.telemetry);
//        fullShooterCommand.operate(telemetry); // keof uoiwajfoi[jfoip hw
//        testStorageCommand.operate();  // keof uoiwajfoi[jfoip hw
//        testTransferCommand.operate();// keof uoiwajfoi[jfoip hw
//        testFlowerArm.operate();// keof uoiwajfoi[jfoip hw
//        intakeCommand.operate(gamepad1);

        mecanumDriveSubsystem.operate(gamepad1, telemetry, Constants.PinpointConstants.redAlliance, pinpointLocalizer); // keof uoiwajfoi[jfoip hw
//        manualJankyAlign.operate(Constants.PinpointConstants.redAlliance);
//        storageCommand.operate(gamepad1);
//        autoAlignCommand.operate(Constants.PinpointConstants.redAlliance, pinpointLocalizer, alignkP, alignkFF);
//        telemetry.addData("Align kP: ", alignkP);
//        telemetry.addData("Align kFF: ", alignkFF);
//        testFlywheelPID.operate(telemetry);
//        storageSubsystem.update();
//        transferSubsystem.update();
//        shooterSubsystem.update();
//        intakeSubsystem.update();
//        testLimelightAlignCommand.operate(gamepad1, telemetry);
//        testLimelightShootCommand.operate(telemetry);
        mecanumDriveSubsystem.update();

//        autoIntake.operate();

        shooterSubsystem.update();
        transferSubsystem.update();
        intakeSubsystem.update();

//        telemetry.addData("AAAAAAAAAAAAAAAA: ", pinpointLocalizer.getHeading());
        pinpointLocalizer.update();
        telemetry.addData("X: ", pinpointLocalizer.getX());
        telemetry.addData("Y: ", pinpointLocalizer.getY());
        telemetry.addData("HEADING: ", pinpointLocalizer.getHeading());
        telemetry.update();
    }
    public void stop(){
        intakeSubsystem.shutdown();
//        manualSpindexerCommand.shutdown();
        shooterSubsystem.shutdown();
//        storageSubsystem.shutdown();
        transferSubsystem.shutdown();
//        intakeCommand.shutdown();
        mecanumDriveSubsystem.shutdown();
//        storageCommand.shutdown();

    }
}