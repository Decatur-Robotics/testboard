package frc.robot;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.ctre.phoenix6.configs.Slot0Configs;
import com.ctre.phoenix6.configs.TalonFXConfigurator;
import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.networktables.DoubleSubscriber;
import edu.wpi.first.networktables.DoubleTopic;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableEvent;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class NetworkTablesUtil extends SubsystemBase {
  NetworkTableInstance inst;
  NetworkTable dataTable;

  public NetworkTablesUtil(String name) {

    inst = NetworkTableInstance.getDefault();

    dataTable = inst.getTable(name);

  }

  @Override
  public void periodic() {

  }

  public DoubleSubscriber makeWidget(String name) {
    DoubleTopic widget = dataTable.getDoubleTopic(name);
    widget.publish();
    if (!widget.isPersistent()) {
        widget.setPersistent(true);
      }
    return widget.subscribe(0);
  }

  public void tunePID(TalonFX motor, String tableName) {
    TalonFXConfigurator configurator = motor.getConfigurator();
    Slot0Configs slot0Configs = new Slot0Configs();
    NetworkTable tuningTable = inst.getTable(tableName);
    DoubleTopic kP = tuningTable.getDoubleTopic("kP");
    DoubleTopic kI = tuningTable.getDoubleTopic("kI");
    DoubleTopic kD = tuningTable.getDoubleTopic("kD");
    DoubleTopic kS = tuningTable.getDoubleTopic("kS");
    DoubleTopic kV = tuningTable.getDoubleTopic("kV");
    DoubleTopic kA = tuningTable.getDoubleTopic("kA");

    List<DoubleTopic> PIDTuningList = List.of(kP, kI, kD, kS, kV, kA);
    ArrayList<DoubleSubscriber> subscriberList = new ArrayList<>();
    ArrayList<Integer> listenerHandleList = new ArrayList<>();
    for (DoubleTopic topic : PIDTuningList) {
      topic.publish();
      if (!topic.isPersistent()) {
        topic.setPersistent(true);
      }
      subscriberList.add(topic.subscribe(0));

    }

    for (DoubleSubscriber subscriber : subscriberList) {
      listenerHandleList.add(inst.addListener(subscriber, EnumSet.of(NetworkTableEvent.Kind.kValueAll),
          event -> {
            applyAllConfigs(configurator, slot0Configs, subscriberList.get(0).get(0),
                subscriberList.get(1).get(0),
                subscriberList.get(2).get(0),
                subscriberList.get(3).get(0),
                subscriberList.get(4).get(0),
                subscriberList.get(5).get(0));
          }));
    }
    applyAllConfigs(configurator, slot0Configs, subscriberList.get(0).get(0),
        subscriberList.get(1).get(0),
        subscriberList.get(2).get(0),
        subscriberList.get(3).get(0),
        subscriberList.get(4).get(0),
        subscriberList.get(5).get(0));

  }

  public void applyAllConfigs(TalonFXConfigurator config, Slot0Configs slot0Configs, double kP, double kI, double kD, double kS, double kV,
      double kA) {
    config.apply(slot0Configs.withKP(kP).withKI(kI).withKD(kD).withKS(kS).withKV(kV).withKA(kA));
  }
  public void refreshAllConfigs(TalonFXConfigurator config, Slot0Configs slot0Configs, double kP, double kI, double kD, double kS, double kV,
      double kA) {
    config.refresh(slot0Configs.withKP(kP).withKI(kI).withKD(kD).withKS(kS).withKV(kV).withKA(kA));
  }
}
