package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;

public class AutoMoveRight {
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private LinearOpMode linearOpMode;
    private ElapsedTime elapsedTime;

    public AutoMoveRight(MecanumDriveSubsystem mecanumDriveSubsystem, LinearOpMode linearOpMode, ElapsedTime elapsedTime) {
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        this.linearOpMode = linearOpMode;
        this.elapsedTime = elapsedTime;
    }

    public void operate(double seconds) {
        double start = elapsedTime.seconds();
        while(linearOpMode.opModeIsActive() && elapsedTime.seconds() < start + seconds) {
            mecanumDriveSubsystem.setLeftFrontPower(-.4);
            mecanumDriveSubsystem.setLeftBackPower(.4);
            mecanumDriveSubsystem.setRightFrontPower(.4);
            mecanumDriveSubsystem.setRightBackPower(-.4
            );
        }
        mecanumDriveSubsystem.shutdown();
    }
    public void shutdown() {
        mecanumDriveSubsystem.shutdown();
    }
}
