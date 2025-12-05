package sap.smartroom;

import sap.simple_agent_arch.BasicAgentArch;
import sap.simple_agent_arch.Percept;
import sap.simple_env_arch.Event;

public class ControllerAgent extends BasicAgentArch {
	
	private enum StateType { LIGHT_OFF, LIGHT_ON, LIGHT_GOING_OFF }

	/* internal beliefs */
	
	private double threshold;
	private long startWaitingTime;
	private StateType currentState;

	/* beliefs about the environment */
	
	private boolean presenceDetected;
	private double currentLight;
	
	public ControllerAgent(
			String id, 
			RoomEnvironment env,
			double threshold) {
		super(id, env);		
		this.threshold = threshold;
		currentState = StateType.LIGHT_OFF;
	}

	protected void init() {
		log("booted.");
	}
	
	@Override
	protected void updateStateWithPercept(Percept p) {
		Event ev = p.environmentEvent();
		if (ev instanceof PresenceDetected) {
			log("presence detected");
			presenceDetected = true;
		} else if (ev instanceof PresenceNoMoreDetected) {
			log("presence no more detected");
			presenceDetected = false;
		} else if (ev instanceof LightLevelChanged) {
			log("light level changed");
			LightLevelChanged lightEv = (LightLevelChanged) ev;
			currentLight = lightEv.getNewLevel();
		}
	}

	@Override
	protected void plan() {
		switch (currentState) {
		case LIGHT_OFF:
			if (presenceDetected && currentLight < threshold) {
				log("presence detected && poor light => turn on");
				turnOnLight();
				currentState = StateType.LIGHT_ON;
			} 
			break;
		case LIGHT_ON:
			if (!presenceDetected) {
				log("presence no more detected... wait for 5 secs");
				startWaitingTime = getTime();
				currentState = StateType.LIGHT_GOING_OFF;
			} 
			break;
		case LIGHT_GOING_OFF:	
			if (presenceDetected) {
				log("presence detected while waiting..going on");
				currentState = StateType.LIGHT_ON;
			} else if (getTime() - startWaitingTime > 5000) {
				log("going off");
				turnOffLight();
				currentState = StateType.LIGHT_OFF;
			} 
			break;
		}		
	}

	/* actions (scheduled during the plan stage) */
	
	protected void turnOnLight() {
		log("scheduling turn on");
		var smartRoomEnv = (RoomEnvironment) getEnv(); 
		this.scheduleAction(() -> {
			smartRoomEnv.turnLightOn();
		});		
	}

	protected void turnOffLight() {
		log("scheduling turn off");
		var smartRoomEnv = (RoomEnvironment) getEnv(); 
		this.scheduleAction(() -> {
			smartRoomEnv.turnLightOff();
		});		
	}

}
