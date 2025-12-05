package sap.smartroom;

import sap.simple_env_arch.AbstractEnvironment;

public class RoomEnvironment extends AbstractEnvironment {

	private SingleBoardFrame frame;

	private boolean lightOn;
	private double currentLuminosityLevel;
	private boolean isPresenceDetected;

	public RoomEnvironment(){
		super("room-env");
	}
	
	public void init() {
		frame = new SingleBoardFrame(this);
		frame.display();
	}

	
	public synchronized void turnLightOn() {
		lightOn = true;
		frame.setOn(true);	
		log("Light turned on.");
	}

	public synchronized void turnLightOff() {
		lightOn = false;
		frame.setOn(false);	
		log("Light turned off.");
	}

	public synchronized boolean isLightOn() {
		return lightOn;
	}

	public synchronized double getLuminosity() {
		return currentLuminosityLevel;
	}
	
	public synchronized boolean presenceDetected() {
		return isPresenceDetected;
	}

	/* called by the GUI */
	
    synchronized void updateLumValue(double value) {
    	long ts = System.currentTimeMillis();
		this.currentLuminosityLevel = value;
		this.notifyEvent(new LightLevelChanged(ts, value));
		log("luminosity changed: " + value);
	}

	synchronized void updatePresDetValue(boolean value) {
		long ts = System.currentTimeMillis();
		this.isPresenceDetected = value;
		log("presence detected changed.");
		if (value) {
			this.notifyEvent(new PresenceDetected(ts));
		} else {
			this.notifyEvent(new PresenceNoMoreDetected(ts));
		}
	}

}
