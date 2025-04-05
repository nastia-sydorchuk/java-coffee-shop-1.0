package main.helpers;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class Log {
	
	private static Log instance;
	private StringBuilder eventLog;
	
	private Log() {
		this.eventLog = new StringBuilder();
	}
	
	public static Log getInstance() {
		// Double-checked locking to prevent multiple initialisation across multiple threads
		if (instance == null)
			synchronized(Log.class) {
				if (instance == null)
					instance = new Log();
			}
		return instance;
	}
	
	public synchronized void addEventToLog(String event) {
		eventLog.append("\n" + event);
	}
	
	public void writeEventLogToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("./data/eventLog.txt"))) {
            writer.write(eventLog.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}