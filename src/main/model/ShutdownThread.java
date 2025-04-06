package main.model;

import main.helpers.Log;


public class ShutdownThread extends Thread{
	
	private static ShutdownThread instance;

	
	private ShutdownThread() {
		
	}
	
	public static ShutdownThread getInstance() {
		
		if (instance == null)
			synchronized(ShutdownThread.class) {
				if (instance == null)
					instance = new ShutdownThread();
			}
		
		return instance;
	}
	
	@Override
    public synchronized void run() {
		
		Log eventLog = Log.getInstance();
		
		System.out.println("Generating report...");
        eventLog.writeEventLogToFile();
		
        System.exit(0);
	}

}
