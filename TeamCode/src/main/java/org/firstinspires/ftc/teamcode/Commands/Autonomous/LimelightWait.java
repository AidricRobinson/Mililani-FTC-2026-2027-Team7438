package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;

public class LimelightWait {
    private Limelight3A limelight;
    private LLResult result;
    public LimelightWait(Limelight3A limelight) {
        this.limelight = limelight;
    }

    public void operate() {
        result = limelight.getLatestResult();
        while (true) {
            result = limelight.getLatestResult();
            if (result != null && result.isValid()) {
                if (limelight.getLatestResult().getTa() != 0) {
                    break;
                }
            }
        }
    }
}
