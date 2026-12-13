package org.firstinspires.ftc.teamcode.Commands.Autonomous.Encoder;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Commands.Autonomous.AutoIntakeCommand;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;
import org.firstinspires.ftc.teamcode.PIDController;
import org.firstinspires.ftc.teamcode.Constants;


public class EncoderStrafeCommand {
    MecanumDriveSubsystem mecanumDriveSubsystem;
    PIDController m_PIDController;
    Telemetry telemetry;
    LinearOpMode m_linearOpMode;
    ElapsedTime elapsedTime;
    PinpointLocalizer pinpointLocalizer;

    public EncoderStrafeCommand(MecanumDriveSubsystem mecanumDriveSubsystem, PinpointLocalizer pinpointLocalizer, LinearOpMode linearOpMode, Telemetry telemetry, ElapsedTime elapsedTime) {
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        m_PIDController = new PIDController(0.0009,.25);
        m_linearOpMode = linearOpMode;
        this.telemetry = telemetry;
        this.pinpointLocalizer = pinpointLocalizer;
        this.elapsedTime = elapsedTime;
    }
    public void operate(double distance, String direction, AutoIntakeCommand autoIntakeCommand, boolean intaking){
        int motorTarget = (int) (distance * Constants.EncoderConstants.kCOUNTS_PER_INCH);
        double setPoint = motorTarget + mecanumDriveSubsystem.encoderReading()[0];
        m_PIDController.createSetPoint(motorTarget + (mecanumDriveSubsystem.encoderReading()[0]));

        while (m_linearOpMode.opModeIsActive()) {
            pinpointLocalizer.update();
            m_PIDController.setProcessVariable(mecanumDriveSubsystem.encoderReading()[0]);

            telemetry.addData("error:", m_PIDController.getError());
            telemetry.addData("SetPoint: ", setPoint);
            telemetry.addData("PV: ", mecanumDriveSubsystem.encoderReading()[0]);
            telemetry.addData("Output: ", m_PIDController.getOutput());
            telemetry.update();

            if (Math.abs(m_PIDController.getError()) < 10) {
                break;
            }

            double powerOutput = m_PIDController.getOutput();

            mecanumDriveSubsystem.setLeftBackPower(-powerOutput);
            mecanumDriveSubsystem.setLeftFrontPower(powerOutput);
            mecanumDriveSubsystem.setRightBackPower(-powerOutput);
            mecanumDriveSubsystem.setRightFrontPower(+powerOutput);
            if (intaking) {
                autoIntakeCommand.operate();
            }

        }
        mecanumDriveSubsystem.shutdown();
    }
    public void EncoderDriveOperateMultiplier(double distance, double multiplier,  String direction){
        int motorTarget = (int) (distance * Constants.EncoderConstants.kCOUNTS_PER_INCH);
        m_PIDController.createSetPoint(motorTarget + (mecanumDriveSubsystem.encoderReading()[0]));

        while (m_linearOpMode.opModeIsActive()) {
            m_PIDController.setProcessVariable(mecanumDriveSubsystem.encoderReading()[0]);

            telemetry.addData("error:", m_PIDController.getError());
            telemetry.update();

            if (Math.abs(m_PIDController.getError()) < 10) {
                break;
            }

            double powerOutput = multiplier * m_PIDController.getOutput();

            mecanumDriveSubsystem.setLeftBackPower(-powerOutput);
            mecanumDriveSubsystem.setLeftFrontPower(powerOutput);
            mecanumDriveSubsystem.setRightBackPower(powerOutput);
            mecanumDriveSubsystem.setRightFrontPower(-powerOutput);
            pinpointLocalizer.update();
        }
        mecanumDriveSubsystem.shutdown();
        pinpointLocalizer.update();
    }

    public void EncoderStrafeOperatePowerTime(double seconds, double power, String direction){
        double startTime = elapsedTime.seconds();
        double endTime = startTime + seconds;
        while (elapsedTime.seconds() < endTime){
            mecanumDriveSubsystem.setLeftBackPower(-power);
            mecanumDriveSubsystem.setLeftFrontPower(power);
            mecanumDriveSubsystem.setRightBackPower(power);
            mecanumDriveSubsystem.setRightFrontPower(-power);
        }
        mecanumDriveSubsystem.shutdown();
    }
    public void Shutdown() {
        mecanumDriveSubsystem.shutdown();
    }
}