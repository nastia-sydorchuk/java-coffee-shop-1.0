package main.threads;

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
		
		String event = "Shutting down and Generating report";
		
		System.out.println(event);
		eventLog.addEventToLog(event);
		
        eventLog.writeEventLogToFile();
        
        System.exit(0);
	}

}
