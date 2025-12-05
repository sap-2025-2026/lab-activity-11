package sap.smartroom;

import sap.simple_env_arch.Event;

public class TestRoomEnvironment {

	public static void main(String[] args) throws Exception {

		RoomEnvironment board = new RoomEnvironment();
		board.init();
	
		board.register((Event ev) -> {
			System.out.println("New event: " + ev);
		});
		
		new Thread(() -> {
			while (true) {
				try {
					board.turnLightOn();
					Thread.sleep(2000);
					board.turnLightOff();
					Thread.sleep(2000);
				} catch (Exception ex) {}
			}
		}).start();
		
		while (true) {
			System.out.println("Pres Det: " + board.presenceDetected() + " - Light level: " + board.getLuminosity());
			Thread.sleep(1000);
		}
	}

}
