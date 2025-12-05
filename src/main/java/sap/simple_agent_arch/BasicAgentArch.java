package sap.simple_agent_arch;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import sap.simple_env_arch.Event;
import sap.simple_env_arch.AbstractEnvironment;
import sap.simple_env_arch.EnvironmentObserver;

/**
 * 
 * Basic Agent Architecture implementing a simple Sense-Plan-Act 
 * Reasoning Cycle.
 * 
 */
public abstract class BasicAgentArch extends Thread implements EnvironmentObserver {
	
	enum AgentStage { INIT, SENSE, PLAN, ACT}
	
	private String agentName;
	private BlockingQueue<Percept> perceptQueue;
	private List<Action> actionQueue;
	private AbstractEnvironment env;
	
	private AgentStage currentStage;
	private long cycle;
	
	
	public BasicAgentArch(String name, AbstractEnvironment env) {
		agentName = name;
		perceptQueue = new LinkedBlockingQueue<Percept>();
		actionQueue = new ArrayList<Action>();
		this.env = env;
	}
	
	/* basic loop */
	
	public void run() {		
		currentStage = AgentStage.INIT;
		init();
		cycle = 1;
		while (true) {
			currentStage = AgentStage.SENSE;
			sense();
			currentStage = AgentStage.PLAN;
			plan();
			currentStage = AgentStage.ACT;
			act();
			cycle++;
		}		
	}
	
	protected abstract void init();

	/* sense stage */
	
	protected void sense() {
		try {
			Percept p = perceptQueue.poll();
			if (p != null) {
				log("updating beliefs with percept " + p);
				updateStateWithPercept(p);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}		
	}
	
	/* beliefs update - defined by the agent program  */
	
	protected abstract void updateStateWithPercept(Percept p);
	
	/* plan stage - defined by the agent program */
	
	protected abstract void plan();
	
	/* act stage */
	
	protected void act() {
		for (var a: actionQueue) {
			try {
				log("executing action " + a);
				a.execute();
			} catch (Exception ex) {				
			}
		}
		actionQueue.clear();
	}

	/* predefined internal actions/functions */
	
	protected long getTime() {
		return System.currentTimeMillis();
	}
	
	/* external actions */
	
	protected void scheduleAction(Action act) {
		actionQueue.add(act);
	}

	/* interface for the environment to notify events */
	
	public void notifyEvent(Event ev) {
		try {
			var p = new Percept(ev, System.currentTimeMillis());
			perceptQueue.put(p);
			log("new percept created" + p);
		} catch (Exception ex) {
		}
	}

	protected AbstractEnvironment getEnv() {
		return env;
	}
	
	
	protected void log(String msg) {
		String stage = 
			currentStage.equals(AgentStage.SENSE) ? "sense" 
			: currentStage.equals(AgentStage.PLAN) ? "plan"
			: currentStage.equals(AgentStage.ACT) ? "act"
			: "init";
		System.out.println("[ " + agentName +" ][ " + cycle + "][ " + stage + " ] " + msg);
	}


}
