package com.gfxgamerlab.framemaxpro.shizuku;

import com.gfxgamerlab.framemaxpro.shizuku.CommandResult;
import com.gfxgamerlab.framemaxpro.shizuku.SuspendResult;

interface ICommandRunner {
    String executeCommand(String command);
    int executeCommandWithExitCode(String command);
    CommandResult executeCommandWithResult(String command);
    String readProcStat();
    String readCpuTelemetry();
    String getThermalTemperatures();
    SuspendResult suspendPackages(in String[] packageNames, boolean suspended);
    int setAppOpMode(in String[] packageNames, int opCode, int mode);
    void destroy();
}
