package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.SpeedPIDController;
import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;


public class AutonomousLimelightShoot {
    private LinearOpMode linearOpMode;
    private ShooterSubsystem shooterSubsystem;
    private TransferSubsystem transferSubsystem;
    private Limelight3A limelight;
    private IntakeSubsystem intakeSubsystem;
    private ElapsedTime elapsedTime;
    private SpeedPIDController shooterPID;
    private LLResult result;

    public AutonomousLimelightShoot(LinearOpMode linearOpMode,
                           ShooterSubsystem shooterSubsystem,
                           TransferSubsystem transferSubsystem,
                           IntakeSubsystem intakeSubsystem,
                           ElapsedTime elapsedTime) {
        this.linearOpMode = linearOpMode;
        this.shooterSubsystem = shooterSubsystem;
        this.transferSubsystem = transferSubsystem;
        this.intakeSubsystem = intakeSubsystem;
        this.shooterPID = Constants.PIDConstants.kShooterPID;
        this.elapsedTime = elapsedTime;
    }
    public void operate(double shooterRPM) {
        double startTime = elapsedTime.seconds();
        shooterPID.createSetPoint(1650);
        double ta = 0;
        while (linearOpMode.opModeIsActive() && elapsedTime.seconds() <= startTime + 6) {
            result = limelight.getLatestResult();
            if (result != null) {
                if (result.isValid()) {
                    ta = result.getTa();

                    double rpm = Constants.PinpointConstants.kLimeA * Math.pow(ta, 2)
                            + Constants.PinpointConstants.kLimeB * ta
                            + Constants.PinpointConstants.kLimeC;

                    shooterPID.createSetPoint(rpm);
                }
            }

            shooterPID.setProcessVariable(shooterSubsystem.getRPM());
            shooterSubsystem.setPower(shooterPID.getOutput());

            if (Math.abs(shooterPID.getError()) <= 75) {
                transferSubsystem.setBottomHarvesterPower(1);
                transferSubsystem.setTopHarvesterPower(1);
                intakeSubsystem.setIntakePower(.75);
            }
        }
        shooterSubsystem.shutdown();
        transferSubsystem.shutdown();
        intakeSubsystem.shutdown();
    }
    public void shutdown() {
        shooterSubsystem.shutdown();
        transferSubsystem.shutdown();
    }
}
