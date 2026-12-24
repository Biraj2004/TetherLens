package dev.biraj.tetherlens.shizuku;

interface IUsbBridgeService {
    String getUsbFunctions() = 1;
    int setUsbFunction(String functionName) = 2;
    void destroy() = 16777114;
}
