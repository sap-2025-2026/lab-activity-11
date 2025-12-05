package sap.smartroom;

import sap.simple_env_arch.Event;

public class SmartRoomLauncher {

	public static void main(String[] args) throws Exception {

		RoomEnvironment env = new RoomEnvironment();
		env.init();
	
		ControllerAgent agent = new ControllerAgent("agent-controller", env, 0.2);
	
		env.register(agent);
		agent.start();
	}

}
