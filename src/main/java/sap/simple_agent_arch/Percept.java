package sap.simple_agent_arch;

import sap.simple_env_arch.Event;

public record Percept(Event environmentEvent, long timestamp) {}
