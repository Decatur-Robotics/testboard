// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfigurator;
import com.ctre.phoenix6.controls.PositionVoltage;
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.NetworkTablesUtil;

public class TestMotor extends SubsystemBase {

  private TalonFX testMotor;
  private NetworkTablesUtil util = new NetworkTablesUtil("motorStuffz");
  private PositionVoltage positionRequest = new PositionVoltage(0);
  private TalonFXConfigurator motorConfig = testMotor.getConfigurator();
  private TalonFXConfiguration config = new TalonFXConfiguration();
  private CANcoder testCANcoder;

  public TestMotor(int motorPort, int encoderPort) {
    testMotor = new TalonFX(motorPort);
    testCANcoder = new CANcoder(motorPort);
    testMotor.setPosition(0);
    config.Feedback.FeedbackRemoteSensorID = testCANcoder.getDeviceID();
config.Feedback.FeedbackSensorSource = FeedbackSensorSourceValue.RemoteCANcoder;
config.Feedback.RotorToSensorRatio = 0.1;
motorConfig.apply(config);
    util.tunePID(testMotor, "PidSTUFZ");
  }

  public Command setPositionCommand(double position) {

    return Commands.run(() -> testMotor.setControl(positionRequest.withPosition(position)));

  }
}
