package org.firstinspires.ftc.teamcode.Commands.Test;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;

public class TestLimelightAlignCommand {
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private Limelight3A limelight;
    private LLResult result;
    public TestLimelightAlignCommand(MecanumDriveSubsystem mecanumDriveSubsystem, Limelight3A limelight) {
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        this.limelight = limelight;
    }

    public void operate(Gamepad gamepad, Telemetry telemetry) {
        double output;
        result = limelight.getLatestResult();
        double tx = 0;
        if (result != null && result.isValid()) {
            tx = result.getTx() + 4; // How far left or right the target is (degrees)
        } else {
            tx = 0;
        }
        if(Math.abs(tx) > 1 && gamepad.right_bumper) {
            result = limelight.getLatestResult();
            tx = 0;
            if (result != null && result.isValid()) {
                tx = result.getTx() + 4; // How far left or right the target is (degrees)
            }
            double kp = 0.01;
            double KFF = 0.1;
            output = kp * (tx) + Math.copySign(KFF, tx);

            double denominator = Math.max(1, Math.abs(mecanumDriveSubsystem.getRotY()) + Math.abs(mecanumDriveSubsystem.getRotX()) + Math.abs(output));

            mecanumDriveSubsystem.requestLeftFront((mecanumDriveSubsystem.getRotY() - mecanumDriveSubsystem.getRotX() - output)/denominator);
            mecanumDriveSubsystem.requestLeftBack((mecanumDriveSubsystem.getRotY() + mecanumDriveSubsystem.getRotX() - output)/denominator);
            mecanumDriveSubsystem.requestRightFront((mecanumDriveSubsystem.getRotY() + mecanumDriveSubsystem.getRotX() + output)/denominator);
            mecanumDriveSubsystem.requestRightBack((mecanumDriveSubsystem.getRotY() - mecanumDriveSubsystem.getRotX() + output)/denominator);
            //Renewing the tx
            result = limelight.getLatestResult();
            if (result != null && result.isValid()) {
                tx = result.getTx() + 5; // How far left or right the target is (degrees)
            } else {
                tx = 0;
            }
        }
        telemetry.addData("tx: ", tx);

    }
    public void shutdown() {
        mecanumDriveSubsystem.shutdown();
    }
}
