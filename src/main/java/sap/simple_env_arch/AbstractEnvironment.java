package sap.simple_env_arch;

import java.util.ArrayList;
import java.util.List;

/**
 * 
 * Abstract class for Environments where agents are situated
 * 
 */
public abstract class AbstractEnvironment {

	private List<EnvironmentObserver> observersList;
	private String name;
	
	protected AbstractEnvironment(String name) {
		this.name = name;
		observersList = new ArrayList<EnvironmentObserver>();
	}
	
	public void register(EnvironmentObserver agent) {
		observersList.add(agent);
	}
	
	protected void notifyEvent(Event ev) {
		for (var obs: observersList) {
			obs.notifyEvent(ev);
		}
	}
	
	protected String getName() {
		return name;
	}
	
	protected void log(String msg) {
		System.out.println("[ " + name + " ] " + msg);
	}	
	
	
}
